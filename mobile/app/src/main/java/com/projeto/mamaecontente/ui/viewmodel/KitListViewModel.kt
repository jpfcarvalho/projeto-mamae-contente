package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Kit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class KitListUiState {
    object Idle : KitListUiState()
    object Loading : KitListUiState()
    data class Success(val list: List<Kit>) : KitListUiState()
    data class Error(val message: String) : KitListUiState()
}

@HiltViewModel
class KitListViewModel @Inject constructor(
    private val repository: KitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<KitListUiState>(KitListUiState.Idle)
    val uiState: StateFlow<KitListUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = KitListUiState.Loading
            repository.listarTodos()
                .onSuccess { _uiState.value = KitListUiState.Success(it) }
                .onFailure { _uiState.value = KitListUiState.Error(it.message ?: "Erro ao carregar") }
        }
    }
}
