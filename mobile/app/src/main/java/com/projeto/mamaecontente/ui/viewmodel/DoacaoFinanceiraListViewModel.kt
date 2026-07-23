package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DoacaoFinanceiraListUiState {
    object Idle : DoacaoFinanceiraListUiState()
    object Loading : DoacaoFinanceiraListUiState()
    data class Success(val doacoes: List<DoacaoFinanceira>) : DoacaoFinanceiraListUiState()
    data class Error(val message: String) : DoacaoFinanceiraListUiState()
}

@HiltViewModel
class DoacaoFinanceiraListViewModel @Inject constructor(
    private val repository: DoacaoFinanceiraRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DoacaoFinanceiraListUiState>(DoacaoFinanceiraListUiState.Idle)
    val uiState: StateFlow<DoacaoFinanceiraListUiState> = _uiState.asStateFlow()

    fun carregarDoacoes() {
        viewModelScope.launch {
            _uiState.value = DoacaoFinanceiraListUiState.Loading
            repository.listar()
                .onSuccess { _uiState.value = DoacaoFinanceiraListUiState.Success(it) }
                .onFailure { _uiState.value = DoacaoFinanceiraListUiState.Error(it.message ?: "Erro ao carregar doações") }
        }
    }

    fun deletarDoacao(id: Long) {
        viewModelScope.launch {
            repository.deletar(id)
                .onSuccess { carregarDoacoes() }
                .onFailure { _uiState.value = DoacaoFinanceiraListUiState.Error(it.message ?: "Erro ao deletar doação") }
        }
    }
}
