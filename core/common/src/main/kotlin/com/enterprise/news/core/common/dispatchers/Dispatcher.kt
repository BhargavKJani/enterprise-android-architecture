package com.enterprise.news.core.common.dispatchers

import javax.inject.Qualifier

/** Qualifier for injecting a specific [kotlinx.coroutines.CoroutineDispatcher]. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: AppDispatchers)

enum class AppDispatchers {
    Default,
    IO,
}
