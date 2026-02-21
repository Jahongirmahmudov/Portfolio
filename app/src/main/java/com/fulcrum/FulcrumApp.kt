package com.fulcrum

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fulcrum.workers.DailyTaskWorker
import java.util.concurrent.TimeUnit

class FulcrumApp : Application() {
    override fun onCreate() {
        super.onCreate()
        scheduleDailyGeneration()
    }

    private fun scheduleDailyGeneration() {
        val request = PeriodicWorkRequestBuilder<DailyTaskWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            DailyTaskWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
