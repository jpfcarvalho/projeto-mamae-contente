package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.GestanteRepository
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Gestante
import com.projeto.mamaecontente.domain.model.Kit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GestanteListUiState {
    object Idle : GestanteListUiState()
    object Loading : GestanteListUiState()
    data class Success(val list: List<Gestante>) : GestanteListUiState()
    data class Error(val message: String) : GestanteListUiState()
}

@HiltViewModel
class GestanteListViewModel @Inject constructor(
    private val repository: GestanteRepository,
    private val kitRepository: KitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GestanteListUiState>(GestanteListUiState.Idle)
    val uiState: StateFlow<GestanteListUiState> = _uiState.asStateFlow()

    private val _kitsPorGestante = MutableStateFlow<Map<Long, List<Kit>>>(emptyMap())
    val kitsPorGestante: StateFlow<Map<Long, List<Kit>>> = _kitsPorGestante.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = GestanteListUiState.Loading
            launch {
                kitRepository.listarTodos()
                    .onSuccess { kits ->
                        _kitsPorGestante.value = kits.groupBy { it.gestanteId }
                    }
            }
            repository.listarTodas()
                .onSuccess { _uiState.value = GestanteListUiState.Success(it) }
                .onFailure { _uiState.value = GestanteListUiState.Error(it.message ?: "Erro ao carregar") }
        }
    }
}
