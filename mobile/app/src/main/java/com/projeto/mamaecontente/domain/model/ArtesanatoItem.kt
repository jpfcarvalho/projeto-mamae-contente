package com.projeto.mamaecontente.domain.model

data class ArtesanatoItem(
    val id: Long?,
    val nome: String,
    val descricao: String,
    val preco: Double,
    val quantidade: Int,
    val urlImagem: String? = null
) {
    constructor(nome: String, descricao: String, preco: Double, quantidade: Int, urlImagem: String?) :
            this(null, nome, descricao, preco, quantidade, urlImagem)
}
