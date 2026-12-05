package com.yourstudio.netpulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yourstudio.netpulse.data.NetPulseDatabase
import com.yourstudio.netpulse.data.UsageRepository

class PruneOldDataWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        UsageRepository(
            NetPulseDatabase.getInstance(applicationContext).dailyUsageDao()
        ).pruneOldData()
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }
}
