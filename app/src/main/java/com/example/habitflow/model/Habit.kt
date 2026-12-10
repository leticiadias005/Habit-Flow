package com.example.habitflow.model

import kotlinx.serialization.Serializable

/**
 * Modelo imutável de um hábito. É desserializado do arquivo assets/habits.json.
 *
 * Valores opcionais: [description] e [reminderTime] são String?, [weeklyGoal] é Int?.
 */
@Serializable
data class Habit(
    val id: Int,
    val name: String,
    val category: HabitCategory = HabitCategory.OTHER,
    val description: String? = null,
    val weeklyGoal: Int? = null,
    val reminderTime: String? = null,
    val completedToday: Boolean = false,
)
