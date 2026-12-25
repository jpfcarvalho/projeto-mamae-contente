package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.data.repository.VendaRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CaixaUiState {
    object Idle : CaixaUiState()
    object Loading : CaixaUiState()
    data class Success(
        val consolidado: CaixaConsolidado,
        val fiados: List<FiadoItem>,
        val extrato: List<ExtratoItem>
    ) : CaixaUiState()
    data class Error(val message: String) : CaixaUiState()
}

@HiltViewModel
class CaixaViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val doacaoRepository: DoacaoFinanceiraRepository,
    private val vendaRepository: VendaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CaixaUiState>(CaixaUiState.Idle)
    val uiState: StateFlow<CaixaUiState> = _uiState.asStateFlow()

    private val _vendaDetalhe = MutableStateFlow<Venda?>(null)
    val vendaDetalhe: StateFlow<Venda?> = _vendaDetalhe.asStateFlow()

    init {
        carregarDados()
    }

    fun carregarDados() {
        viewModelScope.launch {
            _uiState.value = CaixaUiState.Loading

            val consolidadoResult = caixaRepository.getConsolidado()
            val fiadosResult = caixaRepository.getFiados()
            val extratoResult = caixaRepository.getExtrato()

            consolidadoResult.onSuccess { consolidado ->
                val fiados = fiadosResult.getOrDefault(emptyList())
                val extrato = extratoResult.getOrDefault(emptyList())
                _uiState.value = CaixaUiState.Success(consolidado, fiados, extrato)
            }.onFailure { error ->
                _uiState.value = CaixaUiState.Error(error.message ?: "Erro ao carregar dados do caixa")
            }
        }
    }

    fun carregarVenda(vendaId: Long) {
        viewModelScope.launch {
            vendaRepository.getVendaById(vendaId)
                .onSuccess { _vendaDetalhe.value = it }
                .onFailure { _vendaDetalhe.value = null }
        }
    }

    fun limparVendaDetalhe() {
        _vendaDetalhe.value = null
    }

    fun quitarFiado(vendaId: Long, formaPagamento: FormaPagamento, valorPago: Double?) {
        viewModelScope.launch {
            vendaRepository.quitarVenda(vendaId, StatusPagamento.PAGO, formaPagamento, valorPago)
                .onSuccess { carregarDados() }
                .onFailure { _uiState.value = CaixaUiState.Error(it.message ?: "Erro ao quitar fiado") }
        }
    }

    fun registrarDoacao(valor: Double, forma: FormaPagamento, nome: String?) {
        viewModelScope.launch {
            doacaoRepository.criar(DoacaoFinanceira(valor = valor, formaPagamento = forma, nomeDoador = nome))
                .onSuccess { carregarDados() }
                .onFailure { _uiState.value = CaixaUiState.Error(it.message ?: "Erro ao registrar doação") }
        }
    }

    fun deletarFiado(vendaId: Long) {
        viewModelScope.launch {
            vendaRepository.deletarVenda(vendaId)
                .onSuccess { carregarDados() }
                .onFailure { _uiState.value = CaixaUiState.Error(it.message ?: "Erro ao deletar fiado") }
        }
    }
}
