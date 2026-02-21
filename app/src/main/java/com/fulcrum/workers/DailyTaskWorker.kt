package com.fulcrum.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fulcrum.ai.AiClient
import com.fulcrum.data.local.FulcrumDatabase
import com.fulcrum.data.repository.FulcrumRepository

class DailyTaskWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {
        val db = FulcrumDatabase.get(applicationContext)
        val repository = FulcrumRepository(db.dao(), AiClient(endpoint = "", apiKey = null))
        val settings = repository.getSettings()
        repository.generateDailyTasks(settings)
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "daily_task_generation"
    }
}
