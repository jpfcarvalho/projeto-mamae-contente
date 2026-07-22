package com.projeto.mamaecontente.domain.model

data class FiadoItem(
    val vendaId: Long,
    val nomeCliente: String?,
    val valorOriginal: Double,
    val data: String?,
    val eventoNome: String? = null
)
