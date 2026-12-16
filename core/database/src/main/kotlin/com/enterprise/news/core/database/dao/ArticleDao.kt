package com.enterprise.news.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.enterprise.news.core.database.model.ArticleEntity
import com.enterprise.news.core.database.model.ArticleWithBookmark
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query(
        """
        SELECT a.*, (b.article_id IS NOT NULL) AS is_bookmarked
        FROM articles AS a
        LEFT JOIN bookmarks AS b ON a.id = b.article_id
        ORDER BY a.published_at DESC
        """,
    )
    fun observeArticles(): Flow<List<ArticleWithBookmark>>

    @Query(
        """
        SELECT a.*, (b.article_id IS NOT NULL) AS is_bookmarked
        FROM articles AS a
        INNER JOIN bookmarks AS b ON a.id = b.article_id
        ORDER BY b.created_at DESC
        """,
    )
    fun observeBookmarkedArticles(): Flow<List<ArticleWithBookmark>>

    @Query(
        """
        SELECT a.*, (b.article_id IS NOT NULL) AS is_bookmarked
        FROM articles AS a
        LEFT JOIN bookmarks AS b ON a.id = b.article_id
        WHERE a.id = :id
        """,
    )
    fun observeArticle(id: Long): Flow<ArticleWithBookmark?>

    @Upsert
    suspend fun upsertArticles(articles: List<ArticleEntity>)

    /** Deletes cached articles older than [cutoffMillis] unless the user bookmarked them. */
    @Query(
        """
        DELETE FROM articles
        WHERE published_at < :cutoffMillis
        AND id NOT IN (SELECT article_id FROM bookmarks)
        """,
    )
    suspend fun pruneOlderThan(cutoffMillis: Long): Int
}
