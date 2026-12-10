package com.example.habitflow.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class HabitCategory(val label: String, val emoji: String) {
    @SerialName("health") HEALTH("Saúde", "💧"),
    @SerialName("learning") LEARNING("Estudo", "📚"),
    @SerialName("mind") MIND("Mente", "🧘"),
    @SerialName("fitness") FITNESS("Exercício", "🏃"),
    @SerialName("other") OTHER("Outros", "⭐"),
}
