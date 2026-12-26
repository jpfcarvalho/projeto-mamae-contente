package com.projeto.mamaecontente.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.StatusEventoBazar

@Entity(tableName = "evento_bazar_cache")
data class EventoBazarCacheEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val dataInicio: String,
    val dataFim: String?,
    val local: String?,
    val status: String,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): EventoBazar {
        val parsedStatus = try {
            StatusEventoBazar.valueOf(status)
        } catch (_: Exception) {
            StatusEventoBazar.AGENDADO
        }
        return EventoBazar(
            id = id,
            nome = nome,
            dataInicio = dataInicio,
            dataFim = dataFim,
            local = local,
            status = parsedStatus
        )
    }

    companion object {
        fun fromDomain(evento: EventoBazar, now: Long = System.currentTimeMillis()): EventoBazarCacheEntity? {
            val eventoId = evento.id ?: return null
            return EventoBazarCacheEntity(
                id = eventoId,
                nome = evento.nome,
                dataInicio = evento.dataInicio,
                dataFim = evento.dataFim,
                local = evento.local,
                status = evento.status.name,
                updatedAt = now
            )
        }
    }
}
