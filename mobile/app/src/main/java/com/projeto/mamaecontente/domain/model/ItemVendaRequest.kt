package com.projeto.mamaecontente.domain.model

data class ItemVendaRequest(
    val artesanatoId: Long,
    val nomeArtesanato: String? = null,
    val quantidade: Int,
    val precoPraticado: Double
)
