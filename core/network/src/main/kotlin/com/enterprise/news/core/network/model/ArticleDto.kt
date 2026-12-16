package com.enterprise.news.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Paged envelope returned by `GET /v4/articles/`. */
@Serializable
data class ArticlesResponseDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<ArticleDto> = emptyList(),
)

@Serializable
data class ArticleDto(
    val id: Long,
    val title: String,
    val authors: List<AuthorDto> = emptyList(),
    val url: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("news_site") val newsSite: String = "",
    val summary: String = "",
    @SerialName("published_at") val publishedAt: String,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class AuthorDto(
    val name: String,
)
