package com.projeto.mamaecontente.data.sync

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.domain.model.Venda
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

data class SyncBatchResult(
    val syncedCount: Int,
    val conflictCount: Int,
    val needsRetry: Boolean
)

@Singleton
class OfflineVendaSyncProcessor @Inject constructor(
    private val pendingVendaDao: PendingVendaDao,
    private val eventoBazarApiService: EventoBazarApiService,
    private val gson: Gson
) {

    private val syncMutex = Mutex()

    suspend fun syncAll(): SyncBatchResult = syncMutex.withLock {
        val items = pendingVendaDao.getSyncable()
        if (items.isEmpty()) {
            return@withLock SyncBatchResult(syncedCount = 0, conflictCount = 0, needsRetry = false)
        }

        var synced = 0
        var conflicts = 0
        var needsRetry = false

        for (pending in items) {
            val novaTentativa = pending.tentativas + 1
            pendingVendaDao.updateStatus(
                clientRequestId = pending.clientRequestId,
                status = PendingVendaStatus.SINCRONIZANDO,
                tentativas = novaTentativa,
                ultimoErro = pending.ultimoErro
            )

            try {
                val venda = gson.fromJson(pending.payloadJson, Venda::class.java)
                if (venda == null || venda.itens.isNullOrEmpty() || venda.formaPagamento == null) {
                    throw IllegalArgumentException("Payload da venda pendente inválido ou corrompido.")
                }
                if (pending.eventoId != null) {
                    eventoBazarApiService.realizarVenda(pending.eventoId, venda)
                } else {
                    eventoBazarApiService.realizarVendaAvulsa(venda)
                }
                pendingVendaDao.deleteById(pending.clientRequestId)
                synced++
            } catch (e: CancellationException) {
                withContext(NonCancellable) {
                    pendingVendaDao.updateStatus(
                        clientRequestId = pending.clientRequestId,
                        status = PendingVendaStatus.PENDENTE,
                        tentativas = pending.tentativas,
                        ultimoErro = pending.ultimoErro
                    )
                }
                throw e
            } catch (e: HttpException) {
                val code = e.code()
                val serverMessage = extractServerMessage(e)
                when {
                    code == 401 -> {
                        pendingVendaDao.updateStatus(
                            clientRequestId = pending.clientRequestId,
                            status = PendingVendaStatus.PENDENTE,
                            tentativas = pending.tentativas,
                            ultimoErro = "Sessão expirada. Faça login novamente para sincronizar."
                        )
                        // Encerra o lote sem retry infinito sem sessão válida
                        break
                    }
                    code == 408 || code == 429 || code >= 500 -> {
                        pendingVendaDao.updateStatus(
                            clientRequestId = pending.clientRequestId,
                            status = PendingVendaStatus.PENDENTE,
                            tentativas = novaTentativa,
                            ultimoErro = serverMessage
                        )
                        needsRetry = true
                    }
                    else -> {
                        // 400, 403, 404, 409, 422 e demais 4xx definitivos -> CONFLITO (sem loop infinito)
                        pendingVendaDao.updateStatus(
                            clientRequestId = pending.clientRequestId,
                            status = PendingVendaStatus.CONFLITO,
                            tentativas = novaTentativa,
                            ultimoErro = serverMessage
                        )
                        conflicts++
                        if (code == 403) break
                    }
                }
            } catch (e: IOException) {
                pendingVendaDao.updateStatus(
                    clientRequestId = pending.clientRequestId,
                    status = PendingVendaStatus.PENDENTE,
                    tentativas = novaTentativa,
                    ultimoErro = "Sem conexão com o servidor."
                )
                needsRetry = true
                // Sem rede no momento: interrompe lote para não gerar N falhas seguidas
                break
            } catch (e: Exception) {
                pendingVendaDao.updateStatus(
                    clientRequestId = pending.clientRequestId,
                    status = PendingVendaStatus.CONFLITO,
                    tentativas = novaTentativa,
                    ultimoErro = e.message ?: "Erro ao processar venda pendente."
                )
                conflicts++
            }
        }

        SyncBatchResult(syncedCount = synced, conflictCount = conflicts, needsRetry = needsRetry)
    }

    private fun extractServerMessage(e: HttpException): String {
        val rawBody = try {
            e.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!rawBody.isNullOrBlank()) {
            try {
                val type = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(rawBody, type)
                val msg = map["message"] as? String
                if (!msg.isNullOrBlank()) return msg
                @Suppress("UNCHECKED_CAST")
                val errors = map["errors"] as? Map<String, Any>
                if (!errors.isNullOrEmpty()) {
                    return errors.entries.joinToString("; ") { "${it.key}: ${it.value}" }
                }
            } catch (_: Exception) {
                // fallback abaixo
            }
        }
        return "Erro HTTP ${e.code()} ao sincronizar venda."
    }
}
