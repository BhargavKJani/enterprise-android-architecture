package com.enterprise.news.core.data.di

import com.enterprise.news.core.data.repository.OfflineFirstArticleRepository
import com.enterprise.news.core.data.sync.WorkManagerSyncManager
import com.enterprise.news.core.data.util.ConnectivityManagerNetworkMonitor
import com.enterprise.news.core.domain.repository.ArticleRepository
import com.enterprise.news.core.domain.service.NetworkMonitor
import com.enterprise.news.core.domain.service.SyncManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindsArticleRepository(impl: OfflineFirstArticleRepository): ArticleRepository

    @Binds
    abstract fun bindsNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor

    @Binds
    abstract fun bindsSyncManager(impl: WorkManagerSyncManager): SyncManager
}
