package com.enterprise.news.core.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.enterprise.news.core.database.NewsDatabase
import com.enterprise.news.core.testing.FakeNewsNetworkDataSource
import com.enterprise.news.core.testing.FixedClock
import com.enterprise.news.core.testing.testArticleDto
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exercises the real Room database (in memory, via Robolectric) against a fake network. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OfflineFirstArticleRepositoryTest {
    private val network = FakeNewsNetworkDataSource()
    private val clock = FixedClock(Instant.parse("2024-12-15T00:00:00Z"))
    private lateinit var database: NewsDatabase
    private lateinit var repository: OfflineFirstArticleRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, NewsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = OfflineFirstArticleRepository(
            articleDao = database.articleDao(),
            bookmarkDao = database.bookmarkDao(),
            network = network,
            clock = clock,
            ioDispatcher = UnconfinedTestDispatcher(),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `refresh stores network articles newest first`() = runTest {
        network.articles = listOf(
            testArticleDto(id = 1, publishedAt = "2024-12-10T00:00:00Z"),
            testArticleDto(id = 2, publishedAt = "2024-12-12T00:00:00Z"),
        )

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertEquals(listOf(2L, 1L), repository.observeArticles().first().map { it.id })
    }

    @Test
    fun `failed refresh reports failure and keeps cached articles`() = runTest {
        network.articles = listOf(testArticleDto(id = 1, publishedAt = "2024-12-10T00:00:00Z"))
        repository.refresh()

        network.failure = IOException("offline")
        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(listOf(1L), repository.observeArticles().first().map { it.id })
    }

    @Test
    fun `bookmarks survive a refresh that updates the article`() = runTest {
        network.articles = listOf(testArticleDto(id = 1, title = "Before", publishedAt = "2024-12-10T00:00:00Z"))
        repository.refresh()
        repository.setBookmarked(id = 1, bookmarked = true)

        network.articles = listOf(testArticleDto(id = 1, title = "After", publishedAt = "2024-12-10T00:00:00Z"))
        repository.refresh()

        val article = repository.observeArticle(1).first()
        assertEquals("After", article?.title)
        assertTrue(article?.isBookmarked == true)
        assertEquals(listOf(1L), repository.observeBookmarks().first().map { it.id })
    }

    @Test
    fun `removing a bookmark removes it from the bookmarks list`() = runTest {
        network.articles = listOf(testArticleDto(id = 1, publishedAt = "2024-12-10T00:00:00Z"))
        repository.refresh()
        repository.setBookmarked(id = 1, bookmarked = true)

        repository.setBookmarked(id = 1, bookmarked = false)

        assertTrue(repository.observeBookmarks().first().isEmpty())
    }

    @Test
    fun `articles with an unparseable date are skipped without failing the sync`() = runTest {
        network.articles = listOf(
            testArticleDto(id = 1, publishedAt = "not a date"),
            testArticleDto(id = 2, publishedAt = "2024-12-10T00:00:00Z"),
        )

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertEquals(listOf(2L), repository.observeArticles().first().map { it.id })
    }

    @Test
    fun `old articles are pruned but bookmarked ones are kept`() = runTest {
        clock.instant = Instant.parse("2024-10-05T00:00:00Z")
        network.articles = listOf(
            testArticleDto(id = 1, publishedAt = "2024-10-01T00:00:00Z"),
            testArticleDto(id = 2, publishedAt = "2024-10-02T00:00:00Z"),
            testArticleDto(id = 3, publishedAt = "2024-10-04T00:00:00Z"),
        )
        repository.refresh()
        repository.setBookmarked(id = 1, bookmarked = true)

        clock.instant = Instant.parse("2024-12-15T00:00:00Z")
        network.articles = listOf(testArticleDto(id = 4, publishedAt = "2024-12-14T00:00:00Z"))
        repository.refresh()

        val ids = repository.observeArticles().first().map { it.id }.toSet()
        assertEquals(setOf(1L, 4L), ids)
    }

    @Test
    fun `unknown article emits null`() = runTest {
        assertNull(repository.observeArticle(404).first())
    }
}
