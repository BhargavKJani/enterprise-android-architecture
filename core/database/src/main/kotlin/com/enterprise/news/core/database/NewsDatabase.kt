package com.enterprise.news.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.enterprise.news.core.database.dao.ArticleDao
import com.enterprise.news.core.database.dao.BookmarkDao
import com.enterprise.news.core.database.model.ArticleEntity
import com.enterprise.news.core.database.model.BookmarkEntity

@Database(
    entities = [ArticleEntity::class, BookmarkEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(StringListConverter::class)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao

    abstract fun bookmarkDao(): BookmarkDao
}

/** Stores a list of strings in one column, separated by the ASCII "unit separator" control character. */
class StringListConverter {
    @TypeConverter
    fun fromList(values: List<String>): String = values.joinToString(SEPARATOR)

    @TypeConverter
    fun toList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        const val SEPARATOR = "\u001F"
    }
}
