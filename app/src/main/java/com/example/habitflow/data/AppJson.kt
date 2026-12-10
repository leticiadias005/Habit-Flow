package com.example.habitflow.data

import kotlinx.serialization.json.Json

/** Configuração única do kotlinx.serialization usada em todo o app. */
val AppJson: Json = Json {
    ignoreUnknownKeys = true   // campos extras no JSON são ignorados
    coerceInputValues = true   // categoria desconhecida / null em campo com padrão -> usa o valor padrão
    encodeDefaults = true
}
