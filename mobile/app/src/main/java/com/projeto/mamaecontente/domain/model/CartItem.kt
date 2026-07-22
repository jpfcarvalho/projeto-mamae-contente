package com.projeto.mamaecontente.domain.model

data class CartItem(
    val artesanato: ArtesanatoItem,
    val quantidade: Int,
    val precoPraticado: Double
)
