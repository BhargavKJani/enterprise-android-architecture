package com.enterprise.news.feature.feed

import app.cash.turbine.test
import com.enterprise.news.core.domain.usecase.ObserveArticlesUseCase
import com.enterprise.news.core.domain.usecase.RefreshArticlesUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import com.enterprise.news.core.testing.FakeArticleRepository
import com.enterprise.news.core.testing.FakeNetworkMonitor
import com.enterprise.news.core.testing.MainDispatcherRule
import com.enterprise.news.core.testing.testArticle
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeedViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeArticleRepository(listOf(testArticle(id = 1), testArticle(id = 2)))
    private val networkMonitor = FakeNetworkMonitor()

    private fun createViewModel() = FeedViewModel(
        observeArticles = ObserveArticlesUseCase(repository),
        refreshArticles = RefreshArticlesUseCase(repository),
        toggleBookmark = ToggleBookmarkUseCase(repository),
        networkMonitor = networkMonitor,
    )

    @Test
    fun `shows cached articles and refreshes once on start`() = runTest {
        val viewModel = createViewModel()

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(listOf(1L, 2L), state.articles.map { it.id })
        assertFalse(state.isRefreshing)
        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun `failed refresh emits a message and keeps showing articles`() = runTest {
        repository.refreshResult = Result.failure(IOException("no network"))
        val viewModel = createViewModel()

        viewModel.messages.test {
            assertEquals(FeedMessage.RefreshFailed, awaitItem())
        }
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(2, state.articles.size)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `pull to refresh asks the repository to refresh again`() = runTest {
        val viewModel = createViewModel()

        viewModel.onEvent(FeedEvent.Refresh)

        assertEquals(2, repository.refreshCount)
    }

    @Test
    fun `toggling a bookmark updates the article in the state`() = runTest {
        val viewModel = createViewModel()
        val article = viewModel.uiState.first { !it.isLoading }.articles.first()

        viewModel.onEvent(FeedEvent.ToggleBookmark(article))

        val updated = viewModel.uiState.first { state -> state.articles.firstOrNull()?.isBookmarked == true }
        assertTrue(updated.articles.first().isBookmarked)
    }

    @Test
    fun `offline flag follows the network monitor`() = runTest {
        networkMonitor.setOnline(false)
        val viewModel = createViewModel()

        assertTrue(viewModel.uiState.first { !it.isLoading }.isOffline)

        networkMonitor.setOnline(true)
        assertFalse(viewModel.uiState.first { !it.isOffline }.isOffline)
    }
}
