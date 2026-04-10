package com.projeto.mamaecontente.domain.model

data class Venda(
    val id: Long? = null,
    val dataHora: String? = null,
    val valorTotal: Double? = null,
    val formaPagamento: FormaPagamento,
    val nomeCliente: String? = null,
    val statusPagamento: StatusPagamento = StatusPagamento.PAGO,
    val itens: List<ItemVendaRequest>
)
