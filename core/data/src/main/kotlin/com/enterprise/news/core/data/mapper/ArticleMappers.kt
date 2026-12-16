package com.enterprise.news.core.data.mapper

import com.enterprise.news.core.database.model.ArticleEntity
import com.enterprise.news.core.database.model.ArticleWithBookmark
import com.enterprise.news.core.model.Article
import com.enterprise.news.core.network.model.ArticleDto
import kotlinx.datetime.Instant

/**
 * Network -> database. Returns `null` for a row whose timestamp cannot be parsed so a single bad
 * record from the server never fails a whole sync.
 */
fun ArticleDto.toEntityOrNull(): ArticleEntity? {
    val published = runCatching { Instant.parse(publishedAt) }.getOrNull() ?: return null
    return ArticleEntity(
        id = id,
        title = title.trim(),
        summary = summary.trim(),
        url = url,
        imageUrl = imageUrl?.takeIf { it.isNotBlank() },
        newsSite = newsSite,
        authors = authors.map { it.name },
        publishedAtMillis = published.toEpochMilliseconds(),
    )
}

/** Database -> domain. */
fun ArticleWithBookmark.toModel(): Article = Article(
    id = article.id,
    title = article.title,
    summary = article.summary,
    url = article.url,
    imageUrl = article.imageUrl,
    newsSite = article.newsSite,
    authors = article.authors,
    publishedAt = Instant.fromEpochMilliseconds(article.publishedAtMillis),
    isBookmarked = isBookmarked,
)
