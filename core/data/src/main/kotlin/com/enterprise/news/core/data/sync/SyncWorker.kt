package com.enterprise.news.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.enterprise.news.core.domain.repository.ArticleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Background job that refreshes the article cache. Retries with backoff a few times, then gives up. */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: ArticleRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = repository.refresh().fold(
        onSuccess = { Result.success() },
        onFailure = { if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure() },
    )

    private companion object {
        const val MAX_ATTEMPTS = 3
    }
}
