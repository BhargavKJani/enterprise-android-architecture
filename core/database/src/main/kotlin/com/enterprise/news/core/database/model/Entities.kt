package com.enterprise.news.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cached copy of a remote article. Replaced freely on every sync. */
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val summary: String,
    val url: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "news_site") val newsSite: String,
    val authors: List<String>,
    @ColumnInfo(name = "published_at", index = true) val publishedAtMillis: Long,
)

/**
 * A user-owned bookmark. Kept in its own table, without a foreign key, so that syncing or pruning
 * the article cache can never delete or overwrite something the user created.
 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey @ColumnInfo(name = "article_id") val articleId: Long,
    @ColumnInfo(name = "created_at") val createdAtMillis: Long,
)

/** Result of joining an article with its (optional) bookmark. */
data class ArticleWithBookmark(
    @Embedded val article: ArticleEntity,
    @ColumnInfo(name = "is_bookmarked") val isBookmarked: Boolean,
)
