package com.enterprise.news.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.enterprise.news.core.designsystem.icon.NewsIcons
import com.enterprise.news.core.designsystem.theme.NewsTheme
import com.enterprise.news.core.designsystem.theme.Spacing
import com.enterprise.news.core.model.Article
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant

private const val IMAGE_ASPECT_RATIO = 16f / 9f
private const val TITLE_MAX_LINES = 3
private const val SUMMARY_MAX_LINES = 3

/** A news article summary card with a bookmark toggle. Stateless: all behaviour is hoisted. */
@Composable
fun ArticleCard(
    article: Article,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("article:${article.id}"),
    ) {
        Column {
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
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = TITLE_MAX_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.core_ui_published_by,
                        article.newsSite,
                        rememberFormattedDate(article.publishedAt),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = SUMMARY_MAX_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    BookmarkButton(isBookmarked = article.isBookmarked, onClick = onBookmarkClick)
                }
            }
        }
    }
}

@Composable
fun BookmarkButton(
    isBookmarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (isBookmarked) NewsIcons.Bookmark else NewsIcons.BookmarkBorder,
            contentDescription = stringResource(
                if (isBookmarked) R.string.core_ui_remove_bookmark else R.string.core_ui_add_bookmark,
            ),
        )
    }
}

@Composable
fun rememberFormattedDate(instant: Instant): String = remember(instant) {
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withZone(ZoneId.systemDefault())
        .format(instant.toJavaInstant())
}

@Preview(showBackground = true)
@Composable
internal fun ArticleCardPreview() {
    NewsTheme(dynamicColor = false) {
        ArticleCard(
            article = PreviewData.articles.first(),
            onClick = {},
            onBookmarkClick = {},
        )
    }
}
