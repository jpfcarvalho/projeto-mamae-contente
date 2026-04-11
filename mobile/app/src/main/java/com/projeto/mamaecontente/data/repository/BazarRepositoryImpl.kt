package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.MamaeContenteApiService
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BazarRepositoryImpl @Inject constructor(
    private val apiService: MamaeContenteApiService
) : BazarRepository {

    override suspend fun getEventos(): Result<List<EventoBazar>> {
        return try {
            val response = apiService.getEventos()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getEventoById(id: Long): Result<EventoBazar> {
        return try {
            val response = apiService.getEventoById(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createEvento(evento: EventoBazar): Result<EventoBazar> {
        return try {
            val response = apiService.createEvento(evento)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar> {
        return try {
            val response = apiService.updateEvento(id, evento)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar> {
        return try {
            val response = apiService.updateStatusEvento(id, status)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>> {
        return try {
            val response = apiService.getVendasEvento(eventoId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda> {
        return try {
            val response = apiService.realizarVenda(eventoId, venda)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?): Result<Venda> {
        return try {
            val response = apiService.updateStatusPagamento(eventoId, vendaId, status, formaPagamento)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
