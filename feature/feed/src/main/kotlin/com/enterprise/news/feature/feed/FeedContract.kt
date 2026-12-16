package com.enterprise.news.feature.feed

import com.enterprise.news.core.model.Article

/** Everything the feed screen needs to render. A single immutable snapshot, so the UI is a pure function of it. */
data class FeedUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
)

/** User intents sent from the UI to the [FeedViewModel]. */
sealed interface FeedEvent {
    data object Refresh : FeedEvent

    data class ToggleBookmark(val article: Article) : FeedEvent
}

/** One-off messages that should be shown once (for example in a snackbar), not kept as state. */
sealed interface FeedMessage {
    data object RefreshFailed : FeedMessage
}
