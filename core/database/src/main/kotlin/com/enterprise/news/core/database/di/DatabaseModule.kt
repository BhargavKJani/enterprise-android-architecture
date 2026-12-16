package com.enterprise.news.core.database.di

import android.content.Context
import androidx.room.Room
import com.enterprise.news.core.database.NewsDatabase
import com.enterprise.news.core.database.dao.ArticleDao
import com.enterprise.news.core.database.dao.BookmarkDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // No fallbackToDestructiveMigration(): bookmarks are user data, so every schema change needs a Migration.
    @Provides
    @Singleton
    fun providesNewsDatabase(@ApplicationContext context: Context): NewsDatabase =
        Room.databaseBuilder(context, NewsDatabase::class.java, "news.db").build()

    @Provides
    fun providesArticleDao(database: NewsDatabase): ArticleDao = database.articleDao()

    @Provides
    fun providesBookmarkDao(database: NewsDatabase): BookmarkDao = database.bookmarkDao()
}
