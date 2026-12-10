package com.example.habitflow.ui

import com.example.habitflow.model.Habit

enum class HabitFilter(val label: String) {
    ALL("Todos"),
    PENDING("Pendentes"),
    DONE("Concluídos"),
}

/** Estados possíveis da operação assíncrona de carregar os hábitos. */
sealed interface HabitsUiState {
    data object Loading : HabitsUiState

    data class Error(val message: String) : HabitsUiState

    data class Success(
        val habits: List<Habit>,
        val filter: HabitFilter = HabitFilter.ALL,
    ) : HabitsUiState {
        val visibleHabits: List<Habit>
            get() = when (filter) {
                HabitFilter.ALL -> habits
                HabitFilter.PENDING -> habits.filter { !it.completedToday }
                HabitFilter.DONE -> habits.filter { it.completedToday }
            }

        val completedCount: Int get() = habits.count { it.completedToday }
    }
}
