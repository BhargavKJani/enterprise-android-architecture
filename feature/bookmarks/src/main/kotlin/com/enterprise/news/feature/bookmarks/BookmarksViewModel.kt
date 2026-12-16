package com.enterprise.news.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enterprise.news.core.domain.usecase.ObserveBookmarksUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import com.enterprise.news.core.model.Article
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

data class BookmarksUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    observeBookmarks: ObserveBookmarksUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
) : ViewModel() {

    val uiState: StateFlow<BookmarksUiState> = observeBookmarks()
        .map { articles -> BookmarksUiState(articles = articles, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BookmarksUiState(),
        )

    fun onBookmarkClick(article: Article) {
        viewModelScope.launch { toggleBookmark(article) }
    }
}
