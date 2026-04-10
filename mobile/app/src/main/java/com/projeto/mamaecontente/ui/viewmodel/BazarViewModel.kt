package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BazarUiState {
    object Idle : BazarUiState()
    object Loading : BazarUiState()
    data class SuccessList(val eventos: List<EventoBazar>) : BazarUiState()
    data class SuccessItem(val evento: EventoBazar) : BazarUiState()
    object SuccessSave : BazarUiState()
    data class Error(val message: String) : BazarUiState()
}

@HiltViewModel
class BazarViewModel @Inject constructor(
    private val repository: BazarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BazarUiState>(BazarUiState.Idle)
    val uiState: StateFlow<BazarUiState> = _uiState.asStateFlow()

    fun resetState() {
        _uiState.value = BazarUiState.Idle
    }

    fun getEventos() {
        viewModelScope.launch {
            _uiState.value = BazarUiState.Loading
            repository.getEventos()
                .onSuccess { _uiState.value = BazarUiState.SuccessList(it) }
                .onFailure { _uiState.value = BazarUiState.Error(it.message ?: "Erro ao carregar eventos") }
        }
    }

    fun getEventoById(id: Long) {
        viewModelScope.launch {
            _uiState.value = BazarUiState.Loading
            repository.getEventoById(id)
                .onSuccess { _uiState.value = BazarUiState.SuccessItem(it) }
                .onFailure { _uiState.value = BazarUiState.Error(it.message ?: "Erro ao carregar evento") }
        }
    }

    fun createEvento(evento: EventoBazar) {
        viewModelScope.launch {
            _uiState.value = BazarUiState.Loading
            repository.createEvento(evento)
                .onSuccess { 
                    _uiState.value = BazarUiState.SuccessSave
                    getEventos()
                }
                .onFailure { _uiState.value = BazarUiState.Error(it.message ?: "Erro ao criar evento") }
        }
    }

    fun updateEvento(id: Long, evento: EventoBazar) {
        viewModelScope.launch {
            _uiState.value = BazarUiState.Loading
            repository.updateEvento(id, evento)
                .onSuccess { 
                    _uiState.value = BazarUiState.SuccessSave
                    getEventos()
                }
                .onFailure { _uiState.value = BazarUiState.Error(it.message ?: "Erro ao atualizar evento") }
        }
    }

    fun updateStatus(id: Long, status: StatusEventoBazar) {
        viewModelScope.launch {
            _uiState.value = BazarUiState.Loading
            repository.updateStatusEvento(id, status)
                .onSuccess { 
                    getEventos()
                }
                .onFailure { _uiState.value = BazarUiState.Error(it.message ?: "Erro ao atualizar status") }
        }
    }
}
