package com.enterprise.news.core.testing

import com.enterprise.news.core.model.Article
import com.enterprise.news.core.network.model.ArticleDto
import com.enterprise.news.core.network.model.AuthorDto
import kotlinx.datetime.Instant

fun testArticle(
    id: Long = 1,
    title: String = "Article $id",
    isBookmarked: Boolean = false,
    publishedAt: Instant = Instant.parse("2024-12-01T10:00:00Z"),
) = Article(
    id = id,
    title = title,
    summary = "Summary of article $id",
    url = "https://example.com/articles/$id",
    imageUrl = null,
    newsSite = "Example News",
    authors = listOf("Jane Doe"),
    publishedAt = publishedAt,
    isBookmarked = isBookmarked,
)

fun testArticleDto(id: Long = 1, title: String = "Article $id", publishedAt: String = "2024-12-01T10:00:00Z") =
    ArticleDto(
        id = id,
        title = title,
        authors = listOf(AuthorDto(name = "Jane Doe")),
        url = "https://example.com/articles/$id",
        imageUrl = null,
        newsSite = "Example News",
        summary = "Summary of article $id",
        publishedAt = publishedAt,
        updatedAt = publishedAt,
    )
