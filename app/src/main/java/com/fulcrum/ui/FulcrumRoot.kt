package com.fulcrum.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fulcrum.ui.screens.DashboardScreen
import com.fulcrum.ui.theme.FulcrumTheme
import com.fulcrum.ui.viewmodel.MainViewModel

@Composable
fun FulcrumRoot(
    viewModel: MainViewModel,
    onGrantOverlay: () -> Unit,
    onStartShield: () -> Unit,
    onStopShield: () -> Unit
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    FulcrumTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            DashboardScreen(
                state = state,
                onGrantOverlay = onGrantOverlay,
                onStartShield = onStartShield,
                onStopShield = onStopShield,
                onGenerateTasks = viewModel::generateDailyTasks,
                onSubmitTask = viewModel::submitTask,
                onSaveSettings = viewModel::saveSettings
            )
        }
    }
}
