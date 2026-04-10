package com.projeto.mamaecontente.domain.model

data class ItemDoacao(
    val id: Long? = null,
    val nome: String,
    val categoria: String,
    val tamanho: Tamanho? = null,
    val genero: Genero,
    val quantidadeEstoque: Int,
    val urlImagem: String? = null
)
