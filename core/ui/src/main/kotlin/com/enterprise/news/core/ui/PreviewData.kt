package com.enterprise.news.core.ui

import com.enterprise.news.core.model.Article
import kotlinx.datetime.Instant

/** Sample content for `@Preview` functions. Not used at runtime. */
object PreviewData {
    val articles: List<Article> = listOf(
        Article(
            id = 1,
            title = "Reusable booster completes its tenth flight",
            summary = "The first stage landed on a drone ship after delivering a batch of satellites to orbit.",
            url = "https://example.com/articles/1",
            imageUrl = null,
            newsSite = "Example News",
            authors = listOf("Jane Doe"),
            publishedAt = Instant.parse("2024-12-10T08:30:00Z"),
            isBookmarked = false,
        ),
        Article(
            id = 2,
            title = "Space telescope returns first images",
            summary = "Engineers confirmed the instrument is healthy and focused ahead of schedule.",
            url = "https://example.com/articles/2",
            imageUrl = null,
            newsSite = "Example News",
            authors = emptyList(),
            publishedAt = Instant.parse("2024-12-09T12:00:00Z"),
            isBookmarked = true,
        ),
    )
}
