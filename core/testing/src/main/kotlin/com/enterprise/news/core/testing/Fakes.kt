package com.enterprise.news.core.testing

import com.enterprise.news.core.domain.repository.ArticleRepository
import com.enterprise.news.core.domain.service.NetworkMonitor
import com.enterprise.news.core.model.Article
import com.enterprise.news.core.network.NewsNetworkDataSource
import com.enterprise.news.core.network.model.ArticleDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/** In-memory [ArticleRepository] with controllable refresh results. */
class FakeArticleRepository(initialArticles: List<Article> = emptyList()) : ArticleRepository {
    private val articles = MutableStateFlow(initialArticles)

    var refreshResult: Result<Unit> = Result.success(Unit)
    var refreshCount: Int = 0
        private set

    fun setArticles(newArticles: List<Article>) {
        articles.value = newArticles
    }

    override fun observeArticles(): Flow<List<Article>> = articles

    override fun observeBookmarks(): Flow<List<Article>> =
        articles.map { list -> list.filter { it.isBookmarked } }

    override fun observeArticle(id: Long): Flow<Article?> =
        articles.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun refresh(): Result<Unit> {
        refreshCount++
        return refreshResult
    }

    override suspend fun setBookmarked(id: Long, bookmarked: Boolean) {
        articles.update { list ->
            list.map { article -> if (article.id == id) article.copy(isBookmarked = bookmarked) else article }
        }
    }
}

class FakeNetworkMonitor(initiallyOnline: Boolean = true) : NetworkMonitor {
    private val online = MutableStateFlow(initiallyOnline)

    override val isOnline: Flow<Boolean> = online

    fun setOnline(value: Boolean) {
        online.value = value
    }
}

/** [NewsNetworkDataSource] that returns [articles], or throws [failure] when it is set. */
class FakeNewsNetworkDataSource : NewsNetworkDataSource {
    var articles: List<ArticleDto> = emptyList()
    var failure: Throwable? = null
    var requestCount: Int = 0
        private set

    override suspend fun getArticles(limit: Int, offset: Int): List<ArticleDto> {
        requestCount++
        failure?.let { throw it }
        return articles
    }
}

/** A [Clock] whose time only changes when a test says so. */
class FixedClock(var instant: Instant) : Clock {
    override fun now(): Instant = instant
}
