package com.enterprise.news.core.network

import com.enterprise.news.core.network.model.ArticleDto
import com.enterprise.news.core.network.retrofit.NewsApi
import javax.inject.Inject
import javax.inject.Singleton

/** Remote source of articles. Kept as an interface so the data layer can be tested with fakes. */
interface NewsNetworkDataSource {
    suspend fun getArticles(limit: Int, offset: Int = 0): List<ArticleDto>
}

@Singleton
class RetrofitNewsNetwork @Inject constructor(
    private val api: NewsApi,
) : NewsNetworkDataSource {
    override suspend fun getArticles(limit: Int, offset: Int): List<ArticleDto> =
        api.getArticles(limit = limit, offset = offset).results
}
