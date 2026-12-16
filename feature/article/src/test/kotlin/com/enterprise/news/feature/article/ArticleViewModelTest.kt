package com.enterprise.news.feature.article

import androidx.lifecycle.SavedStateHandle
import com.enterprise.news.core.domain.usecase.ObserveArticleUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import com.enterprise.news.core.testing.FakeArticleRepository
import com.enterprise.news.core.testing.MainDispatcherRule
import com.enterprise.news.core.testing.testArticle
import com.enterprise.news.feature.article.navigation.ARTICLE_ID_ARG
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ArticleViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeArticleRepository(listOf(testArticle(id = 1, title = "Hello")))

    private fun createViewModel(articleId: Long) = ArticleViewModel(
        savedStateHandle = SavedStateHandle(mapOf(ARTICLE_ID_ARG to articleId)),
        observeArticle = ObserveArticleUseCase(repository),
        toggleBookmark = ToggleBookmarkUseCase(repository),
    )

    @Test
    fun `shows the requested article`() = runTest {
        val state = createViewModel(articleId = 1).uiState.first { it !is ArticleUiState.Loading }

        assertTrue(state is ArticleUiState.Found)
        assertEquals("Hello", (state as ArticleUiState.Found).article.title)
    }

    @Test
    fun `reports not found for an article that is not stored`() = runTest {
        val state = createViewModel(articleId = 99).uiState.first { it !is ArticleUiState.Loading }

        assertEquals(ArticleUiState.NotFound, state)
    }

    @Test
    fun `bookmark click toggles the bookmark`() = runTest {
        val viewModel = createViewModel(articleId = 1)
        viewModel.uiState.first { it is ArticleUiState.Found }

        viewModel.onBookmarkClick()

        val state = viewModel.uiState.first { (it as? ArticleUiState.Found)?.article?.isBookmarked == true }
        assertTrue((state as ArticleUiState.Found).article.isBookmarked)
    }
}
