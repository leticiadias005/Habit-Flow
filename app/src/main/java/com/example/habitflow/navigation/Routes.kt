package com.example.habitflow.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Destinos do Navigation 3. Cada chave é serializável para sobreviver à recriação do processo. */
@Serializable
data object Welcome : NavKey

@Serializable
data object HabitList : NavKey

@Serializable
data class HabitDetail(val habitId: Int) : NavKey
