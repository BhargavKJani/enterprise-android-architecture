package com.enterprise.news.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.enterprise.news.core.database.dao.ArticleDao
import com.enterprise.news.core.database.dao.BookmarkDao
import com.enterprise.news.core.database.model.ArticleEntity
import com.enterprise.news.core.database.model.BookmarkEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArticleDaoTest {
    private lateinit var database: NewsDatabase
    private lateinit var articleDao: ArticleDao
    private lateinit var bookmarkDao: BookmarkDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NewsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        articleDao = database.articleDao()
        bookmarkDao = database.bookmarkDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `articles are returned newest first`() = runTest {
        articleDao.upsertArticles(listOf(entity(1, publishedAt = 1_000), entity(2, publishedAt = 3_000)))
        articleDao.upsertArticles(listOf(entity(3, publishedAt = 2_000)))

        val ids = articleDao.observeArticles().first().map { it.article.id }

        assertEquals(listOf(2L, 3L, 1L), ids)
    }

    @Test
    fun `bookmark flag comes from the bookmarks table`() = runTest {
        articleDao.upsertArticles(listOf(entity(1), entity(2)))
        bookmarkDao.insert(BookmarkEntity(articleId = 2, createdAtMillis = 10))

        val byId = articleDao.observeArticles().first().associateBy { it.article.id }

        assertFalse(byId.getValue(1).isBookmarked)
        assertTrue(byId.getValue(2).isBookmarked)
    }

    @Test
    fun `upserting an article keeps its bookmark`() = runTest {
        articleDao.upsertArticles(listOf(entity(1, title = "Old title")))
        bookmarkDao.insert(BookmarkEntity(articleId = 1, createdAtMillis = 10))

        articleDao.upsertArticles(listOf(entity(1, title = "New title")))

        val article = articleDao.observeArticle(1).first()
        assertEquals("New title", article?.article?.title)
        assertTrue(article?.isBookmarked == true)
    }

    @Test
    fun `removing a bookmark clears the flag`() = runTest {
        articleDao.upsertArticles(listOf(entity(1)))
        bookmarkDao.insert(BookmarkEntity(articleId = 1, createdAtMillis = 10))

        bookmarkDao.delete(articleId = 1)

        assertFalse(articleDao.observeArticle(1).first()?.isBookmarked == true)
        assertTrue(articleDao.observeBookmarkedArticles().first().isEmpty())
    }

    @Test
    fun `bookmarked articles are ordered by when they were bookmarked`() = runTest {
        articleDao.upsertArticles(listOf(entity(1), entity(2), entity(3)))
        bookmarkDao.insert(BookmarkEntity(articleId = 1, createdAtMillis = 100))
        bookmarkDao.insert(BookmarkEntity(articleId = 3, createdAtMillis = 300))
        bookmarkDao.insert(BookmarkEntity(articleId = 2, createdAtMillis = 200))

        val ids = articleDao.observeBookmarkedArticles().first().map { it.article.id }

        assertEquals(listOf(3L, 2L, 1L), ids)
    }

    @Test
    fun `pruning removes old articles but keeps bookmarked ones`() = runTest {
        articleDao.upsertArticles(
            listOf(
                entity(1, publishedAt = 100),
                entity(2, publishedAt = 100),
                entity(3, publishedAt = 5_000),
            ),
        )
        bookmarkDao.insert(BookmarkEntity(articleId = 1, createdAtMillis = 10))

        val deleted = articleDao.pruneOlderThan(cutoffMillis = 1_000)

        assertEquals(1, deleted)
        assertEquals(setOf(1L, 3L), articleDao.observeArticles().first().map { it.article.id }.toSet())
    }

    @Test
    fun `unknown article id emits null`() = runTest {
        assertNull(articleDao.observeArticle(404).first())
    }

    @Test
    fun `authors round trip through the type converter`() = runTest {
        articleDao.upsertArticles(listOf(entity(1).copy(authors = listOf("Ada Lovelace", "Grace Hopper"))))

        val authors = articleDao.observeArticle(1).first()?.article?.authors

        assertEquals(listOf("Ada Lovelace", "Grace Hopper"), authors)
    }

    private fun entity(id: Long, title: String = "Article $id", publishedAt: Long = id * 1_000) = ArticleEntity(
        id = id,
        title = title,
        summary = "Summary $id",
        url = "https://example.com/$id",
        imageUrl = null,
        newsSite = "Example News",
        authors = emptyList(),
        publishedAtMillis = publishedAt,
    )
}
