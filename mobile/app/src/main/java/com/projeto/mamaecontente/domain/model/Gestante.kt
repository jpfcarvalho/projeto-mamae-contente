package com.projeto.mamaecontente.domain.model

data class Gestante(
    val id: Long = 0,
    val nome: String = "",
    val endereco: String? = null,
    val contato: String? = null,
    val dataPrevistaParto: String = "",
    val dataCadastro: String? = null,
    val observacoes: String? = null
)
