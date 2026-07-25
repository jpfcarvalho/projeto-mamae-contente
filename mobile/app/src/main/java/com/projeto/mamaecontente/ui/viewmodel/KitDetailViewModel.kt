package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class KitDetailUiState {
    object Idle : KitDetailUiState()
    object Loading : KitDetailUiState()
    data class Loaded(val kit: Kit, val error: String? = null, val saving: Boolean = false) : KitDetailUiState()
    data class Error(val message: String) : KitDetailUiState()
}

@HiltViewModel
class KitDetailViewModel @Inject constructor(
    private val repository: KitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<KitDetailUiState>(KitDetailUiState.Idle)
    val uiState: StateFlow<KitDetailUiState> = _uiState.asStateFlow()

    fun load(kitId: Long) {
        viewModelScope.launch {
            _uiState.value = KitDetailUiState.Loading
            repository.buscarPorId(kitId)
                .onSuccess { _uiState.value = KitDetailUiState.Loaded(it) }
                .onFailure { _uiState.value = KitDetailUiState.Error(it.message ?: "Erro ao carregar") }
        }
    }

    private fun onOperationError(message: String) {
        val current = _uiState.value
        if (current is KitDetailUiState.Loaded) {
            _uiState.value = current.copy(error = message, saving = false)
        }
    }

    fun clearError() {
        val current = _uiState.value
        if (current is KitDetailUiState.Loaded) {
            _uiState.value = current.copy(error = null)
        }
    }

    fun adicionarItem(kitId: Long, itemDoacaoId: Long, quantidade: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is KitDetailUiState.Loaded) {
                _uiState.value = current.copy(saving = true, error = null)
            }
            repository.adicionarItem(kitId, KitItemRequest(itemDoacaoId, quantidade))
                .onSuccess { _uiState.value = KitDetailUiState.Loaded(it); onSuccess() }
                .onFailure { onOperationError(it.message ?: "Erro ao adicionar item") }
        }
    }

    fun removerItem(kitId: Long, kitItemId: Long) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is KitDetailUiState.Loaded) {
                _uiState.value = current.copy(saving = true, error = null)
            }
            repository.removerItem(kitId, kitItemId)
                .onSuccess { _uiState.value = KitDetailUiState.Loaded(it) }
                .onFailure { onOperationError(it.message ?: "Erro ao remover item") }
        }
    }

    fun entregar(kitId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is KitDetailUiState.Loaded) {
                _uiState.value = current.copy(saving = true, error = null)
            }
            repository.entregar(kitId)
                .onSuccess { _uiState.value = KitDetailUiState.Loaded(it); onSuccess() }
                .onFailure { onOperationError(it.message ?: "Erro ao entregar kit") }
        }
    }

    fun deletarKit(kitId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is KitDetailUiState.Loaded) {
                _uiState.value = current.copy(saving = true, error = null)
            }
            repository.deletar(kitId)
                .onSuccess { onSuccess() }
                .onFailure { onOperationError(it.message ?: "Erro ao excluir kit") }
        }
    }
}
