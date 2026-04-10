package com.projeto.mamaecontente.domain.model

data class EventoBazar(
    val id: Long? = null,
    val nome: String,
    val dataInicio: String, // ISO Date String
    val dataFim: String? = null,
    val local: String? = null,
    val status: StatusEventoBazar = StatusEventoBazar.AGENDADO
)
