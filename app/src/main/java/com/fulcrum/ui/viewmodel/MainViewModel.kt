package com.fulcrum.ui.viewmodel

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fulcrum.ai.AiClient
import com.fulcrum.data.local.FulcrumDatabase
import com.fulcrum.data.model.FocusSettings
import com.fulcrum.data.model.HomeworkTask
import com.fulcrum.data.model.SubmissionRequest
import com.fulcrum.data.repository.FulcrumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

class MainViewModel(
    private val appContext: Context,
    private val repository: FulcrumRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: MainUiState get() = _uiState.value
    val stateFlow: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = repository.getSettings()
            val tasks = repository.getTodayTasks()
            _uiState.update { it.copy(settings = settings, tasks = tasks) }
            refreshDerivedState()
        }
    }

    fun refreshPermissions() {
        _uiState.update { it.copy(canStartShield = Settings.canDrawOverlays(appContext)) }
    }

    fun saveSettings(settings: FocusSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            _uiState.update { it.copy(settings = settings, notice = "Settings saved") }
            refreshDerivedState()
        }
    }

    fun generateDailyTasks() {
        viewModelScope.launch {
            val settings = _uiState.value.settings
            repository.generateDailyTasks(settings)
            _uiState.update { it.copy(tasks = repository.getTodayTasks(), notice = "Daily tasks generated") }
            refreshDerivedState()
        }
    }

    fun submitTask(taskId: Long, request: SubmissionRequest) {
        viewModelScope.launch {
            val result = repository.submit(taskId, request)
            _uiState.update {
                it.copy(
                    tasks = repository.getTodayTasks(),
                    notice = result?.let { task ->
                        if (task.followUpQuestion != null && task.confidence < 0.6f) {
                            "Low confidence: ${task.followUpQuestion}"
                        } else {
                            "Score ${task.score}: ${task.feedback}"
                        }
                    } ?: "Task not found"
                )
            }
            refreshDerivedState()
        }
    }

    private fun refreshDerivedState() {
        val state = _uiState.value
        val scored = state.tasks.sumOf { it.score }
        val denominator = (state.tasks.size * 100).coerceAtLeast(1)
        val avg = scored / state.tasks.size.coerceAtLeast(1)
        val remaining = state.tasks.count { !it.completed }
        val now = LocalTime.now().toSecondOfDay() / 60
        val minutesLeft = (state.settings.endMinutes - now).coerceAtLeast(0)
        _uiState.update {
            it.copy(
                progress = scored.toFloat() / denominator,
                remainingTasks = remaining,
                timeLeftLabel = "${minutesLeft / 60}h ${minutesLeft % 60}m",
                shieldShouldUnlock = avg >= state.settings.minPassScore && remaining == 0
            )
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = FulcrumDatabase.get(context)
                val ai = AiClient(
                    endpoint = "",
                    apiKey = null
                )
                return MainViewModel(context, FulcrumRepository(db.dao(), ai)) as T
            }
        }
    }
}

data class MainUiState(
    val settings: FocusSettings = FocusSettings(),
    val tasks: List<HomeworkTask> = emptyList(),
    val progress: Float = 0f,
    val remainingTasks: Int = 0,
    val timeLeftLabel: String = "--",
    val streakDays: Int = 0,
    val canStartShield: Boolean = false,
    val shieldShouldUnlock: Boolean = false,
    val notice: String = ""
)
