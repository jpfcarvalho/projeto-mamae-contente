package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CaixaViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val doacaoRepository: DoacaoFinanceiraRepository
) : ViewModel() {

    private val _consolidado = MutableStateFlow(CaixaConsolidado())
    val consolidado: StateFlow<CaixaConsolidado> = _consolidado.asStateFlow()

    private val _fiados = MutableStateFlow<List<FiadoItem>>(emptyList())
    val fiados: StateFlow<List<FiadoItem>> = _fiados.asStateFlow()

    private val _extrato = MutableStateFlow<List<ExtratoItem>>(emptyList())
    val extrato: StateFlow<List<ExtratoItem>> = _extrato.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        carregarDados()
    }

    fun carregarDados() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            caixaRepository.getConsolidado()
                .onSuccess { _consolidado.value = it }
                .onFailure { _error.value = it.message }
            caixaRepository.getFiados()
                .onSuccess { _fiados.value = it }
            caixaRepository.getExtrato()
                .onSuccess { _extrato.value = it }
            _isLoading.value = false
        }
    }

    fun registrarDoacao(valor: Double, forma: FormaPagamento, nome: String?) {
        viewModelScope.launch {
            doacaoRepository.criar(DoacaoFinanceira(valor = valor, formaPagamento = forma, nomeDoador = nome))
            carregarDados()
        }
    }
}
