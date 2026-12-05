package com.yourstudio.netpulse

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.yourstudio.netpulse.worker.PruneOldDataWorker
import java.util.concurrent.TimeUnit

class NetPulseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleDailyPruning()
    }

    private fun scheduleDailyPruning() {
        val request = PeriodicWorkRequestBuilder<PruneOldDataWorker>(1, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder().setRequiresBatteryNotLow(true).build()
            )
            .setInitialDelay(2, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "prune_old_data",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
