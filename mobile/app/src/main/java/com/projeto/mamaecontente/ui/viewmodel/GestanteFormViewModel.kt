package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.GestanteRepository
import com.projeto.mamaecontente.domain.model.Gestante
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GestanteFormUiState {
    object Idle : GestanteFormUiState()
    object Loading : GestanteFormUiState()
    data class Loaded(val gestante: Gestante) : GestanteFormUiState()
    object Saving : GestanteFormUiState()
    data class Error(val message: String) : GestanteFormUiState()
}

@HiltViewModel
class GestanteFormViewModel @Inject constructor(
    private val repository: GestanteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GestanteFormUiState>(GestanteFormUiState.Idle)
    val uiState: StateFlow<GestanteFormUiState> = _uiState.asStateFlow()

    fun load(id: Long) {
        viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Loading
            repository.buscarPorId(id)
                .onSuccess { _uiState.value = GestanteFormUiState.Loaded(it) }
                .onFailure { _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao carregar") }
        }
    }

    fun save(id: Long?, nome: String, endereco: String, contato: String, dataParto: String, observacoes: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Saving
            val gestante = Gestante(nome = nome, endereco = endereco, contato = contato, dataPrevistaParto = dataParto, observacoes = observacoes)
            val result = if (id != null) repository.atualizar(id, gestante) else repository.salvar(gestante)
            result.onSuccess { onSuccess() }
                .onFailure { _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao salvar") }
        }
    }

    fun deletar(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Saving
            repository.deletar(id)
                .onSuccess { onSuccess() }
                .onFailure { _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao excluir") }
        }
    }
}
