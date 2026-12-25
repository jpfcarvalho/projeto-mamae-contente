package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.data.repository.VendaRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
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
class VendaListaAndCaixaViewModelTest {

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
    fun `VendaListaViewModel carrega e remove venda da lista usando VendaRepository`() = runTest(testDispatcher) {
        val v1 = Venda(id = 1L, formaPagamento = FormaPagamento.PIX, statusPagamento = StatusPagamento.PAGO, valorTotal = 50.0, itens = emptyList())
        val v2 = Venda(id = 2L, formaPagamento = FormaPagamento.DINHEIRO, statusPagamento = StatusPagamento.PAGO, valorTotal = 30.0, itens = emptyList())
        val viewModel = VendaListaViewModel(FakeVendaRepo(bazar = listOf(v1, v2)))

        viewModel.carregarVendas("bazar")
        advanceUntilIdle()
        assertEquals(2, (viewModel.uiState.value as VendaListaUiState.Success).vendas.size)

        viewModel.deletarVenda(1L)
        advanceUntilIdle()
        val remaining = (viewModel.uiState.value as VendaListaUiState.Success).vendas
        assertEquals(1, remaining.size)
        assertEquals(2L, remaining.first().id)
    }

    @Test
    fun `CaixaViewModel propaga erro ao falhar registrarDoacao`() = runTest(testDispatcher) {
        val viewModel = CaixaViewModel(
            caixaRepository = FakeCaixaRepo(),
            doacaoRepository = FakeDoacaoFinRepo(criarResult = Result.failure(RuntimeException("Erro ao salvar doação"))),
            vendaRepository = FakeVendaRepo()
        )
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is CaixaUiState.Success)

        viewModel.registrarDoacao(100.0, FormaPagamento.PIX, "João")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CaixaUiState.Error)
        assertEquals("Erro ao salvar doação", (state as CaixaUiState.Error).message)
    }

    private class FakeVendaRepo(
        private val bazar: List<Venda> = emptyList(),
        private val avulsas: List<Venda> = emptyList()
    ) : VendaRepository {
        override suspend fun getVendaById(vendaId: Long): Result<Venda> =
            Result.success(bazar.firstOrNull { it.id == vendaId } ?: Venda(id = vendaId, formaPagamento = FormaPagamento.PIX, itens = emptyList()))
        override suspend fun listarVendasBazar(): Result<List<Venda>> = Result.success(bazar)
        override suspend fun listarVendasAvulsas(): Result<List<Venda>> = Result.success(avulsas)
        override suspend fun quitarVenda(vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?, valorPago: Double?): Result<Venda> =
            Result.success(Venda(id = vendaId, formaPagamento = formaPagamento ?: FormaPagamento.PIX, statusPagamento = status, valorPago = valorPago, itens = emptyList()))
        override suspend fun deletarVenda(vendaId: Long): Result<Unit> = Result.success(Unit)
    }

    private class FakeCaixaRepo : CaixaRepository {
        override suspend fun getConsolidado(): Result<CaixaConsolidado> = Result.success(CaixaConsolidado())
        override suspend fun getFiados(): Result<List<FiadoItem>> = Result.success(emptyList())
        override suspend fun getExtrato(): Result<List<ExtratoItem>> = Result.success(emptyList())
    }

    private class FakeDoacaoFinRepo(
        private val criarResult: Result<DoacaoFinanceira> = Result.success(DoacaoFinanceira(valor = 10.0, formaPagamento = FormaPagamento.PIX))
    ) : DoacaoFinanceiraRepository {
        override suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira> = criarResult
        override suspend fun listar(): Result<List<DoacaoFinanceira>> = Result.success(emptyList())
        override suspend fun deletar(id: Long): Result<Unit> = Result.success(Unit)
    }
}
