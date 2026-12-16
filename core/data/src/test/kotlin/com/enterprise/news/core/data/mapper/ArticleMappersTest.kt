package com.enterprise.news.core.data.mapper

import com.enterprise.news.core.database.model.ArticleEntity
import com.enterprise.news.core.database.model.ArticleWithBookmark
import com.enterprise.news.core.network.model.ArticleDto
import com.enterprise.news.core.testing.testArticleDto
import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleMappersTest {
    @Test
    fun `dto maps to entity with epoch millis`() {
        val entity = testArticleDto(id = 7, publishedAt = "2024-12-01T10:00:00Z").toEntityOrNull()

        assertEquals(7L, entity?.id)
        assertEquals(Instant.parse("2024-12-01T10:00:00Z").toEpochMilliseconds(), entity?.publishedAtMillis)
        assertEquals(listOf("Jane Doe"), entity?.authors)
    }

    @Test
    fun `dto with an unparseable date is dropped`() {
        assertNull(testArticleDto(publishedAt = "yesterday-ish").toEntityOrNull())
    }

    @Test
    fun `blank image url becomes null and text is trimmed`() {
        val dto: ArticleDto = testArticleDto().copy(imageUrl = "   ", title = "  Padded title  ")

        val entity = dto.toEntityOrNull()

        assertNull(entity?.imageUrl)
        assertEquals("Padded title", entity?.title)
    }

    @Test
    fun `entity with bookmark flag maps to the domain model`() {
        val row = ArticleWithBookmark(
            article = ArticleEntity(
                id = 3,
                title = "Title",
                summary = "Summary",
                url = "https://example.com/3",
                imageUrl = "https://example.com/3.jpg",
                newsSite = "Example News",
                authors = listOf("A", "B"),
                publishedAtMillis = 1_700_000_000_000,
            ),
            isBookmarked = true,
        )

        val article = row.toModel()

        assertEquals(3L, article.id)
        assertEquals(listOf("A", "B"), article.authors)
        assertEquals(Instant.fromEpochMilliseconds(1_700_000_000_000), article.publishedAt)
        assertTrue(article.isBookmarked)
    }
}
