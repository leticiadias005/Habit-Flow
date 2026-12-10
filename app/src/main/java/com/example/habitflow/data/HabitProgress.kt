package com.example.habitflow.data

import kotlinx.serialization.Serializable

/** Progresso do dia, serializado em JSON e guardado em SharedPreferences. */
@Serializable
data class HabitProgress(
    val date: String,
    val completedIds: Set<Int> = emptySet(),
)
