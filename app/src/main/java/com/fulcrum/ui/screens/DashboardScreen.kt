package com.fulcrum.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fulcrum.data.model.FocusSettings
import com.fulcrum.data.model.SubmissionRequest
import com.fulcrum.ui.components.ProgressRing
import com.fulcrum.ui.viewmodel.MainUiState

@Composable
fun DashboardScreen(
    state: MainUiState,
    onGrantOverlay: () -> Unit,
    onStartShield: () -> Unit,
    onStopShield: () -> Unit,
    onGenerateTasks: () -> Unit,
    onSubmitTask: (Long, SubmissionRequest) -> Unit,
    onSaveSettings: (FocusSettings) -> Unit
) {
    val subject = remember { mutableStateOf(state.settings.subjects.joinToString(",")) }
    val difficulty = remember { mutableStateOf(state.settings.difficulty.toString()) }
    val count = remember { mutableStateOf(state.settings.dailyTaskCount.toString()) }
    val threshold = remember { mutableStateOf(state.settings.minPassScore.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Fulcrum", style = MaterialTheme.typography.headlineMedium)
            Text("Strict focus mode", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ProgressRing(progress = state.progress)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tasks remaining: ${state.remainingTasks}")
                    Text("Time left: ${state.timeLeftLabel}")
                    Text("Streak: ${state.streakDays} days")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Settings", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(subject.value, { subject.value = it }, label = { Text("Subjects csv") })
                    OutlinedTextField(difficulty.value, { difficulty.value = it }, label = { Text("Difficulty 1-5") })
                    OutlinedTextField(count.value, { count.value = it }, label = { Text("Daily tasks") })
                    OutlinedTextField(threshold.value, { threshold.value = it }, label = { Text("Min pass score") })
                    Button(onClick = {
                        onSaveSettings(
                            state.settings.copy(
                                subjects = subject.value.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                difficulty = difficulty.value.toIntOrNull() ?: 3,
                                dailyTaskCount = count.value.toIntOrNull() ?: 3,
                                minPassScore = threshold.value.toIntOrNull() ?: 80
                            )
                        )
                    }) { Text("Save") }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onGrantOverlay) { Text("Grant Overlay") }
                Button(onClick = onStartShield, enabled = state.canStartShield) { Text("Start Shield") }
                Button(onClick = onStopShield) { Text("Stop Shield") }
            }
        }

        item { Button(onClick = onGenerateTasks) { Text("Generate Daily Tasks") } }

        items(state.tasks) { task ->
            Card {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${task.subject} • d${task.difficulty}")
                    Text(task.prompt)
                    Text("Type: ${task.submissionType}")
                    Text("Rubric: ${task.rubric}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = {
                        onSubmitTask(task.id, SubmissionRequest(answer = "User response", photoUri = null, explanation = null))
                    }, enabled = !task.completed) {
                        Text(if (task.completed) "Scored ${task.score}" else "Submit proof")
                    }
                }
            }
        }

        if (state.notice.isNotBlank()) {
            item { Text(state.notice, color = MaterialTheme.colorScheme.primary) }
        }
    }
}
