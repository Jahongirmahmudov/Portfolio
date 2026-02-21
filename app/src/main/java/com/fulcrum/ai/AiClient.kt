package com.fulcrum.ai

import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class AiClient(
    private val endpoint: String,
    private val apiKey: String? = null,
    private val client: OkHttpClient = OkHttpClient(),
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    fun generateTasks(prompt: String): TaskGeneratorResponse {
        val body = "{\"prompt\":${json.encodeToString(String.serializer(), prompt)}}"
        val responseBody = post(body)
        return runCatching { json.decodeFromString<TaskGeneratorResponse>(responseBody) }
            .getOrElse {
                TaskGeneratorResponse(
                    tasks = listOf(
                        GeneratedTask("Math", "Solve 12x + 8 = 44", "answer", "Show equation steps", 2),
                        GeneratedTask("Science", "Explain photosynthesis in 4 lines", "explanation", "Accuracy + clarity", 3)
                    )
                )
            }
    }

    fun verify(prompt: String): VerifyResponse {
        val body = "{\"prompt\":${json.encodeToString(String.serializer(), prompt)}}"
        val responseBody = post(body)
        return runCatching { json.decodeFromString<VerifyResponse>(responseBody) }
            .getOrElse {
                VerifyResponse(score = 78, pass = false, confidence = 0.58f, feedback = "Needs more detail", followUpQuestion = "Can you justify your method in 2 steps?")
            }
    }

    private fun post(payload: String): String {
        if (endpoint.isBlank()) return "{}"
        val request = Request.Builder()
            .url(endpoint)
            .header("Content-Type", "application/json")
            .apply { if (!apiKey.isNullOrBlank()) header("Authorization", "Bearer $apiKey") }
            .post(payload.toRequestBody("application/json".toMediaType()))
            .build()

        return client.newCall(request).execute().use { it.body?.string().orEmpty() }
    }
}
