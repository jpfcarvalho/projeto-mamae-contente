package com.projeto.mamaecontente.data.repository

import com.google.gson.Gson
import com.projeto.mamaecontente.data.local.ArtesanatoCacheDao
import com.projeto.mamaecontente.data.local.EventoBazarCacheDao
import com.projeto.mamaecontente.data.local.EventoBazarCacheEntity
import com.projeto.mamaecontente.data.local.LocalTransactionRunner
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.data.sync.SyncScheduler
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BazarRepositoryImpl @Inject constructor(
    private val apiService: EventoBazarApiService,
    private val pendingVendaDao: PendingVendaDao,
    private val artesanatoCacheDao: ArtesanatoCacheDao,
    private val eventoBazarCacheDao: EventoBazarCacheDao,
    private val transactionRunner: LocalTransactionRunner,
    private val syncScheduler: SyncScheduler,
    private val gson: Gson
) : BazarRepository {

    override suspend fun getEventos(): Result<List<EventoBazar>> {
        return try {
            val remote = fetchAllPages { page, size -> apiService.getEventos(page, size) }
            val entities = remote.mapNotNull { EventoBazarCacheEntity.fromDomain(it) }
            eventoBazarCacheDao.replaceAll(entities)
            Result.success(remote)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            val cached = eventoBazarCacheDao.getAll().map { it.toDomain() }
            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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
        return executarVendaComFallbackOffline(eventoId = eventoId, venda = venda)
    }

    override suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda> {
        return executarVendaComFallbackOffline(eventoId = null, venda = venda)
    }

    private suspend fun executarVendaComFallbackOffline(eventoId: Long?, venda: Venda): Result<Venda> {
        val requestId = venda.clientRequestId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val dataCliente = venda.dataVendaCliente?.takeIf { it.isNotBlank() }
            ?: LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

        val vendaComMetadados = venda.copy(
            eventoId = eventoId,
            clientRequestId = requestId,
            dataVendaCliente = dataCliente
        )

        return try {
            val remote = if (eventoId != null) {
                apiService.realizarVenda(eventoId, vendaComMetadados)
            } else {
                apiService.realizarVendaAvulsa(vendaComMetadados)
            }
            Result.success(remote)
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            val totalCalculado = vendaComMetadados.itens.sumOf { it.precoPraticado * it.quantidade }
            val entity = PendingVendaEntity(
                clientRequestId = requestId,
                eventoId = eventoId,
                payloadJson = gson.toJson(vendaComMetadados),
                valorTotal = totalCalculado,
                nomeCliente = vendaComMetadados.nomeCliente,
                formaPagamento = vendaComMetadados.formaPagamento.name,
                status = PendingVendaStatus.PENDENTE
            )
            transactionRunner.runInTransaction {
                pendingVendaDao.insert(entity)
                vendaComMetadados.itens.forEach { item ->
                    artesanatoCacheDao.decrementarEstoque(item.artesanatoId, item.quantidade)
                }
            }
            syncScheduler.scheduleSync(replaceExisting = false)
            Result.success(vendaComMetadados.copy(id = null, valorTotal = totalCalculado))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?): Result<Venda> {
        return safeApiCall { apiService.updateStatusPagamento(eventoId, vendaId, status, formaPagamento) }
    }
}
