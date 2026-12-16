package com.enterprise.news.feature.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enterprise.news.core.designsystem.theme.NewsTheme
import com.enterprise.news.core.designsystem.theme.Spacing
import com.enterprise.news.core.model.Article
import com.enterprise.news.core.ui.ArticleCard
import com.enterprise.news.core.ui.EmptyState
import com.enterprise.news.core.ui.LoadingState
import com.enterprise.news.core.ui.PreviewData

@Composable
internal fun BookmarksRoute(
    onArticleClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BookmarksScreen(
        state = state,
        onArticleClick = onArticleClick,
        onBookmarkClick = viewModel::onBookmarkClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarksScreen(
    state: BookmarksUiState,
    onArticleClick: (Long) -> Unit,
    onBookmarkClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.feature_bookmarks_title)) })
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.articles.isEmpty() -> EmptyState(
                title = stringResource(R.string.feature_bookmarks_empty_title),
                message = stringResource(R.string.feature_bookmarks_empty_message),
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                items(items = state.articles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onBookmarkClick = { onBookmarkClick(article) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun BookmarksScreenPreview() {
    NewsTheme(dynamicColor = false) {
        BookmarksScreen(
            state = BookmarksUiState(articles = PreviewData.articles, isLoading = false),
            onArticleClick = {},
            onBookmarkClick = {},
        )
    }
}
