package com.projeto.mamaecontente.domain.model

data class DoacaoFinanceira(
    val id: Long? = null,
    val valor: Double,
    val formaPagamento: FormaPagamento,
    val dataHora: String? = null,
    val nomeDoador: String? = null,
    val eventoId: Long? = null
)
