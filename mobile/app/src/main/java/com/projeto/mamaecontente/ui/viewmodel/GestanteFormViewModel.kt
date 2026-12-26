package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.GestanteRepository
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Gestante
import com.projeto.mamaecontente.domain.model.Kit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
    private val repository: GestanteRepository,
    private val kitRepository: KitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GestanteFormUiState>(GestanteFormUiState.Idle)
    val uiState: StateFlow<GestanteFormUiState> = _uiState.asStateFlow()

    private val _kitsDaGestante = MutableStateFlow<List<Kit>>(emptyList())
    val kitsDaGestante: StateFlow<List<Kit>> = _kitsDaGestante.asStateFlow()

    private var loadJob: Job? = null

    fun load(id: Long) {
        if (_uiState.value is GestanteFormUiState.Saving) return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Loading
            launch {
                kitRepository.listarTodos()
                    .onSuccess { kits ->
                        _kitsDaGestante.value = kits.filter { it.gestanteId == id }
                    }
            }
            repository.buscarPorId(id)
                .onSuccess { _uiState.value = GestanteFormUiState.Loaded(it) }
                .onFailure { _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao carregar") }
        }
    }

    fun save(
        id: Long?,
        nome: String,
        endereco: String,
        contato: String,
        dataParto: String,
        observacoes: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value is GestanteFormUiState.Saving) return
        loadJob?.cancel()
        viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Saving
            val gestante = Gestante(
                nome = nome.trim(),
                endereco = endereco.trim().ifBlank { null },
                contato = contato.trim().ifBlank { null },
                dataPrevistaParto = dataParto.trim(),
                observacoes = observacoes.trim().ifBlank { null }
            )
            val result = if (id != null) repository.atualizar(id, gestante) else repository.salvar(gestante)
            result.onSuccess {
                _uiState.value = GestanteFormUiState.Idle
                onSuccess()
            }.onFailure {
                _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao salvar")
            }
        }
    }

    fun deletar(id: Long, onSuccess: () -> Unit) {
        if (_uiState.value is GestanteFormUiState.Saving) return
        loadJob?.cancel()
        viewModelScope.launch {
            _uiState.value = GestanteFormUiState.Saving
            repository.deletar(id)
                .onSuccess {
                    _uiState.value = GestanteFormUiState.Idle
                    onSuccess()
                }
                .onFailure {
                    _uiState.value = GestanteFormUiState.Error(it.message ?: "Erro ao excluir")
                }
        }
    }
}
