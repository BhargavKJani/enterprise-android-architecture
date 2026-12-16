package com.enterprise.news.core.domain.service

import kotlinx.coroutines.flow.Flow

/** Reports whether the device currently has an internet-capable network. */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}

/** Keeps the local store fresh in the background. */
interface SyncManager {
    /** Idempotent: safe to call on every app start. */
    fun schedulePeriodicSync()
}
