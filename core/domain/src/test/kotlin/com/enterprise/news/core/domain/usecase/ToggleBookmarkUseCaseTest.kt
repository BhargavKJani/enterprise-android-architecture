package com.enterprise.news.core.domain.usecase

import com.enterprise.news.core.domain.repository.ArticleRepository
import com.enterprise.news.core.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleBookmarkUseCaseTest {
    private val repository = RecordingRepository()
    private val useCase = ToggleBookmarkUseCase(repository)

    @Test
    fun `bookmarks an article that is not bookmarked`() = runTest {
        useCase(article(isBookmarked = false))

        assertEquals(listOf(ARTICLE_ID to true), repository.bookmarkCalls)
    }

    @Test
    fun `removes the bookmark from a bookmarked article`() = runTest {
        useCase(article(isBookmarked = true))

        assertEquals(listOf(ARTICLE_ID to false), repository.bookmarkCalls)
    }

    private fun article(isBookmarked: Boolean) = Article(
        id = ARTICLE_ID,
        title = "Title",
        summary = "Summary",
        url = "https://example.com/article",
        imageUrl = null,
        newsSite = "Example",
        authors = emptyList(),
        publishedAt = Instant.fromEpochMilliseconds(0),
        isBookmarked = isBookmarked,
    )

    private class RecordingRepository : ArticleRepository {
        val bookmarkCalls = mutableListOf<Pair<Long, Boolean>>()

        override fun observeArticles(): Flow<List<Article>> = emptyFlow()

        override fun observeBookmarks(): Flow<List<Article>> = emptyFlow()

        override fun observeArticle(id: Long): Flow<Article?> = emptyFlow()

        override suspend fun refresh(): Result<Unit> = Result.success(Unit)

        override suspend fun setBookmarked(id: Long, bookmarked: Boolean) {
            bookmarkCalls += id to bookmarked
        }
    }

    private companion object {
        const val ARTICLE_ID = 42L
    }
}
