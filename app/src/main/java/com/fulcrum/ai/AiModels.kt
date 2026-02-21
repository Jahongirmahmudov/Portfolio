package com.fulcrum.ai

import kotlinx.serialization.Serializable

@Serializable
data class TaskGeneratorResponse(val tasks: List<GeneratedTask>)

@Serializable
data class GeneratedTask(
    val subject: String,
    val prompt: String,
    val submissionType: String,
    val rubric: String,
    val difficulty: Int
)

@Serializable
data class VerifyResponse(
    val score: Int,
    val pass: Boolean,
    val confidence: Float,
    val feedback: String,
    val followUpQuestion: String? = null
)
