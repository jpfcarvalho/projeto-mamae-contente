package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DoacaoFinanceiraAndKitViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---- DoacaoFinanceiraListViewModel ----

    @Test
    fun `DoacaoFinanceiraListViewModel carregarDoacoes sucesso e falha`() = runTest(testDispatcher) {
        val doacao = DoacaoFinanceira(id = 1L, valor = 150.0, formaPagamento = FormaPagamento.PIX, nomeDoador = "Maria")
        val repo = FakeDoacaoFinanceiraRepository(listResult = Result.success(listOf(doacao)))
        val vm = DoacaoFinanceiraListViewModel(repo)

        vm.carregarDoacoes()
        advanceUntilIdle()
        assertEquals(DoacaoFinanceiraListUiState.Success(listOf(doacao)), vm.uiState.value)

        repo.listResult = Result.failure(RuntimeException("Erro API"))
        vm.carregarDoacoes()
        advanceUntilIdle()
        assertEquals(DoacaoFinanceiraListUiState.Error("Erro API"), vm.uiState.value)
    }

    @Test
    fun `DoacaoFinanceiraListViewModel deletarDoacao recarrega lista ou emite erro`() = runTest(testDispatcher) {
        val repo = FakeDoacaoFinanceiraRepository(listResult = Result.success(emptyList()))
        val vm = DoacaoFinanceiraListViewModel(repo)

        vm.deletarDoacao(7L)
        advanceUntilIdle()
        assertEquals(7L, repo.lastDeletedId)
        assertEquals(1, repo.listCalls)
        assertEquals(DoacaoFinanceiraListUiState.Success(emptyList()), vm.uiState.value)

        repo.deleteResult = Result.failure(RuntimeException("Permissão negada"))
        vm.deletarDoacao(8L)
        advanceUntilIdle()
        assertEquals(DoacaoFinanceiraListUiState.Error("Permissão negada"), vm.uiState.value)
    }

    // ---- KitListViewModel ----

    @Test
    fun `KitListViewModel load sucesso e falha`() = runTest(testDispatcher) {
        val kit = Kit(id = 10L, gestanteId = 1L, gestanteNome = "Ana Silva", status = "MONTAGEM")
        val repo = FakeKitRepository(listResult = Result.success(listOf(kit)))
        val vm = KitListViewModel(repo)

        vm.load()
        advanceUntilIdle()
        assertEquals(KitListUiState.Success(listOf(kit)), vm.uiState.value)

        repo.listResult = Result.failure(RuntimeException("Banco offline"))
        vm.load()
        advanceUntilIdle()
        assertEquals(KitListUiState.Error("Banco offline"), vm.uiState.value)
    }

    // ---- KitCriarViewModel ----

    @Test
    fun `KitCriarViewModel criar sucesso retorna kitId e falha emite Error`() = runTest(testDispatcher) {
        val created = Kit(id = 42L, gestanteId = 3L, gestanteNome = "Camila", status = "MONTAGEM")
        val repo = FakeKitRepository(createResult = Result.success(created))
        val vm = KitCriarViewModel(repo)

        vm.criar(gestanteId = 3L)
        advanceUntilIdle()
        assertEquals(3L, repo.lastCreatedGestanteId)
        assertEquals(KitCriarUiState.Success(42L), vm.uiState.value)

        repo.createResult = Result.failure(RuntimeException("Gestante não encontrada"))
        vm.criar(gestanteId = 999L)
        advanceUntilIdle()
        assertEquals(KitCriarUiState.Error("Gestante não encontrada"), vm.uiState.value)
    }

    private class FakeDoacaoFinanceiraRepository(
        var listResult: Result<List<DoacaoFinanceira>> = Result.success(emptyList()),
        var deleteResult: Result<Unit> = Result.success(Unit)
    ) : DoacaoFinanceiraRepository {
        var listCalls = 0
        var lastDeletedId: Long? = null

        override suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira> = Result.success(dto)
        override suspend fun listar(): Result<List<DoacaoFinanceira>> {
            listCalls++
            return listResult
        }
        override suspend fun deletar(id: Long): Result<Unit> {
            lastDeletedId = id
            return deleteResult
        }
    }

    private class FakeKitRepository(
        var listResult: Result<List<Kit>> = Result.success(emptyList()),
        var createResult: Result<Kit> = Result.success(Kit(id = 1L))
    ) : KitRepository {
        var lastCreatedGestanteId: Long? = null

        override suspend fun listarTodos(): Result<List<Kit>> = listResult
        override suspend fun buscarPorId(id: Long): Result<Kit> = Result.success(Kit(id = id))
        override suspend fun criar(gestanteId: Long): Result<Kit> {
            lastCreatedGestanteId = gestanteId
            return createResult
        }
        override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit> = Result.success(Kit(id = kitId))
        override suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit> = Result.success(Kit(id = kitId))
        override suspend fun entregar(kitId: Long): Result<Kit> = Result.success(Kit(id = kitId, status = "ENTREGUE"))
        override suspend fun deletar(id: Long): Result<Unit> = Result.success(Unit)
    }
}
