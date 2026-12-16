package com.enterprise.news.feature.article

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.enterprise.news.core.designsystem.icon.NewsIcons
import com.enterprise.news.core.designsystem.theme.NewsTheme
import com.enterprise.news.core.designsystem.theme.Spacing
import com.enterprise.news.core.model.Article
import com.enterprise.news.core.ui.BookmarkButton
import com.enterprise.news.core.ui.EmptyState
import com.enterprise.news.core.ui.LoadingState
import com.enterprise.news.core.ui.PreviewData
import com.enterprise.news.core.ui.rememberFormattedDate

private const val IMAGE_ASPECT_RATIO = 16f / 9f

@Composable
internal fun ArticleRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArticleViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ArticleScreen(
        state = state,
        onBackClick = onBackClick,
        onBookmarkClick = viewModel::onBookmarkClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArticleScreen(
    state: ArticleUiState,
    onBackClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = NewsIcons.Back,
                            contentDescription = stringResource(R.string.feature_article_back),
                        )
                    }
                },
                actions = {
                    if (state is ArticleUiState.Found) {
                        BookmarkButton(isBookmarked = state.article.isBookmarked, onClick = onBookmarkClick)
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            ArticleUiState.Loading -> LoadingState(Modifier.padding(padding))
            ArticleUiState.NotFound -> EmptyState(
                title = stringResource(R.string.feature_article_not_found_title),
                message = stringResource(R.string.feature_article_not_found_message),
                modifier = Modifier.padding(padding),
            )
            is ArticleUiState.Found -> ArticleContent(
                article = state.article,
                onReadMoreClick = { uriHandler.openUri(state.article.url) },
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun ArticleContent(
    article: Article,
    onReadMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        article.imageUrl?.let { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(IMAGE_ASPECT_RATIO),
            )
        }
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(text = article.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(
                    R.string.feature_article_published_by,
                    article.newsSite,
                    rememberFormattedDate(article.publishedAt),
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (article.authors.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.feature_article_by, article.authors.joinToString()),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(text = article.summary, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onReadMoreClick) {
                Icon(imageVector = NewsIcons.OpenInNew, contentDescription = null)
                Text(
                    text = stringResource(R.string.feature_article_read_more),
                    modifier = Modifier.padding(start = Spacing.sm),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun ArticleScreenPreview() {
    NewsTheme(dynamicColor = false) {
        ArticleScreen(
            state = ArticleUiState.Found(PreviewData.articles.first()),
            onBackClick = {},
            onBookmarkClick = {},
        )
    }
}
