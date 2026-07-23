package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VendaListaUiState {
    object Idle : VendaListaUiState()
    object Loading : VendaListaUiState()
    data class Success(val vendas: List<Venda>) : VendaListaUiState()
    data class Error(val message: String) : VendaListaUiState()
}

@HiltViewModel
class VendaListaViewModel @Inject constructor(
    private val vendaApiService: VendaApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow<VendaListaUiState>(VendaListaUiState.Idle)
    val uiState: StateFlow<VendaListaUiState> = _uiState.asStateFlow()

    private val _vendaDetalhe = MutableStateFlow<Venda?>(null)
    val vendaDetalhe: StateFlow<Venda?> = _vendaDetalhe.asStateFlow()

    fun carregarVendas(tipo: String) {
        viewModelScope.launch {
            _uiState.value = VendaListaUiState.Loading
            val result = safeApiCall {
                if (tipo == "bazar") vendaApiService.listarVendasBazar()
                else vendaApiService.listarVendasAvulsas()
            }
            result.onSuccess { _uiState.value = VendaListaUiState.Success(it) }
                .onFailure { _uiState.value = VendaListaUiState.Error(it.message ?: "Erro ao carregar vendas") }
        }
    }

    fun deletarVenda(vendaId: Long) {
        viewModelScope.launch {
            safeApiCall { vendaApiService.deletarVenda(vendaId) }
                .onSuccess {
                    val current = _uiState.value
                    if (current is VendaListaUiState.Success) {
                        _uiState.value = VendaListaUiState.Success(
                            current.vendas.filter { it.id != vendaId }
                        )
                    }
                }
                .onFailure { _uiState.value = VendaListaUiState.Error(it.message ?: "Erro ao deletar venda") }
        }
    }

    fun carregarVendaDetalhe(vendaId: Long) {
        viewModelScope.launch {
            safeApiCall { vendaApiService.getVendaById(vendaId) }
                .onSuccess { _vendaDetalhe.value = it }
                .onFailure { _vendaDetalhe.value = null }
        }
    }

    fun limparVendaDetalhe() {
        _vendaDetalhe.value = null
    }
}
