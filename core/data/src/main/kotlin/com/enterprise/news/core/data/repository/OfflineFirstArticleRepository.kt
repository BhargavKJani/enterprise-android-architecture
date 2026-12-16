package com.enterprise.news.core.data.repository

import com.enterprise.news.core.common.dispatchers.AppDispatchers
import com.enterprise.news.core.common.dispatchers.Dispatcher
import com.enterprise.news.core.common.result.suspendRunCatching
import com.enterprise.news.core.data.mapper.toEntityOrNull
import com.enterprise.news.core.data.mapper.toModel
import com.enterprise.news.core.database.dao.ArticleDao
import com.enterprise.news.core.database.dao.BookmarkDao
import com.enterprise.news.core.database.model.ArticleWithBookmark
import com.enterprise.news.core.database.model.BookmarkEntity
import com.enterprise.news.core.domain.repository.ArticleRepository
import com.enterprise.news.core.model.Article
import com.enterprise.news.core.network.NewsNetworkDataSource
import javax.inject.Inject
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock

/**
 * Offline-first [ArticleRepository]: the Room database is the single source of truth.
 *
 * - Reads never touch the network; they stream from the database.
 * - [refresh] writes server data into the database, which re-emits to every collector.
 * - Bookmarks live in their own table, so a refresh can never lose them.
 */
class OfflineFirstArticleRepository @Inject constructor(
    private val articleDao: ArticleDao,
    private val bookmarkDao: BookmarkDao,
    private val network: NewsNetworkDataSource,
    private val clock: Clock,
    @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ArticleRepository {

    override fun observeArticles(): Flow<List<Article>> =
        articleDao.observeArticles().map { rows -> rows.map(ArticleWithBookmark::toModel) }

    override fun observeBookmarks(): Flow<List<Article>> =
        articleDao.observeBookmarkedArticles().map { rows -> rows.map(ArticleWithBookmark::toModel) }

    override fun observeArticle(id: Long): Flow<Article?> =
        articleDao.observeArticle(id).map { row -> row?.toModel() }

    override suspend fun refresh(): Result<Unit> = withContext(ioDispatcher) {
        suspendRunCatching {
            val entities = network.getArticles(limit = PAGE_SIZE).mapNotNull { it.toEntityOrNull() }
            articleDao.upsertArticles(entities)
            articleDao.pruneOlderThan(cutoffMillis = (clock.now() - RETENTION).toEpochMilliseconds())
        }.map { }
    }

    override suspend fun setBookmarked(id: Long, bookmarked: Boolean) {
        withContext(ioDispatcher) {
            if (bookmarked) {
                bookmarkDao.insert(BookmarkEntity(articleId = id, createdAtMillis = clock.now().toEpochMilliseconds()))
            } else {
                bookmarkDao.delete(articleId = id)
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 50
        val RETENTION = 30.days
    }
}
