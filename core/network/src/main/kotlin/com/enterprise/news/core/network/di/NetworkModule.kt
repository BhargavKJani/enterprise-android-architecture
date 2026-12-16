package com.enterprise.news.core.network.di

import com.enterprise.news.core.network.BuildConfig
import com.enterprise.news.core.network.NewsJson
import com.enterprise.news.core.network.NewsNetworkDataSource
import com.enterprise.news.core.network.RetrofitNewsNetwork
import com.enterprise.news.core.network.retrofit.NewsApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val CONNECT_TIMEOUT_SECONDS = 15L
private const val READ_TIMEOUT_SECONDS = 20L
private const val CALL_TIMEOUT_SECONDS = 30L

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingsModule {
    @Binds
    abstract fun bindsNewsNetworkDataSource(impl: RetrofitNewsNetwork): NewsNetworkDataSource
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkProvidersModule {
    @Provides
    @Singleton
    fun providesJson(): Json = NewsJson

    @Provides
    @Singleton
    fun providesOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .build()

    @Provides
    @Singleton
    fun providesNewsApi(client: OkHttpClient, json: Json): NewsApi = Retrofit.Builder()
        .baseUrl(BuildConfig.NEWS_API_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(NewsApi::class.java)
}
