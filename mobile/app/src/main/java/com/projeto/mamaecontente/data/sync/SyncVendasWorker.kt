package com.projeto.mamaecontente.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.projeto.mamaecontente.auth.AuthManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncVendasWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val processor: OfflineVendaSyncProcessor
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!AuthManager.isLoggedIn() && AuthManager.getRefreshToken().isNullOrBlank()) {
            return Result.success()
        }
        val batchResult = processor.syncAll()
        return if (batchResult.needsRetry && runAttemptCount < MAX_RETRY_ATTEMPTS) {
            Result.retry()
        } else {
            Result.success()
        }
    }

    companion object {
        const val MAX_RETRY_ATTEMPTS = 5
    }
}
