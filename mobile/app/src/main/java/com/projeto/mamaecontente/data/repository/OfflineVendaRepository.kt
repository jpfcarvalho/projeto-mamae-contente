package com.projeto.mamaecontente.data.repository

import com.google.gson.Gson
import com.projeto.mamaecontente.data.local.ArtesanatoCacheDao
import com.projeto.mamaecontente.data.local.LocalTransactionRunner
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.sync.OfflineVendaSyncProcessor
import com.projeto.mamaecontente.data.sync.SyncBatchResult
import com.projeto.mamaecontente.data.sync.SyncScheduler
import com.projeto.mamaecontente.domain.model.Venda
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface OfflineVendaRepository {
    fun observePendingVendas(): Flow<List<PendingVendaEntity>>
    fun observePendingCount(): Flow<Int>
    fun triggerManualSync()
    suspend fun syncNow(): SyncBatchResult
    suspend fun retryConflict(clientRequestId: String)
    suspend fun discardPending(clientRequestId: String)
}

@Singleton
class OfflineVendaRepositoryImpl @Inject constructor(
    private val pendingVendaDao: PendingVendaDao,
    private val artesanatoCacheDao: ArtesanatoCacheDao,
    private val transactionRunner: LocalTransactionRunner,
    private val syncScheduler: SyncScheduler,
    private val syncProcessor: OfflineVendaSyncProcessor,
    private val gson: Gson
) : OfflineVendaRepository {

    override fun observePendingVendas(): Flow<List<PendingVendaEntity>> = pendingVendaDao.observeAll()

    override fun observePendingCount(): Flow<Int> = pendingVendaDao.observePendingCount()

    override fun triggerManualSync() {
        syncScheduler.scheduleSync(replaceExisting = true)
    }

    override suspend fun syncNow(): SyncBatchResult {
        val result = syncProcessor.syncAll()
        if (result.needsRetry) {
            syncScheduler.scheduleSync(replaceExisting = false)
        }
        return result
    }

    override suspend fun retryConflict(clientRequestId: String) {
        pendingVendaDao.updateStatus(
            clientRequestId = clientRequestId,
            status = PendingVendaStatus.PENDENTE,
            tentativas = 0,
            ultimoErro = null
        )
        syncNow()
    }

    override suspend fun discardPending(clientRequestId: String) {
        transactionRunner.runInTransaction {
            val existing = pendingVendaDao.getById(clientRequestId) ?: return@runInTransaction
            if (existing.status == PendingVendaStatus.SINCRONIZANDO) {
                return@runInTransaction
            }
            if (existing.status == PendingVendaStatus.PENDENTE) {
                try {
                    val venda = gson.fromJson(existing.payloadJson, Venda::class.java)
                    venda?.itens?.forEach { item ->
                        artesanatoCacheDao.incrementarEstoque(item.artesanatoId, item.quantidade)
                    }
                } catch (_: Exception) {
                    // payload corrompido: apenas descarta registro
                }
            }
            pendingVendaDao.deleteById(clientRequestId)
        }
    }
}
