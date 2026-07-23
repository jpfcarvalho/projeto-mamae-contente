package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda

interface BazarRepository {
    suspend fun getEventos(): Result<List<EventoBazar>>
    suspend fun getEventoById(id: Long): Result<EventoBazar>
    suspend fun createEvento(evento: EventoBazar): Result<EventoBazar>
    suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar>
    suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar>
    suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>>
    suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda>
    suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda>
    suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento? = null): Result<Venda>
}
