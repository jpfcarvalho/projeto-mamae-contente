package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.KitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class KitCriarUiState {
    object Idle : KitCriarUiState()
    object Loading : KitCriarUiState()
    data class Success(val kitId: Long) : KitCriarUiState()
    data class Error(val message: String) : KitCriarUiState()
}

@HiltViewModel
class KitCriarViewModel @Inject constructor(
    private val repository: KitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<KitCriarUiState>(KitCriarUiState.Idle)
    val uiState: StateFlow<KitCriarUiState> = _uiState.asStateFlow()

    fun criar(gestanteId: Long) {
        viewModelScope.launch {
            _uiState.value = KitCriarUiState.Loading
            repository.criar(gestanteId)
                .onSuccess { _uiState.value = KitCriarUiState.Success(it.id) }
                .onFailure { _uiState.value = KitCriarUiState.Error(it.message ?: "Erro ao criar kit") }
        }
    }
}
