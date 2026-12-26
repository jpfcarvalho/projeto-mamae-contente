package com.projeto.mamaecontente.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object PendingVendaStatus {
    const val PENDENTE = "PENDENTE"
    const val SINCRONIZANDO = "SINCRONIZANDO"
    const val CONFLITO = "CONFLITO"
}

@Entity(tableName = "pending_vendas")
data class PendingVendaEntity(
    @PrimaryKey val clientRequestId: String,
    val eventoId: Long?,
    val payloadJson: String,
    val valorTotal: Double,
    val nomeCliente: String?,
    val formaPagamento: String,
    val status: String = PendingVendaStatus.PENDENTE,
    val tentativas: Int = 0,
    val ultimoErro: String? = null,
    val criadaEm: Long = System.currentTimeMillis()
)
