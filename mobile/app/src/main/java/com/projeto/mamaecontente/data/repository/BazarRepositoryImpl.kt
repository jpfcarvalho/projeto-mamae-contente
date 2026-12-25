package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BazarRepositoryImpl @Inject constructor(
    private val apiService: EventoBazarApiService
) : BazarRepository {

    override suspend fun getEventos(): Result<List<EventoBazar>> {
        return safeApiCall { fetchAllPages { page, size -> apiService.getEventos(page, size) } }
    }

    override suspend fun getEventoById(id: Long): Result<EventoBazar> {
        return safeApiCall { apiService.getEventoById(id) }
    }

    override suspend fun createEvento(evento: EventoBazar): Result<EventoBazar> {
        return safeApiCall { apiService.createEvento(evento) }
    }

    override suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar> {
        return safeApiCall { apiService.updateEvento(id, evento) }
    }

    override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar> {
        return safeApiCall { apiService.updateStatusEvento(id, status) }
    }

    override suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>> {
        return safeApiCall { apiService.getVendasEvento(eventoId) }
    }

    override suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda> {
        return safeApiCall { apiService.realizarVenda(eventoId, venda) }
    }

    override suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda> {
        return safeApiCall { apiService.realizarVendaAvulsa(venda) }
    }

    override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?): Result<Venda> {
        return safeApiCall { apiService.updateStatusPagamento(eventoId, vendaId, status, formaPagamento) }
    }
}
