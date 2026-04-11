package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VendaUiState {
    object Idle : VendaUiState()
    object Loading : VendaUiState()
    object Success : VendaUiState()
    data class SuccessList(val vendas: List<Venda>) : VendaUiState()
    data class Error(val message: String) : VendaUiState()
}

data class CartItem(
    val artesanato: ArtesanatoItem,
    var quantidade: Int,
    var precoPraticado: Double
)

@HiltViewModel
class VendaViewModel @Inject constructor(
    private val repository: BazarRepository,
    private val artesanatoRepository: ArtesanatoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<VendaUiState>(VendaUiState.Idle)
    val uiState: StateFlow<VendaUiState> = _uiState.asStateFlow()

    private val _carrinho = MutableStateFlow<List<CartItem>>(emptyList())
    val carrinho: StateFlow<List<CartItem>> = _carrinho.asStateFlow()

    private val _estoque = MutableStateFlow<List<ArtesanatoItem>>(emptyList())
    val estoque: StateFlow<List<ArtesanatoItem>> = _estoque.asStateFlow()

    fun resetState() {
        _uiState.value = VendaUiState.Idle
    }

    fun carregarEstoque() {
        viewModelScope.launch {
            artesanatoRepository.getArtesanatos().onSuccess {
                _estoque.value = it.filter { item -> item.quantidade > 0 }
            }
        }
    }

    fun getVendasEvento(eventoId: Long) {
        viewModelScope.launch {
            _uiState.value = VendaUiState.Loading
            repository.getVendasEvento(eventoId)
                .onSuccess { _uiState.value = VendaUiState.SuccessList(it) }
                .onFailure { _uiState.value = VendaUiState.Error(it.message ?: "Erro ao carregar vendas") }
        }
    }

    fun adicionarAoCarrinho(artesanato: ArtesanatoItem) {
        val atual = _carrinho.value.toMutableList()
        val itemExistente = atual.find { it.artesanato.id == artesanato.id }

        if (itemExistente != null) {
            if (itemExistente.quantidade < artesanato.quantidade) {
                itemExistente.quantidade++
            }
        } else {
            atual.add(CartItem(artesanato, 1, artesanato.preco))
        }
        _carrinho.value = atual
    }

    fun atualizarPrecoItem(artesanatoId: Int, novoPreco: Double) {
        val atual = _carrinho.value.map { 
            if (it.artesanato.id == artesanatoId) it.copy(precoPraticado = novoPreco) else it 
        }
        _carrinho.value = atual
    }

    fun removerDoCarrinho(artesanatoId: Int) {
        val atual = _carrinho.value.toMutableList()
        atual.removeAll { it.artesanato.id == artesanatoId }
        _carrinho.value = atual
    }

    fun finalizarVenda(
        eventoId: Long, 
        formaPagamento: FormaPagamento, 
        nomeCliente: String?, 
        statusPagamento: StatusPagamento
    ) {
        if (_carrinho.value.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = VendaUiState.Loading
            
            val itensVenda = _carrinho.value.map { 
                ItemVendaRequest(it.artesanato.id?.toLong() ?: 0L, it.quantidade, it.precoPraticado)
            }
            
            val venda = Venda(
                formaPagamento = formaPagamento,
                nomeCliente = nomeCliente,
                statusPagamento = statusPagamento,
                itens = itensVenda
            )

            repository.realizarVenda(eventoId, venda)
                .onSuccess { 
                    _carrinho.value = emptyList()
                    _uiState.value = VendaUiState.Success
                }
                .onFailure { _uiState.value = VendaUiState.Error(it.message ?: "Erro ao realizar venda") }
        }
    }

    fun quitarVenda(eventoId: Long, vendaId: Long, formaPagamento: FormaPagamento) {
        viewModelScope.launch {
            _uiState.value = VendaUiState.Loading
            repository.updateStatusPagamento(eventoId, vendaId, StatusPagamento.PAGO, formaPagamento)
                .onSuccess { getVendasEvento(eventoId) }
                .onFailure { _uiState.value = VendaUiState.Error(it.message ?: "Erro ao quitar venda") }
        }
    }
    
    fun calcularTotal(): Double {
        return _carrinho.value.sumOf { it.precoPraticado * it.quantidade }
    }
}
