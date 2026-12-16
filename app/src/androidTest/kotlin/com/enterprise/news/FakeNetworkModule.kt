package com.enterprise.news

import com.enterprise.news.core.network.NewsNetworkDataSource
import com.enterprise.news.core.network.di.NetworkBindingsModule
import com.enterprise.news.core.testing.FakeNewsNetworkDataSource
import com.enterprise.news.core.testing.testArticleDto
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** Replaces the real network binding so instrumented tests never hit the internet. */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkBindingsModule::class],
)
object FakeNetworkModule {
    @Provides
    @Singleton
    fun providesNewsNetworkDataSource(): NewsNetworkDataSource = FakeNewsNetworkDataSource().apply {
        articles = listOf(
            testArticleDto(id = 1, title = "Rocket test flight", publishedAt = "2099-01-02T00:00:00Z"),
            testArticleDto(id = 2, title = "Lunar lander update", publishedAt = "2099-01-01T00:00:00Z"),
        )
    }
}
