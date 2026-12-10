package com.example.habitflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.habitflow.model.Habit
import com.example.habitflow.ui.HabitsUiState
import com.example.habitflow.ui.components.EmptyView
import com.example.habitflow.ui.components.ErrorView
import com.example.habitflow.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habitId: Int,
    uiState: HabitsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggle: (habitId: Int, completed: Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do hábito") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when (uiState) {
                HabitsUiState.Loading -> LoadingView()
                is HabitsUiState.Error -> ErrorView(message = uiState.message, onRetry = onRetry)
                is HabitsUiState.Success -> {
                    val habit = uiState.habits.firstOrNull { it.id == habitId }
                    if (habit == null) {
                        EmptyView(
                            title = "Hábito não encontrado",
                            message = "Volte para a lista e escolha outro hábito.",
                        )
                    } else {
                        HabitDetailContent(habit = habit, onToggle = onToggle)
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitDetailContent(habit: Habit, onToggle: (Int, Boolean) -> Unit) {
    // Tratamento dos valores opcionais (String? e Int?).
    val description = habit.description?.takeIf { it.isNotBlank() } ?: "Sem descrição."
    val weeklyGoal = habit.weeklyGoal
        ?.let { "$it ${if (it == 1) "dia" else "dias"} por semana" }
        ?: "Sem meta definida"
    val reminder = habit.reminderTime
        ?.takeIf { it.isNotBlank() }
        ?.let { "Todos os dias às $it" }
        ?: "Sem lembrete"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(habit.category.emoji, style = MaterialTheme.typography.displayLarge)
            Text(
                text = habit.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(habit.category.label, style = MaterialTheme.typography.labelLarge)
        }

        HorizontalDivider()
        InfoRow("Descrição", description)
        InfoRow("Meta semanal", weeklyGoal)
        InfoRow("Lembrete", reminder)
        InfoRow("Hoje", if (habit.completedToday) "Concluído ✅" else "Pendente")
        HorizontalDivider()

        if (habit.completedToday) {
            OutlinedButton(
                onClick = { onToggle(habit.id, false) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Desmarcar") }
        } else {
            Button(
                onClick = { onToggle(habit.id, true) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Marcar como concluído") }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
