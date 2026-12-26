package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.data.repository.OfflineVendaRepository
import com.projeto.mamaecontente.data.sync.SyncBatchResult
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.network.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PendingVendasAndHomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `PendingVendasViewModel observa fila e delega sincronizar, reenviar e descartar`() = runTest(testDispatcher) {
        val item = PendingVendaEntity("uuid-1", null, "{}", 50.0, "Maria", "PIX", PendingVendaStatus.CONFLITO, 1, "409")
        val repo = FakeOfflineVendaRepo(listOf(item))
        val vm = PendingVendasViewModel(repo)

        val collectJob = launch { vm.pendingVendas.collect {} }
        advanceUntilIdle()

        assertEquals(1, vm.pendingVendas.value.size)

        vm.sincronizarAgora()
        advanceUntilIdle()
        assertEquals(1, repo.syncNowCalls)

        vm.reenviarConflito("uuid-1")
        advanceUntilIdle()
        assertEquals("uuid-1", repo.lastRetriedId)

        vm.descartar("uuid-1")
        advanceUntilIdle()
        assertEquals("uuid-1", repo.lastDiscardedId)
        assertTrue(vm.pendingVendas.value.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun `HomeViewModel aciona sync a frio quando ha PENDENTE e ignora quando so ha CONFLITO ou fila vazia`() = runTest(testDispatcher) {
        // Sem coletor prévio (cold): deve ler do repositório e disparar sync para PENDENTE
        val offlinePend = FakeOfflineVendaRepo(listOf(PendingVendaEntity("uuid-1", 1L, "{}", 30.0, null, "PIX", PendingVendaStatus.PENDENTE)))
        val vmPend = HomeViewModel(FakeCaixaRepo(), FakeArtesanatoRepo(), FakeBazarRepo(), offlinePend, FakeNetworkMonitor(true))
        vmPend.carregarDados()
        advanceUntilIdle()
        assertTrue(vmPend.uiState.value is HomeUiState.Success)
        assertEquals(1, offlinePend.manualSyncCalls)

        // Apenas CONFLITO: nao deve disparar sync redundante
        val offlineConf = FakeOfflineVendaRepo(listOf(PendingVendaEntity("uuid-2", 1L, "{}", 30.0, null, "PIX", PendingVendaStatus.CONFLITO)))
        val vmConf = HomeViewModel(FakeCaixaRepo(), FakeArtesanatoRepo(), FakeBazarRepo(), offlineConf, FakeNetworkMonitor(true))
        vmConf.carregarDados()
        advanceUntilIdle()
        assertEquals(0, offlineConf.manualSyncCalls)

        // Fila vazia: nao dispara sync
        val offlineEmpty = FakeOfflineVendaRepo(emptyList())
        val vmEmpty = HomeViewModel(FakeCaixaRepo(), FakeArtesanatoRepo(), FakeBazarRepo(), offlineEmpty, FakeNetworkMonitor(true))
        vmEmpty.carregarDados()
        advanceUntilIdle()
        assertEquals(0, offlineEmpty.manualSyncCalls)
    }

    @Test
    fun `HomeViewModel diferencia IOException (isOffline=true) de erro HTTP (isOffline=false) sem disparar sync`() = runTest(testDispatcher) {
        val offlineRepo = FakeOfflineVendaRepo(listOf(PendingVendaEntity("uuid-1", 1L, "{}", 30.0, null, "PIX")))

        val vmIo = HomeViewModel(FakeCaixaRepo(Result.failure(IOException("No net"))), FakeArtesanatoRepo(), FakeBazarRepo(), offlineRepo, FakeNetworkMonitor(false))
        vmIo.carregarDados()
        advanceUntilIdle()
        val ioState = vmIo.uiState.value as HomeUiState.Error
        assertTrue(ioState.isOffline)
        assertEquals(0, offlineRepo.manualSyncCalls)

        val vmHttp = HomeViewModel(FakeCaixaRepo(Result.failure(RuntimeException("HTTP 500"))), FakeArtesanatoRepo(), FakeBazarRepo(), offlineRepo, FakeNetworkMonitor(true))
        vmHttp.carregarDados()
        advanceUntilIdle()
        val httpState = vmHttp.uiState.value as HomeUiState.Error
        assertFalse(httpState.isOffline)
        assertEquals("HTTP 500", httpState.message)
    }

    @Test
    fun `HomeViewModel recarrega automaticamente e sincroniza quando rede volta apos erro offline`() = runTest(testDispatcher) {
        val networkMonitor = FakeNetworkMonitor(initialOnline = false)
        val caixaRepo = MutableCaixaRepo(Result.failure(IOException("Sem internet")))
        val offlineRepo = FakeOfflineVendaRepo(
            listOf(PendingVendaEntity("uuid-auto", 1L, "{}", 45.0, "Ana", "PIX", PendingVendaStatus.PENDENTE))
        )
        val vm = HomeViewModel(caixaRepo, FakeArtesanatoRepo(), FakeBazarRepo(), offlineRepo, networkMonitor)

        vm.carregarDados()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is HomeUiState.Error)
        assertEquals(0, offlineRepo.manualSyncCalls)

        // Rede volta e API responde normalmente -> deve recarregar sem acao manual
        caixaRepo.nextResult = Result.success(
            CaixaConsolidado(200.0, 50.0, 20.0, 270.0, 150.0, 120.0, 0.0, 0.0, 0.0, 0)
        )
        networkMonitor.setOnline(true)
        advanceUntilIdle()

        assertTrue(vm.uiState.value is HomeUiState.Success)
        assertEquals(1, offlineRepo.manualSyncCalls)
    }

    @Test
    fun `HomeViewModel em Success sem pendentes nao recarrega ao reconectar, mas recarrega se houver pendentes`() = runTest(testDispatcher) {
        val networkMonitorEmpty = FakeNetworkMonitor(initialOnline = true)
        val caixaRepoEmpty = CountingCaixaRepo()
        val offlineEmpty = FakeOfflineVendaRepo(emptyList())
        val vmEmpty = HomeViewModel(caixaRepoEmpty, FakeArtesanatoRepo(), FakeBazarRepo(), offlineEmpty, networkMonitorEmpty)

        vmEmpty.carregarDados()
        advanceUntilIdle()
        assertEquals(1, caixaRepoEmpty.calls)

        networkMonitorEmpty.setOnline(false)
        advanceUntilIdle()
        networkMonitorEmpty.setOnline(true)
        advanceUntilIdle()
        assertEquals(1, caixaRepoEmpty.calls)

        val networkMonitorPend = FakeNetworkMonitor(initialOnline = true)
        val caixaRepoPend = CountingCaixaRepo()
        val offlinePend = FakeOfflineVendaRepo(
            listOf(PendingVendaEntity("uuid-2", 1L, "{}", 20.0, null, "PIX", PendingVendaStatus.PENDENTE))
        )
        val vmPend = HomeViewModel(caixaRepoPend, FakeArtesanatoRepo(), FakeBazarRepo(), offlinePend, networkMonitorPend)

        vmPend.carregarDados()
        advanceUntilIdle()
        assertEquals(1, caixaRepoPend.calls)

        networkMonitorPend.setOnline(false)
        advanceUntilIdle()
        networkMonitorPend.setOnline(true)
        advanceUntilIdle()
        assertEquals(2, caixaRepoPend.calls)
        assertEquals(2, offlinePend.manualSyncCalls)
    }

    private class CountingCaixaRepo : CaixaRepository {
        var calls = 0
        override suspend fun getConsolidado(): Result<CaixaConsolidado> {
            calls++
            return Result.success(CaixaConsolidado(100.0, 50.0, 20.0, 170.0, 100.0, 70.0, 0.0, 0.0, 0.0, 0))
        }
        override suspend fun getFiados(): Result<List<FiadoItem>> = Result.success(emptyList())
        override suspend fun getExtrato(): Result<List<ExtratoItem>> = Result.success(emptyList())
    }

    private class FakeNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
        private val flow = MutableStateFlow(initialOnline)
        override val isOnline: StateFlow<Boolean> = flow.asStateFlow()
        fun setOnline(online: Boolean) { flow.value = online }
    }

    private class MutableCaixaRepo(var nextResult: Result<CaixaConsolidado>) : CaixaRepository {
        override suspend fun getConsolidado(): Result<CaixaConsolidado> = nextResult
        override suspend fun getFiados(): Result<List<FiadoItem>> = Result.success(emptyList())
        override suspend fun getExtrato(): Result<List<ExtratoItem>> = Result.success(emptyList())
    }

    private class FakeOfflineVendaRepo(initial: List<PendingVendaEntity>) : OfflineVendaRepository {
        private val flow = MutableStateFlow(initial)
        var manualSyncCalls = 0
        var syncNowCalls = 0
        var lastRetriedId: String? = null
        var lastDiscardedId: String? = null

        override fun observePendingVendas(): Flow<List<PendingVendaEntity>> = flow
        override fun observePendingCount(): Flow<Int> = flow.map { it.size }
        override fun triggerManualSync() { manualSyncCalls++ }
        override suspend fun syncNow(): SyncBatchResult {
            syncNowCalls++
            return SyncBatchResult(0, 0, false)
        }
        override suspend fun retryConflict(clientRequestId: String) { lastRetriedId = clientRequestId }
        override suspend fun discardPending(clientRequestId: String) {
            lastDiscardedId = clientRequestId
            flow.value = flow.value.filterNot { it.clientRequestId == clientRequestId }
        }
    }

    private class FakeBazarRepo : BazarRepository {
        override suspend fun getEventos(): Result<List<EventoBazar>> = Result.success(emptyList())
        override suspend fun getEventoById(id: Long): Result<EventoBazar> = Result.failure(UnsupportedOperationException())
        override suspend fun createEvento(evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar> = Result.failure(UnsupportedOperationException())
        override suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>> = Result.success(emptyList())
        override suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda> = Result.success(venda)
        override suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda> = Result.success(venda)
        override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?): Result<Venda> = Result.failure(UnsupportedOperationException())
    }

    private class FakeCaixaRepo(
        private val consolidadoResult: Result<CaixaConsolidado> = Result.success(
            CaixaConsolidado(100.0, 50.0, 20.0, 170.0, 100.0, 70.0, 0.0, 0.0, 0.0, 0)
        )
    ) : CaixaRepository {
        override suspend fun getConsolidado(): Result<CaixaConsolidado> = consolidadoResult
        override suspend fun getFiados(): Result<List<FiadoItem>> = Result.success(emptyList())
        override suspend fun getExtrato(): Result<List<ExtratoItem>> = Result.success(emptyList())
    }

    private class FakeArtesanatoRepo : ArtesanatoRepository {
        override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> = Result.success(
            listOf(ArtesanatoItem(1L, "Bolsa", "", 50.0, 1, null))
        )
        override suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem> = Result.failure(UnsupportedOperationException())
        override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem> = Result.success(artesanato)
        override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem> = Result.success(artesanato)
        override suspend fun deleteArtesanato(id: Long): Result<Unit> = Result.success(Unit)
    }
}
