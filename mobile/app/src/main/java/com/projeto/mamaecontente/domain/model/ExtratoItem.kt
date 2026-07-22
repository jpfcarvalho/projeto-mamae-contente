package com.projeto.mamaecontente.domain.model

data class ExtratoItem(
    val data: String?,
    val tipo: String,
    val descricao: String,
    val valor: Double,
    val formaPagamento: String?,
    val statusPagamento: String?
)
