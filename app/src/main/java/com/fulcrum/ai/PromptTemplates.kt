package com.fulcrum.ai

import com.fulcrum.data.model.FocusSettings
import com.fulcrum.data.model.HomeworkTask
import com.fulcrum.data.model.SubmissionRequest

object PromptTemplates {
    fun generatorPrompt(settings: FocusSettings): String = """
Task Generator -> return strict JSON only.
{
 "tasks":[
   {"subject":"...","prompt":"...","submissionType":"answer|photo|explanation","rubric":"...","difficulty":1-5}
 ]
}
Generate ${settings.dailyTaskCount} tasks using subjects ${settings.subjects.joinToString()} at difficulty ${settings.difficulty}.
""".trimIndent()

    fun verifierPrompt(task: HomeworkTask, submission: SubmissionRequest): String = """
Verifier -> return strict JSON only.
{
 "score":0-100,
 "pass":true/false,
 "confidence":0-1,
 "feedback":"...",
 "followUpQuestion":null or "..."
}
Task: ${task.prompt}
Rubric: ${task.rubric}
Submission(answer=${submission.answer}, photoUri=${submission.photoUri}, explanation=${submission.explanation})
If confidence < 0.6 ask follow up question.
""".trimIndent()
}
