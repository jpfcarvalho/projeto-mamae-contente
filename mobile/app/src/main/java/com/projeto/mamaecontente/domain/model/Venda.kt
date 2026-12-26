package com.projeto.mamaecontente.domain.model

data class Venda(
    val id: Long? = null,
    val dataHora: String? = null,
    val valorTotal: Double? = null,
    val valorPago: Double? = null,
    val formaPagamento: FormaPagamento,
    val nomeCliente: String? = null,
    val statusPagamento: StatusPagamento = StatusPagamento.PAGO,
    val itens: List<ItemVendaRequest>,
    val eventoId: Long? = null,
    val eventoNome: String? = null,
    val clientRequestId: String? = null,
    val dataVendaCliente: String? = null
)
