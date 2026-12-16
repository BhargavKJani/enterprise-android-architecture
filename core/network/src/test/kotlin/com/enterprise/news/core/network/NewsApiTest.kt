package com.enterprise.news.core.network

import com.enterprise.news.core.network.retrofit.NewsApi
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class NewsApiTest {
    private val server = MockWebServer()
    private lateinit var api: NewsApi

    @Before
    fun setUp() {
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(NewsJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(NewsApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `parses articles and ignores unknown fields`() = runTest {
        server.enqueue(MockResponse().setBody(ARTICLES_JSON))

        val response = api.getArticles(limit = 2)

        assertEquals(2, response.count)
        assertEquals(2, response.results.size)
        val first = response.results.first()
        assertEquals(101L, first.id)
        assertEquals("Launch window opens", first.title)
        assertEquals("Example News", first.newsSite)
        assertEquals(listOf("Jane Doe"), first.authors.map { it.name })
        assertEquals("2024-12-10T08:30:00Z", first.publishedAt)
    }

    @Test
    fun `treats a null or missing image as null`() = runTest {
        server.enqueue(MockResponse().setBody(ARTICLES_JSON))

        val response = api.getArticles(limit = 2)

        assertNull(response.results[1].imageUrl)
    }

    @Test
    fun `sends pagination and ordering query parameters`() = runTest {
        server.enqueue(MockResponse().setBody(ARTICLES_JSON))

        api.getArticles(limit = 25, offset = 50)

        val url = server.takeRequest().requestUrl
        assertEquals("/v4/articles/", url?.encodedPath)
        assertEquals("25", url?.queryParameter("limit"))
        assertEquals("50", url?.queryParameter("offset"))
        assertEquals("-published_at", url?.queryParameter("ordering"))
    }

    @Test
    fun `server errors surface as HttpException`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))

        try {
            api.getArticles(limit = 10)
            fail("Expected an HttpException")
        } catch (expected: HttpException) {
            assertEquals(503, expected.code())
        }
    }

    private companion object {
        const val ARTICLES_JSON = """
            {
              "count": 2,
              "next": null,
              "previous": null,
              "some_new_field": "ignored",
              "results": [
                {
                  "id": 101,
                  "title": "Launch window opens",
                  "authors": [{ "name": "Jane Doe", "socials": null }],
                  "url": "https://example.com/launch",
                  "image_url": "https://example.com/launch.jpg",
                  "news_site": "Example News",
                  "summary": "A new launch window has opened.",
                  "published_at": "2024-12-10T08:30:00Z",
                  "updated_at": "2024-12-10T09:00:00Z",
                  "featured": false,
                  "launches": [],
                  "events": []
                },
                {
                  "id": 102,
                  "title": "Telescope reaches orbit",
                  "authors": [],
                  "url": "https://example.com/telescope",
                  "image_url": null,
                  "news_site": "Example News",
                  "summary": "",
                  "published_at": "2024-12-09T12:00:00Z"
                }
              ]
            }
        """
    }
}
