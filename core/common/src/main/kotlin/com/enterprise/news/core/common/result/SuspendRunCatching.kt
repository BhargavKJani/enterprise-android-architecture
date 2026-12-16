package com.enterprise.news.core.common.result

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching] but safe for coroutines: [CancellationException] is rethrown so structured
 * concurrency keeps working instead of being swallowed into a failed [Result].
 */
@Suppress("TooGenericExceptionCaught")
suspend fun <T> suspendRunCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }
