package com.enterprise.news.feature.article

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enterprise.news.core.domain.usecase.ObserveArticleUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import com.enterprise.news.core.model.Article
import com.enterprise.news.feature.article.navigation.ARTICLE_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

sealed interface ArticleUiState {
    data object Loading : ArticleUiState

    data object NotFound : ArticleUiState

    data class Found(val article: Article) : ArticleUiState
}

@HiltViewModel
class ArticleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeArticle: ObserveArticleUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
) : ViewModel() {

    private val articleId: Long = checkNotNull(savedStateHandle.get<Long>(ARTICLE_ID_ARG)) {
        "Missing navigation argument '$ARTICLE_ID_ARG'"
    }

    val uiState: StateFlow<ArticleUiState> = observeArticle(articleId)
        .map { article -> if (article == null) ArticleUiState.NotFound else ArticleUiState.Found(article) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ArticleUiState.Loading,
        )

    fun onBookmarkClick() {
        val article = (uiState.value as? ArticleUiState.Found)?.article ?: return
        viewModelScope.launch { toggleBookmark(article) }
    }
}
