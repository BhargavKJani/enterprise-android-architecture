package com.enterprise.news.core.network.retrofit

import com.enterprise.news.core.network.model.ArticlesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit definition of the public Spaceflight News API (https://api.spaceflightnewsapi.net). */
interface NewsApi {
    @GET("v4/articles/")
    suspend fun getArticles(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
        @Query("ordering") ordering: String = "-published_at",
    ): ArticlesResponseDto
}
