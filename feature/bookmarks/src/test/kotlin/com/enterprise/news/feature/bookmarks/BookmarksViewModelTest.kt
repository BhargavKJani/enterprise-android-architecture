package com.enterprise.news.feature.bookmarks

import com.enterprise.news.core.domain.usecase.ObserveBookmarksUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import com.enterprise.news.core.testing.FakeArticleRepository
import com.enterprise.news.core.testing.MainDispatcherRule
import com.enterprise.news.core.testing.testArticle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookmarksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeArticleRepository(
        listOf(
            testArticle(id = 1, isBookmarked = true),
            testArticle(id = 2, isBookmarked = false),
            testArticle(id = 3, isBookmarked = true),
        ),
    )

    private fun createViewModel() = BookmarksViewModel(
        observeBookmarks = ObserveBookmarksUseCase(repository),
        toggleBookmark = ToggleBookmarkUseCase(repository),
    )

    @Test
    fun `only bookmarked articles are shown`() = runTest {
        val state = createViewModel().uiState.first { !it.isLoading }

        assertEquals(listOf(1L, 3L), state.articles.map { it.id })
    }

    @Test
    fun `removing a bookmark removes the article from the list`() = runTest {
        val viewModel = createViewModel()
        val bookmarked = viewModel.uiState.first { !it.isLoading }.articles.first()

        viewModel.onBookmarkClick(bookmarked)

        val state = viewModel.uiState.first { it.articles.size == 1 }
        assertEquals(listOf(3L), state.articles.map { it.id })
    }

    @Test
    fun `list is empty when nothing is bookmarked`() = runTest {
        repository.setArticles(listOf(testArticle(id = 2, isBookmarked = false)))

        val state = createViewModel().uiState.first { !it.isLoading }

        assertTrue(state.articles.isEmpty())
    }
}
