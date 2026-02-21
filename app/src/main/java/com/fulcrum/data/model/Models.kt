package com.fulcrum.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_settings")
data class FocusSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val startMinutes: Int,
    val endMinutes: Int,
    val subjectsCsv: String,
    val difficulty: Int,
    val dailyTaskCount: Int,
    val minPassScore: Int,
    val emergencyPauseUsedAtEpochDay: Long
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayEpoch: Long,
    val subject: String,
    val prompt: String,
    val submissionType: String,
    val rubric: String,
    val difficulty: Int,
    val completed: Boolean,
    val score: Int,
    val feedback: String,
    val confidence: Float,
    val followUpQuestion: String?
)

data class FocusSettings(
    val startMinutes: Int = 8 * 60,
    val endMinutes: Int = 18 * 60,
    val subjects: List<String> = listOf("Math", "Science"),
    val difficulty: Int = 3,
    val dailyTaskCount: Int = 3,
    val minPassScore: Int = 80,
    val emergencyPauseUsedAtEpochDay: Long = -1
)

data class HomeworkTask(
    val id: Long,
    val subject: String,
    val prompt: String,
    val submissionType: String,
    val rubric: String,
    val difficulty: Int,
    val completed: Boolean,
    val score: Int,
    val feedback: String,
    val confidence: Float,
    val followUpQuestion: String?
)

data class SubmissionRequest(
    val answer: String?,
    val photoUri: String?,
    val explanation: String?
)

fun FocusSettingsEntity.toDomain() = FocusSettings(
    startMinutes = startMinutes,
    endMinutes = endMinutes,
    subjects = subjectsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
    difficulty = difficulty,
    dailyTaskCount = dailyTaskCount,
    minPassScore = minPassScore,
    emergencyPauseUsedAtEpochDay = emergencyPauseUsedAtEpochDay
)

fun FocusSettings.toEntity() = FocusSettingsEntity(
    startMinutes = startMinutes,
    endMinutes = endMinutes,
    subjectsCsv = subjects.joinToString(","),
    difficulty = difficulty,
    dailyTaskCount = dailyTaskCount,
    minPassScore = minPassScore,
    emergencyPauseUsedAtEpochDay = emergencyPauseUsedAtEpochDay
)

fun TaskEntity.toDomain() = HomeworkTask(
    id = id,
    subject = subject,
    prompt = prompt,
    submissionType = submissionType,
    rubric = rubric,
    difficulty = difficulty,
    completed = completed,
    score = score,
    feedback = feedback,
    confidence = confidence,
    followUpQuestion = followUpQuestion
)
