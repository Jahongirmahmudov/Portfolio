package com.fulcrum.data.repository

import com.fulcrum.ai.AiClient
import com.fulcrum.ai.PromptTemplates
import com.fulcrum.data.local.FulcrumDao
import com.fulcrum.data.model.FocusSettings
import com.fulcrum.data.model.HomeworkTask
import com.fulcrum.data.model.SubmissionRequest
import com.fulcrum.data.model.TaskEntity
import com.fulcrum.data.model.toDomain
import com.fulcrum.data.model.toEntity
import java.time.LocalDate

class FulcrumRepository(
    private val dao: FulcrumDao,
    private val aiClient: AiClient
) {
    suspend fun getSettings(): FocusSettings = dao.getSettings()?.toDomain() ?: FocusSettings()

    suspend fun saveSettings(settings: FocusSettings) {
        dao.upsertSettings(settings.toEntity())
    }

    suspend fun getTodayTasks(): List<HomeworkTask> =
        dao.getTasksForDay(epochDay()).map { it.toDomain() }

    suspend fun generateDailyTasks(settings: FocusSettings) {
        val response = aiClient.generateTasks(PromptTemplates.generatorPrompt(settings))
        val day = epochDay()
        dao.cleanupOldTasks(day)
        dao.insertTasks(
            response.tasks.take(settings.dailyTaskCount).map {
                TaskEntity(
                    dayEpoch = day,
                    subject = it.subject,
                    prompt = it.prompt,
                    submissionType = it.submissionType,
                    rubric = it.rubric,
                    difficulty = it.difficulty,
                    completed = false,
                    score = 0,
                    feedback = "",
                    confidence = 0f,
                    followUpQuestion = null
                )
            }
        )
    }

    suspend fun submit(taskId: Long, submission: SubmissionRequest): HomeworkTask? {
        val current = dao.getTasksForDay(epochDay()).firstOrNull { it.id == taskId } ?: return null
        val verify = aiClient.verify(PromptTemplates.verifierPrompt(current.toDomain(), submission))
        val updated = current.copy(
            completed = verify.pass,
            score = verify.score,
            feedback = verify.feedback,
            confidence = verify.confidence,
            followUpQuestion = verify.followUpQuestion
        )
        dao.updateTask(updated)
        return updated.toDomain()
    }

    private fun epochDay(): Long = LocalDate.now().toEpochDay()
}
