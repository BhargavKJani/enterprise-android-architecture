package com.enterprise.news.core.model

import kotlinx.datetime.Instant

/** A news article as seen by the rest of the app. Pure Kotlin - no framework or persistence types. */
data class Article(
    val id: Long,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String?,
    val newsSite: String,
    val authors: List<String>,
    val publishedAt: Instant,
    val isBookmarked: Boolean,
)
