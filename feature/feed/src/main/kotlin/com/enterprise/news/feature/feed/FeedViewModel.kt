package com.enterprise.news.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enterprise.news.core.domain.service.NetworkMonitor
import com.enterprise.news.core.domain.usecase.ObserveArticlesUseCase
import com.enterprise.news.core.domain.usecase.RefreshArticlesUseCase
import com.enterprise.news.core.domain.usecase.ToggleBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
class FeedViewModel @Inject constructor(
    observeArticles: ObserveArticlesUseCase,
    private val refreshArticles: RefreshArticlesUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val messageChannel = Channel<FeedMessage>(Channel.BUFFERED)

    /** One-shot messages. Buffered, so a message sent while the UI is away is delivered when it returns. */
    val messages: Flow<FeedMessage> = messageChannel.receiveAsFlow()

    /** Articles always come from the local database, so the screen works offline. */
    val uiState: StateFlow<FeedUiState> = combine(
        observeArticles(),
        isRefreshing,
        networkMonitor.isOnline,
    ) { articles, refreshing, online ->
        FeedUiState(
            articles = articles,
            isLoading = false,
            isRefreshing = refreshing,
            isOffline = !online,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FeedUiState(),
    )

    init {
        refresh()
    }

    fun onEvent(event: FeedEvent) {
        when (event) {
            FeedEvent.Refresh -> refresh()
            is FeedEvent.ToggleBookmark -> viewModelScope.launch { toggleBookmark(event.article) }
        }
    }

    private fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            refreshArticles().onFailure { messageChannel.send(FeedMessage.RefreshFailed) }
            isRefreshing.value = false
        }
    }
}
