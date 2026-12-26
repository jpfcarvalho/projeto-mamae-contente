package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.CartItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.ItemVendaRequest
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.projeto.mamaecontente.util.CurrencyUtils
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VendaUiState {
    object Idle : VendaUiState()
    object Loading : VendaUiState()
    object Success : VendaUiState()
    data class SuccessOffline(val message: String) : VendaUiState()
    data class SuccessList(val vendas: List<Venda>) : VendaUiState()
    data class Error(val message: String) : VendaUiState()
}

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
        val carrinhoAtual = _carrinho.value.toMutableList()
        val estoqueAtual = _estoque.value.toMutableList()
        val estoqueItem = estoqueAtual.find { it.id == artesanato.id } ?: return
        if (estoqueItem.quantidade <= 0) return

        val itemExistente = carrinhoAtual.find { it.artesanato.id == artesanato.id }
        if (itemExistente != null) {
            val idx = carrinhoAtual.indexOf(itemExistente)
            carrinhoAtual[idx] = itemExistente.copy(quantidade = itemExistente.quantidade + 1)
        } else {
            carrinhoAtual.add(CartItem(artesanato, 1, artesanato.preco))
        }
        val estIdx = estoqueAtual.indexOf(estoqueItem)
        estoqueAtual[estIdx] = estoqueItem.copy(quantidade = estoqueItem.quantidade - 1)

        _carrinho.value = carrinhoAtual
        _estoque.value = estoqueAtual
    }

    fun atualizarPrecoItem(artesanatoId: Long, novoPreco: Double) {
        val atual = _carrinho.value.map { 
            if (it.artesanato.id == artesanatoId) it.copy(precoPraticado = novoPreco) else it 
        }
        _carrinho.value = atual
    }

    fun incrementarQuantidade(artesanatoId: Long) {
        val carrinhoAtual = _carrinho.value.toMutableList()
        val estoqueAtual = _estoque.value.toMutableList()
        val item = carrinhoAtual.find { it.artesanato.id == artesanatoId } ?: return
        val estoqueItem = estoqueAtual.find { it.id == artesanatoId } ?: return
        if (estoqueItem.quantidade <= 0) return

        val idx = carrinhoAtual.indexOf(item)
        carrinhoAtual[idx] = item.copy(quantidade = item.quantidade + 1)
        val estIdx = estoqueAtual.indexOf(estoqueItem)
        estoqueAtual[estIdx] = estoqueItem.copy(quantidade = estoqueItem.quantidade - 1)

        _carrinho.value = carrinhoAtual
        _estoque.value = estoqueAtual
    }

    fun decrementarQuantidade(artesanatoId: Long) {
        val carrinhoAtual = _carrinho.value.toMutableList()
        val estoqueAtual = _estoque.value.toMutableList()
        val item = carrinhoAtual.find { it.artesanato.id == artesanatoId } ?: return
        if (item.quantidade <= 1) return

        val idx = carrinhoAtual.indexOf(item)
        carrinhoAtual[idx] = item.copy(quantidade = item.quantidade - 1)

        val estoqueItem = estoqueAtual.find { it.id == artesanatoId } ?: return
        val estIdx = estoqueAtual.indexOf(estoqueItem)
        estoqueAtual[estIdx] = estoqueItem.copy(quantidade = estoqueItem.quantidade + 1)

        _carrinho.value = carrinhoAtual
        _estoque.value = estoqueAtual
    }

    fun removerDoCarrinho(artesanatoId: Long) {
        val carrinhoAtual = _carrinho.value.toMutableList()
        val estoqueAtual = _estoque.value.toMutableList()
        val item = carrinhoAtual.find { it.artesanato.id == artesanatoId } ?: return
        val estoqueItem = estoqueAtual.find { it.id == artesanatoId } ?: return

        carrinhoAtual.removeAll { it.artesanato.id == artesanatoId }
        val estIdx = estoqueAtual.indexOf(estoqueItem)
        estoqueAtual[estIdx] = estoqueItem.copy(quantidade = estoqueItem.quantidade + item.quantidade)

        _carrinho.value = carrinhoAtual
        _estoque.value = estoqueAtual
    }

    fun finalizarVendaAvulsa(
        formaPagamento: FormaPagamento,
        nomeCliente: String?,
        statusPagamento: StatusPagamento
    ) {
        if (_carrinho.value.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = VendaUiState.Loading

            val itensVenda = _carrinho.value.map {
                ItemVendaRequest(it.artesanato.id ?: 0L, it.artesanato.nome, it.quantidade, it.precoPraticado)
            }

            val venda = Venda(
                formaPagamento = formaPagamento,
                nomeCliente = nomeCliente,
                statusPagamento = statusPagamento,
                itens = itensVenda
            )

            repository.realizarVendaAvulsa(venda)
                .onSuccess { salva ->
                    _carrinho.value = emptyList()
                    _uiState.value = if (salva.id == null) {
                        VendaUiState.SuccessOffline("Venda salva offline. Será sincronizada automaticamente.")
                    } else {
                        VendaUiState.Success
                    }
                }
                .onFailure { _uiState.value = VendaUiState.Error(it.message ?: "Erro ao realizar venda avulsa") }
        }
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
                ItemVendaRequest(it.artesanato.id ?: 0L, it.artesanato.nome, it.quantidade, it.precoPraticado)
            }
            
            val venda = Venda(
                formaPagamento = formaPagamento,
                nomeCliente = nomeCliente,
                statusPagamento = statusPagamento,
                itens = itensVenda
            )

            repository.realizarVenda(eventoId, venda)
                .onSuccess { salva ->
                    _carrinho.value = emptyList()
                    _uiState.value = if (salva.id == null) {
                        VendaUiState.SuccessOffline("Venda salva offline. Será sincronizada automaticamente.")
                    } else {
                        VendaUiState.Success
                    }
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
        return CurrencyUtils.calcularTotal(_carrinho.value)
    }
}
