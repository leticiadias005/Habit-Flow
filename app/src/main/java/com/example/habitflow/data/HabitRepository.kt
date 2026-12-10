package com.example.habitflow.data

import android.content.Context
import com.example.habitflow.model.Habit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.IOException
import java.time.LocalDate

/**
 * Fonte de dados do app. Todas as operações são `suspend` e rodam em Dispatchers.IO.
 *
 * - [loadHabits]: lê e desserializa assets/habits.json (com uma latência simulada) e
 *   aplica o progresso salvo de hoje.
 * - [setCompleted]: serializa e salva o progresso do dia.
 */
class HabitRepository(
    context: Context,
    private val json: kotlinx.serialization.json.Json = AppJson,
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutex = Mutex()

    suspend fun loadHabits(): List<Habit> = withContext(Dispatchers.IO) {
        delay(SIMULATED_LATENCY_MS)
        val raw = appContext.assets.open(HABITS_ASSET).bufferedReader().use { it.readText() }
        val habits = json.decodeFromString<List<Habit>>(raw)
        val done = readProgress().completedIds
        habits.map { it.copy(completedToday = it.id in done) }
    }

    suspend fun setCompleted(habitId: Int, completed: Boolean) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = readProgress()
                val ids = if (completed) current.completedIds + habitId else current.completedIds - habitId
                val encoded = json.encodeToString(HabitProgress(today(), ids))
                val saved = prefs.edit().putString(KEY_PROGRESS, encoded).commit()
                if (!saved) throw IOException("Falha ao gravar o progresso")
            }
        }
    }

    /** Se não houver progresso salvo, ou ele for de outro dia, começa vazio. */
    private fun readProgress(): HabitProgress {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return HabitProgress(today())
        return try {
            json.decodeFromString<HabitProgress>(raw).takeIf { it.date == today() }
                ?: HabitProgress(today())
        } catch (_: SerializationException) {
            HabitProgress(today())
        }
    }

    private fun today(): String = LocalDate.now().toString()

    private companion object {
        const val HABITS_ASSET = "habits.json"
        const val PREFS_NAME = "habitflow_prefs"
        const val KEY_PROGRESS = "progress"
        const val SIMULATED_LATENCY_MS = 1200L
    }
}
