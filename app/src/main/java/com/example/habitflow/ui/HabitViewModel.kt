package com.example.habitflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.HabitRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRepository(application)

    private val _uiState = MutableStateFlow<HabitsUiState>(HabitsUiState.Loading)
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    // Mensagens de uso único (ex.: falha ao salvar) exibidas em Snackbar.
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        loadHabits()
    }

    fun loadHabits() {
        loadJob?.cancel()
        val previousFilter = (_uiState.value as? HabitsUiState.Success)?.filter ?: HabitFilter.ALL
        loadJob = viewModelScope.launch {
            _uiState.value = HabitsUiState.Loading
            _uiState.value = try {
                HabitsUiState.Success(repository.loadHabits(), previousFilter)
            } catch (e: CancellationException) {
                throw e
            } catch (e: SerializationException) {
                HabitsUiState.Error("Os dados dos hábitos estão em um formato inválido.")
            } catch (e: IOException) {
                HabitsUiState.Error("Não foi possível ler os hábitos. Tente novamente.")
            } catch (e: Exception) {
                HabitsUiState.Error("Ocorreu um erro inesperado ao carregar os hábitos.")
            }
        }
    }

    fun onFilterSelected(filter: HabitFilter) {
        _uiState.update { state ->
            if (state is HabitsUiState.Success) state.copy(filter = filter) else state
        }
    }

    /** Atualiza a tela na hora (otimista) e salva em segundo plano; reverte se falhar. */
    fun onHabitCheckedChange(habitId: Int, completed: Boolean) {
        updateCompleted(habitId, completed)
        viewModelScope.launch {
            try {
                repository.setCompleted(habitId, completed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateCompleted(habitId, !completed)
                _messages.send("Não foi possível salvar a alteração. Tente novamente.")
            }
        }
    }

    private fun updateCompleted(habitId: Int, completed: Boolean) {
        _uiState.update { state ->
            if (state is HabitsUiState.Success) {
                state.copy(
                    habits = state.habits.map {
                        if (it.id == habitId) it.copy(completedToday = completed) else it
                    },
                )
            } else {
                state
            }
        }
    }
}
