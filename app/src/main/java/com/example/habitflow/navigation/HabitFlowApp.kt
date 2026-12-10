package com.example.habitflow.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.habitflow.ui.HabitViewModel
import com.example.habitflow.ui.components.CollectMessages
import com.example.habitflow.ui.screens.HabitDetailScreen
import com.example.habitflow.ui.screens.HabitListScreen
import com.example.habitflow.ui.screens.WelcomeScreen

@Composable
fun HabitFlowApp() {
    // ViewModel escopado à Activity (única): compartilhado entre as três telas.
    val viewModel: HabitViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(Welcome)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {
            entry<Welcome> {
                WelcomeScreen(
                    onStart = {
                        // Troca a tela inicial pela lista: evita voltar para a tela de boas-vindas.
                        backStack.clear()
                        backStack.add(HabitList)
                    },
                )
            }
            entry<HabitList> {
                val snackbarHostState = remember { SnackbarHostState() }
                CollectMessages(viewModel.messages, snackbarHostState)
                HabitListScreen(
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    onRetry = viewModel::loadHabits,
                    onFilterSelected = viewModel::onFilterSelected,
                    onToggle = viewModel::onHabitCheckedChange,
                    onHabitClick = { id -> backStack.add(HabitDetail(id)) },
                )
            }
            entry<HabitDetail> { key ->
                val snackbarHostState = remember { SnackbarHostState() }
                CollectMessages(viewModel.messages, snackbarHostState)
                HabitDetailScreen(
                    habitId = key.habitId,
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                    onRetry = viewModel::loadHabits,
                    onToggle = viewModel::onHabitCheckedChange,
                )
            }
        },
    )
}
