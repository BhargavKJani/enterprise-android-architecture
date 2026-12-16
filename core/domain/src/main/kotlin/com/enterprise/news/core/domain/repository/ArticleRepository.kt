package com.enterprise.news.core.domain.repository

import com.enterprise.news.core.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * The single entry point for article data. Implementations are offline-first: reads always come
 * from the local store and [refresh] synchronises that store with the server.
 */
interface ArticleRepository {
    /** All cached articles, newest first. Emits again whenever the local store changes. */
    fun observeArticles(): Flow<List<Article>>

    /** Bookmarked articles, most recently bookmarked first. */
    fun observeBookmarks(): Flow<List<Article>>

    /** A single article, or `null` when it is not (or no longer) in the local store. */
    fun observeArticle(id: Long): Flow<Article?>

    /** Pulls the latest articles from the server into the local store. */
    suspend fun refresh(): Result<Unit>

    suspend fun setBookmarked(id: Long, bookmarked: Boolean)
}
