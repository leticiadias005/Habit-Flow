package com.example.habitflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.Habit
import com.example.habitflow.ui.HabitFilter
import com.example.habitflow.ui.HabitsUiState
import com.example.habitflow.ui.components.EmptyView
import com.example.habitflow.ui.components.ErrorView
import com.example.habitflow.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitListScreen(
    uiState: HabitsUiState,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onFilterSelected: (HabitFilter) -> Unit,
    onToggle: (habitId: Int, completed: Boolean) -> Unit,
    onHabitClick: (habitId: Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus hábitos") },
                actions = {
                    IconButton(
                        onClick = onRetry,
                        enabled = uiState !is HabitsUiState.Loading,
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Recarregar hábitos")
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
                is HabitsUiState.Success -> HabitListContent(
                    state = uiState,
                    onFilterSelected = onFilterSelected,
                    onToggle = onToggle,
                    onHabitClick = onHabitClick,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitListContent(
    state: HabitsUiState.Success,
    onFilterSelected: (HabitFilter) -> Unit,
    onToggle: (Int, Boolean) -> Unit,
    onHabitClick: (Int) -> Unit,
) {
    if (state.habits.isEmpty()) {
        EmptyView(
            title = "Nenhum hábito cadastrado",
            message = "Quando houver hábitos, eles aparecerão aqui.",
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = "${state.completedCount} de ${state.habits.size} concluídos hoje",
                style = MaterialTheme.typography.titleSmall,
            )
            LinearProgressIndicator(
                progress = { state.completedCount.toFloat() / state.habits.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(HabitFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(filter.label) },
                )
            }
        }

        val visible = state.visibleHabits
        if (visible.isEmpty()) {
            when (state.filter) {
                HabitFilter.PENDING -> EmptyView(
                    title = "Tudo concluído! 🎉",
                    message = "Você não tem hábitos pendentes hoje.",
                )
                else -> EmptyView(
                    title = "Nenhum hábito concluído",
                    message = "Marque um hábito como feito para vê-lo aqui.",
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visible, key = { it.id }) { habit ->
                    HabitItem(
                        habit = habit,
                        onToggle = { onToggle(habit.id, it) },
                        onClick = { onHabitClick(habit.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitItem(
    habit: Habit,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val container = if (habit.completedToday) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(habit.category.emoji, fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (habit.completedToday) TextDecoration.LineThrough else null,
                )
                // Opcional: só mostra o lembrete se existir.
                val subtitle = habit.reminderTime
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "${habit.category.label} • lembrete às $it" }
                    ?: habit.category.label
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Checkbox(checked = habit.completedToday, onCheckedChange = onToggle)
        }
    }
}
