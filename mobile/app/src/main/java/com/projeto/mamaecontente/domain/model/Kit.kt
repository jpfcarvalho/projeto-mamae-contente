package com.projeto.mamaecontente.domain.model

data class Kit(
    val id: Long = 0,
    val gestanteId: Long = 0,
    val gestanteNome: String = "",
    val nomeBebe: String? = null,
    val dataNascimento: String? = null,
    val status: String = "MONTAGEM",
    val dataCriacao: String? = null,
    val dataEntrega: String? = null,
    val itens: List<KitItem> = emptyList()
)

data class KitItem(
    val id: Long = 0,
    val kitId: Long = 0,
    val itemDoacaoId: Long = 0,
    val itemDoacaoNome: String = "",
    val quantidade: Int = 0
)

data class KitItemRequest(
    val itemDoacaoId: Long,
    val quantidade: Int
)
