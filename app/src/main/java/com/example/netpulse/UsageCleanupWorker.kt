package com.example.netpulse

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class UsageCleanupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result =
        try {
            UsageRepository(applicationContext).pruneOldData()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
}
