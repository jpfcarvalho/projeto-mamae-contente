package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VendaViewModelTest {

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
    fun `adicionar, incrementar, decrementar e remover do carrinho mantém consistência do estoque`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(1L, "Tapete", "Crochê", 50.0, 2, "")
        val viewModel = VendaViewModel(
            repository = FakeBazarRepo(),
            artesanatoRepository = FakeArtesanatoRepo(listOf(item))
        )

        viewModel.carregarEstoque()
        advanceUntilIdle()
        assertEquals(2, viewModel.estoque.value.first().quantidade)

        viewModel.adicionarAoCarrinho(item)
        assertEquals(1, viewModel.carrinho.value.first().quantidade)
        assertEquals(1, viewModel.estoque.value.first().quantidade)

        viewModel.incrementarQuantidade(1L)
        assertEquals(2, viewModel.carrinho.value.first().quantidade)
        assertEquals(0, viewModel.estoque.value.first().quantidade)

        // Estoque zerado não permite incrementar além do disponível
        viewModel.incrementarQuantidade(1L)
        assertEquals(2, viewModel.carrinho.value.first().quantidade)
        assertEquals(0, viewModel.estoque.value.first().quantidade)

        viewModel.decrementarQuantidade(1L)
        assertEquals(1, viewModel.carrinho.value.first().quantidade)
        assertEquals(1, viewModel.estoque.value.first().quantidade)

        viewModel.removerDoCarrinho(1L)
        assertTrue(viewModel.carrinho.value.isEmpty())
        assertEquals(2, viewModel.estoque.value.first().quantidade)
    }

    @Test
    fun `finalizarVenda sucesso limpa carrinho e emite Success`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(1L, "Bolsa", "Macramê", 80.0, 3, "")
        val bazarRepo = FakeBazarRepo()
        val viewModel = VendaViewModel(bazarRepo, FakeArtesanatoRepo(listOf(item)))

        viewModel.carregarEstoque()
        advanceUntilIdle()
        viewModel.adicionarAoCarrinho(item)
        assertEquals(80.0, viewModel.calcularTotal(), 0.001)

        viewModel.finalizarVenda(10L, FormaPagamento.PIX, "Maria", StatusPagamento.PAGO)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is VendaUiState.Success)
        assertTrue(viewModel.carrinho.value.isEmpty())
        assertEquals(10L, bazarRepo.lastEventoId)
    }

    @Test
    fun `finalizarVenda e finalizarVendaAvulsa emitem SuccessOffline quando id retornado eh nulo`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(1L, "Tapete", "Desc", 40.0, 3, null)
        val offlineBazarRepo = FakeBazarRepo(offlineMode = true)
        val viewModel = VendaViewModel(offlineBazarRepo, FakeArtesanatoRepo(listOf(item)))

        viewModel.carregarEstoque()
        advanceUntilIdle()
        viewModel.adicionarAoCarrinho(item)
        viewModel.finalizarVenda(10L, FormaPagamento.PIX, "Maria", StatusPagamento.PAGO)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is VendaUiState.SuccessOffline)

        viewModel.resetState()
        viewModel.adicionarAoCarrinho(item)
        viewModel.finalizarVendaAvulsa(FormaPagamento.DINHEIRO, null, StatusPagamento.PAGO)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is VendaUiState.SuccessOffline)
    }

    private class FakeArtesanatoRepo(private val itens: List<ArtesanatoItem>) : ArtesanatoRepository {
        override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> = Result.success(itens)
        override suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem> = Result.failure(UnsupportedOperationException())
        override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem> = Result.success(artesanato)
        override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem> = Result.success(artesanato)
        override suspend fun deleteArtesanato(id: Long): Result<Unit> = Result.success(Unit)
    }

    private class FakeBazarRepo(private val offlineMode: Boolean = false) : BazarRepository {
        var lastEventoId: Long? = null
        override suspend fun getEventos(): Result<List<EventoBazar>> = Result.success(emptyList())
        override suspend fun getEventoById(id: Long): Result<EventoBazar> = Result.failure(UnsupportedOperationException())
        override suspend fun createEvento(evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar> = Result.failure(UnsupportedOperationException())
        override suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>> = Result.success(emptyList())
        override suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda> {
            lastEventoId = eventoId
            return Result.success(venda.copy(id = if (offlineMode) null else 1L))
        }
        override suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda> =
            Result.success(venda.copy(id = if (offlineMode) null else 2L))
        override suspend fun updateStatusPagamento(
            eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?
        ): Result<Venda> = Result.failure(UnsupportedOperationException())
    }
}
