package com.projeto.mamaecontente.data.sync

import com.google.gson.Gson
import com.projeto.mamaecontente.data.local.ArtesanatoCacheDao
import com.projeto.mamaecontente.data.local.ArtesanatoCacheEntity
import com.projeto.mamaecontente.data.local.EventoBazarCacheDao
import com.projeto.mamaecontente.data.local.EventoBazarCacheEntity
import com.projeto.mamaecontente.data.local.LocalTransactionRunner
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.remote.ArtesanatoApiService
import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.data.remote.PageMetadata
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.repository.ArtesanatoRepositoryImpl
import com.projeto.mamaecontente.data.repository.BazarRepositoryImpl
import com.projeto.mamaecontente.data.repository.OfflineVendaRepositoryImpl
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.ItemVendaRequest
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class OfflinePdvSyncTest {

    private val gson = Gson()
    private val directTx = object : LocalTransactionRunner {
        override suspend fun <T> runInTransaction(block: suspend () -> T): T = block()
    }

    @Test
    fun `BazarRepositoryImpl enfileira venda offline em IOException e decrementa cache atomicamente`() = runTest {
        val pendingDao = InMemoryPendingVendaDao()
        val cacheDao = InMemoryArtesanatoCacheDao(
            mutableListOf(ArtesanatoCacheEntity(5L, "Bolsa", "Desc", 50.0, 4, null))
        )
        val scheduler = FakeSyncScheduler()
        val api = FakeEventoBazarApi(onRealizarVenda = { _, _ -> throw IOException("No network") })

        val repo = BazarRepositoryImpl(api, pendingDao, cacheDao, InMemoryEventoBazarCacheDao(), directTx, scheduler, gson)
        val venda = Venda(
            formaPagamento = FormaPagamento.PIX,
            nomeCliente = "Maria",
            itens = listOf(ItemVendaRequest(5L, "Bolsa", 2, 50.0))
        )

        val result = repo.realizarVenda(1L, venda)

        assertTrue(result.isSuccess)
        val savedOffline = result.getOrThrow()
        assertNull(savedOffline.id)
        assertNotNull(savedOffline.clientRequestId)
        assertNotNull(savedOffline.dataVendaCliente)
        assertEquals(100.0, savedOffline.valorTotal ?: 0.0, 0.001)
        assertEquals(1, pendingDao.items.size)
        assertEquals(PendingVendaStatus.PENDENTE, pendingDao.items.first().status)
        assertEquals(2, cacheDao.items.first().quantidade)
        assertEquals(1, scheduler.scheduleCalls)
    }

    @Test
    fun `BazarRepositoryImpl online envia metadados e nao enfileira em HttpException 409`() = runTest {
        val pendingDao = InMemoryPendingVendaDao()
        val cacheDao = InMemoryArtesanatoCacheDao()
        val scheduler = FakeSyncScheduler()
        var capturedVenda: Venda? = null
        val http409 = httpException(409, """{"message":"Estoque insuficiente"}""")
        val api = FakeEventoBazarApi(
            onRealizarVenda = { _, v ->
                capturedVenda = v
                v.copy(id = 99L)
            },
            onRealizarVendaAvulsa = { throw http409 }
        )

        val repo = BazarRepositoryImpl(api, pendingDao, cacheDao, InMemoryEventoBazarCacheDao(), directTx, scheduler, gson)
        val vendaOnline = Venda(
            formaPagamento = FormaPagamento.PIX,
            itens = listOf(ItemVendaRequest(5L, "Bolsa", 1, 50.0)),
            clientRequestId = "fixed-uuid"
        )
        val ok = repo.realizarVenda(3L, vendaOnline)
        assertTrue(ok.isSuccess)
        assertEquals("fixed-uuid", capturedVenda?.clientRequestId)
        assertNotNull(capturedVenda?.dataVendaCliente)

        val fail = repo.realizarVendaAvulsa(vendaOnline)
        assertTrue(fail.isFailure)
        assertTrue(pendingDao.items.isEmpty())
        assertEquals(0, scheduler.scheduleCalls)
    }

    @Test
    fun `OfflineVendaSyncProcessor trata sucesso, 409, 422 errors, 403, 401, 500, IOException e JSON invalido`() = runTest {
        val vOk = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(1L, "A", 1, 10.0)), clientRequestId = "uuid-ok")
        val v409 = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(2L, "B", 1, 20.0)), clientRequestId = "uuid-409")
        val v422 = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(3L, "C", 1, 30.0)), clientRequestId = "uuid-422")
        val vBad = "{corrompido"
        val v500 = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(4L, "D", 1, 40.0)), clientRequestId = "uuid-500")
        val vIo = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(5L, "E", 1, 50.0)), clientRequestId = "uuid-io")

        val pendingDao = InMemoryPendingVendaDao(
            mutableListOf(
                PendingVendaEntity("uuid-ok", 1L, gson.toJson(vOk), 10.0, null, "PIX"),
                PendingVendaEntity("uuid-409", null, gson.toJson(v409), 20.0, null, "PIX"),
                PendingVendaEntity("uuid-422", null, gson.toJson(v422), 30.0, null, "PIX"),
                PendingVendaEntity("uuid-bad", null, vBad, 0.0, null, "PIX"),
                PendingVendaEntity("uuid-500", null, gson.toJson(v500), 40.0, null, "PIX"),
                PendingVendaEntity("uuid-io", null, gson.toJson(vIo), 50.0, null, "PIX")
            )
        )

        val api = FakeEventoBazarApi(
            onRealizarVenda = { _, venda -> venda.copy(id = 100L) },
            onRealizarVendaAvulsa = { venda ->
                when (venda.clientRequestId) {
                    "uuid-409" -> throw httpException(409, """{"message":"Estoque insuficiente para o item: B"}""")
                    "uuid-422" -> throw httpException(422, """{"errors":{"itens":"lista vazia"}}""")
                    "uuid-500" -> throw httpException(500, """{"message":"Erro interno"}""")
                    else -> throw IOException("Timeout")
                }
            }
        )

        val result = OfflineVendaSyncProcessor(pendingDao, api, gson).syncAll()

        assertEquals(1, result.syncedCount)
        assertEquals(3, result.conflictCount)
        assertTrue(result.needsRetry)

        assertNull(pendingDao.items.find { it.clientRequestId == "uuid-ok" })
        assertEquals("Estoque insuficiente para o item: B", pendingDao.items.first { it.clientRequestId == "uuid-409" }.ultimoErro)
        assertEquals("itens: lista vazia", pendingDao.items.first { it.clientRequestId == "uuid-422" }.ultimoErro)
        assertEquals(PendingVendaStatus.CONFLITO, pendingDao.items.first { it.clientRequestId == "uuid-bad" }.status)
        assertEquals(PendingVendaStatus.PENDENTE, pendingDao.items.first { it.clientRequestId == "uuid-500" }.status)
        assertEquals(PendingVendaStatus.PENDENTE, pendingDao.items.first { it.clientRequestId == "uuid-io" }.status)
    }

    @Test
    fun `OfflineVendaSyncProcessor interrompe lote sem retry infinito em 401 e 403 e reverte em CancellationException`() = runTest {
        val v1 = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(1L, "A", 1, 10.0)), clientRequestId = "uuid-401")
        val dao401 = InMemoryPendingVendaDao(mutableListOf(PendingVendaEntity("uuid-401", null, gson.toJson(v1), 10.0, null, "PIX")))
        val res401 = OfflineVendaSyncProcessor(dao401, FakeEventoBazarApi(onRealizarVendaAvulsa = { throw httpException(401, "") }), gson).syncAll()
        assertFalse(res401.needsRetry)
        assertEquals(PendingVendaStatus.PENDENTE, dao401.items.first().status)

        val dao403 = InMemoryPendingVendaDao(mutableListOf(PendingVendaEntity("uuid-403", null, gson.toJson(v1), 10.0, null, "PIX")))
        val res403 = OfflineVendaSyncProcessor(dao403, FakeEventoBazarApi(onRealizarVendaAvulsa = { throw httpException(403, "") }), gson).syncAll()
        assertFalse(res403.needsRetry)
        assertEquals(1, res403.conflictCount)
        assertEquals(PendingVendaStatus.CONFLITO, dao403.items.first().status)

        val daoCancel = InMemoryPendingVendaDao(mutableListOf(PendingVendaEntity("uuid-cancel", null, gson.toJson(v1), 10.0, null, "PIX")))
        var cancelled = false
        try {
            OfflineVendaSyncProcessor(daoCancel, FakeEventoBazarApi(onRealizarVendaAvulsa = { throw CancellationException("cancel") }), gson).syncAll()
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
        assertEquals(PendingVendaStatus.PENDENTE, daoCancel.items.first().status)
    }

    @Test
    fun `ArtesanatoRepositoryImpl desconta reservas pendentes no refresh online e trata IOException vs HttpException`() = runTest {
        val cacheDao = InMemoryArtesanatoCacheDao()
        val vPendente = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(1L, "Tapete", 2, 45.0)), clientRequestId = "u1")
        val pendingDao = InMemoryPendingVendaDao(
            mutableListOf(PendingVendaEntity("u1", null, gson.toJson(vPendente), 90.0, null, "PIX"))
        )
        var mode = "online"
        val api = object : ArtesanatoApiService {
            override suspend fun getArtesanatos(page: Int, size: Int): PageResponse<ArtesanatoItem> {
                return when (mode) {
                    "io" -> throw IOException("Offline")
                    "http500" -> throw httpException(500, "")
                    else -> PageResponse(
                        content = listOf(ArtesanatoItem(1L, "Tapete", "Desc", 45.0, 5, null)),
                        page = PageMetadata(size = 20, number = 0, totalElements = 1, totalPages = 1)
                    )
                }
            }
            override suspend fun getArtesanatoById(id: Long) = throw UnsupportedOperationException()
            override suspend fun addArtesanato(artesanato: ArtesanatoItem) = throw UnsupportedOperationException()
            override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem) = throw UnsupportedOperationException()
            override suspend fun deleteArtesanato(id: Long) = throw UnsupportedOperationException()
        }

        val repo = ArtesanatoRepositoryImpl(api, cacheDao, pendingDao, gson)

        // Online: servidor tem 5, fila offline tem 2 -> retorna e cacheia 3!
        val online = repo.getArtesanatos()
        assertTrue(online.isSuccess)
        assertEquals(3, online.getOrThrow().first().quantidade)
        assertEquals(3, cacheDao.items.first().quantidade)

        // IOException com cache cheio -> retorna cache
        mode = "io"
        val offline = repo.getArtesanatos()
        assertTrue(offline.isSuccess)
        assertEquals(3, offline.getOrThrow().first().quantidade)

        // HttpException com cache cheio -> NAO mascara erro HTTP com cache
        mode = "http500"
        assertTrue(repo.getArtesanatos().isFailure)

        // IOException com cache vazio -> falha
        cacheDao.clearAll()
        mode = "io"
        assertTrue(repo.getArtesanatos().isFailure)
    }

    @Test
    fun `OfflineVendaRepositoryImpl observa fila, reenvia conflito e repoe estoque ao descartar`() = runTest {
        val v1 = Venda(formaPagamento = FormaPagamento.PIX, itens = listOf(ItemVendaRequest(5L, "Bolsa", 2, 50.0)), clientRequestId = "uuid-1")
        val pendingDao = InMemoryPendingVendaDao(
            mutableListOf(
                PendingVendaEntity("uuid-1", null, gson.toJson(v1), 100.0, null, "PIX", PendingVendaStatus.CONFLITO, 2, "Erro")
            )
        )
        val cacheDao = InMemoryArtesanatoCacheDao(
            mutableListOf(ArtesanatoCacheEntity(5L, "Bolsa", null, 50.0, 1, null))
        )
        val scheduler = FakeSyncScheduler()
        val syncProcessor = OfflineVendaSyncProcessor(pendingDao, FakeEventoBazarApi(), gson)
        val repo = OfflineVendaRepositoryImpl(pendingDao, cacheDao, directTx, scheduler, syncProcessor, gson)

        assertEquals(1, repo.observePendingCount().first())
        assertEquals(1, repo.observePendingVendas().first().size)

        repo.triggerManualSync()
        assertEquals(1, scheduler.scheduleCalls)

        // retryConflict reseta status e executa sync imediato (0ms), removendo item sincronizado
        repo.retryConflict("uuid-1")
        assertTrue(pendingDao.items.isEmpty())

        // Reinsere item PENDENTE para testar discardPending
        pendingDao.insert(PendingVendaEntity("uuid-1", null, gson.toJson(v1), 100.0, null, "PIX", PendingVendaStatus.PENDENTE, 0, null))
        repo.discardPending("uuid-1")
        assertTrue(pendingDao.items.isEmpty())
        assertEquals(3, cacheDao.items.first().quantidade)
        assertNull(ArtesanatoCacheEntity.fromDomain(ArtesanatoItem(null, "Sem ID", "", 10.0, 1, null)))
        assertEquals("", ArtesanatoCacheEntity(1L, "X", null, 10.0, 1, null).toDomain().descricao)

        // Caso CONFLITO: descarta sem criar estoque fantasma
        pendingDao.insert(PendingVendaEntity("uuid-conf", null, gson.toJson(v1), 100.0, null, "PIX", PendingVendaStatus.CONFLITO, 1, "409"))
        repo.discardPending("uuid-conf")
        assertTrue(pendingDao.items.isEmpty())
        assertEquals(3, cacheDao.items.first().quantidade)

        // Caso SINCRONIZANDO: nao descarta venda em voo nem altera estoque
        pendingDao.insert(PendingVendaEntity("uuid-sync", null, gson.toJson(v1), 100.0, null, "PIX", PendingVendaStatus.SINCRONIZANDO, 1, null))
        repo.discardPending("uuid-sync")
        assertEquals(1, pendingDao.items.size)
        assertEquals(3, cacheDao.items.first().quantidade)
    }

    @Test
    fun `BazarRepositoryImpl popula cache de eventos online e faz fallback em IOException`() = runTest {
        val eventoDao = InMemoryEventoBazarCacheDao()
        var failNetwork = false
        val api = FakeEventoBazarApi(
            onGetEventos = {
                if (failNetwork) throw IOException("Offline")
                PageResponse(
                    content = listOf(EventoBazar(1L, "Bazar de Natal", "2026-12-20T09:00:00", null, "Sede", StatusEventoBazar.OCORRENDO)),
                    page = PageMetadata(20, 0, 1, 1)
                )
            }
        )
        val repo = BazarRepositoryImpl(
            api, InMemoryPendingVendaDao(), InMemoryArtesanatoCacheDao(), eventoDao, directTx, FakeSyncScheduler(), gson
        )

        val online = repo.getEventos()
        assertTrue(online.isSuccess)
        assertEquals(1, eventoDao.items.size)

        failNetwork = true
        val offline = repo.getEventos()
        assertTrue(offline.isSuccess)
        assertEquals("Bazar de Natal", offline.getOrThrow().first().nome)
        assertEquals(StatusEventoBazar.OCORRENDO, offline.getOrThrow().first().status)
    }

    private fun httpException(code: Int, body: String): HttpException =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    private class FakeSyncScheduler : SyncScheduler {
        var scheduleCalls = 0
        var lastReplaceExisting = false
        override fun scheduleSync(replaceExisting: Boolean) {
            scheduleCalls++
            lastReplaceExisting = replaceExisting
        }
    }

    private class InMemoryPendingVendaDao(
        val items: MutableList<PendingVendaEntity> = mutableListOf()
    ) : PendingVendaDao {
        private val flow = MutableStateFlow(items.toList())
        override suspend fun insert(entity: PendingVendaEntity) {
            if (items.none { it.clientRequestId == entity.clientRequestId }) {
                items.add(entity)
                flow.value = items.toList()
            }
        }
        override fun observeAll(): Flow<List<PendingVendaEntity>> = flow
        override fun observePendingCount(): Flow<Int> = flow.map { it.size }
        override suspend fun getById(clientRequestId: String): PendingVendaEntity? =
            items.find { it.clientRequestId == clientRequestId }
        override suspend fun getSyncable(): List<PendingVendaEntity> =
            items.filter { it.status == PendingVendaStatus.PENDENTE || it.status == PendingVendaStatus.SINCRONIZANDO }
        override suspend fun updateStatus(clientRequestId: String, status: String, tentativas: Int, ultimoErro: String?) {
            val idx = items.indexOfFirst { it.clientRequestId == clientRequestId }
            if (idx >= 0) {
                items[idx] = items[idx].copy(status = status, tentativas = tentativas, ultimoErro = ultimoErro)
                flow.value = items.toList()
            }
        }
        override suspend fun deleteById(clientRequestId: String) {
            items.removeAll { it.clientRequestId == clientRequestId }
            flow.value = items.toList()
        }
    }

    private class InMemoryArtesanatoCacheDao(
        val items: MutableList<ArtesanatoCacheEntity> = mutableListOf()
    ) : ArtesanatoCacheDao {
        override suspend fun getAll(): List<ArtesanatoCacheEntity> = items.toList()
        override suspend fun insertAll(items: List<ArtesanatoCacheEntity>) { this.items.addAll(items) }
        override suspend fun clearAll() { items.clear() }
        override suspend fun decrementarEstoque(id: Long, qtd: Int) {
            val idx = items.indexOfFirst { it.id == id }
            if (idx >= 0) {
                items[idx] = items[idx].copy(quantidade = maxOf(0, items[idx].quantidade - qtd))
            }
        }
        override suspend fun incrementarEstoque(id: Long, qtd: Int) {
            val idx = items.indexOfFirst { it.id == id }
            if (idx >= 0) {
                items[idx] = items[idx].copy(quantidade = items[idx].quantidade + qtd)
            }
        }
    }

    private class InMemoryEventoBazarCacheDao(
        val items: MutableList<EventoBazarCacheEntity> = mutableListOf()
    ) : EventoBazarCacheDao {
        override suspend fun getAll(): List<EventoBazarCacheEntity> = items.toList()
        override suspend fun insertAll(items: List<EventoBazarCacheEntity>) { this.items.addAll(items) }
        override suspend fun clearAll() { items.clear() }
    }

    private class FakeEventoBazarApi(
        private val onGetEventos: suspend () -> PageResponse<EventoBazar> = { throw UnsupportedOperationException() },
        private val onRealizarVenda: suspend (Long, Venda) -> Venda = { _, v -> v.copy(id = 1L) },
        private val onRealizarVendaAvulsa: suspend (Venda) -> Venda = { v -> v.copy(id = 2L) }
    ) : EventoBazarApiService {
        override suspend fun getEventos(page: Int, size: Int): PageResponse<EventoBazar> = onGetEventos()
        override suspend fun getEventoById(id: Long): EventoBazar = throw UnsupportedOperationException()
        override suspend fun createEvento(evento: EventoBazar): EventoBazar = throw UnsupportedOperationException()
        override suspend fun updateEvento(id: Long, evento: EventoBazar): EventoBazar = throw UnsupportedOperationException()
        override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): EventoBazar = throw UnsupportedOperationException()
        override suspend fun getVendasEvento(eventoId: Long): List<Venda> = emptyList()
        override suspend fun realizarVenda(eventoId: Long, venda: Venda): Venda = onRealizarVenda(eventoId, venda)
        override suspend fun realizarVendaAvulsa(venda: Venda): Venda = onRealizarVendaAvulsa(venda)
        override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?, valorPago: Double?): Venda = throw UnsupportedOperationException()
    }
}
