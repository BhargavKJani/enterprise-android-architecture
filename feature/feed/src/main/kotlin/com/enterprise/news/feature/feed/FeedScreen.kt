package com.enterprise.news.feature.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enterprise.news.core.designsystem.theme.NewsTheme
import com.enterprise.news.core.designsystem.theme.Spacing
import com.enterprise.news.core.ui.ArticleCard
import com.enterprise.news.core.ui.EmptyState
import com.enterprise.news.core.ui.LoadingState
import com.enterprise.news.core.ui.OfflineBanner
import com.enterprise.news.core.ui.PreviewData

internal const val FEED_LIST_TAG = "feed:list"

/** Stateful entry point: wires the [FeedViewModel] to the stateless [FeedScreen]. */
@Composable
internal fun FeedRoute(
    onArticleClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshFailedMessage = stringResource(R.string.feature_feed_refresh_failed)

    LaunchedEffect(viewModel, refreshFailedMessage) {
        viewModel.messages.collect { message ->
            when (message) {
                FeedMessage.RefreshFailed -> snackbarHostState.showSnackbar(refreshFailedMessage)
            }
        }
    }

    FeedScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onArticleClick = onArticleClick,
        modifier = modifier,
    )
}

/** Stateless feed UI. Takes state in and sends events out, which makes it trivial to test and preview. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeedScreen(
    state: FeedUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (FeedEvent) -> Unit,
    onArticleClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.feature_feed_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (state.isOffline) {
                OfflineBanner()
            }
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onEvent(FeedEvent.Refresh) },
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isLoading -> LoadingState()
                    state.articles.isEmpty() -> EmptyState(
                        title = stringResource(R.string.feature_feed_empty_title),
                        message = stringResource(R.string.feature_feed_empty_message),
                        action = {
                            Button(onClick = { onEvent(FeedEvent.Refresh) }) {
                                Text(stringResource(R.string.feature_feed_retry))
                            }
                        },
                    )
                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag(FEED_LIST_TAG),
                        contentPadding = PaddingValues(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        items(items = state.articles, key = { it.id }) { article ->
                            ArticleCard(
                                article = article,
                                onClick = { onArticleClick(article.id) },
                                onBookmarkClick = { onEvent(FeedEvent.ToggleBookmark(article)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun FeedScreenPreview() {
    NewsTheme(dynamicColor = false) {
        FeedScreen(
            state = FeedUiState(articles = PreviewData.articles, isLoading = false, isOffline = true),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onArticleClick = {},
        )
    }
}
