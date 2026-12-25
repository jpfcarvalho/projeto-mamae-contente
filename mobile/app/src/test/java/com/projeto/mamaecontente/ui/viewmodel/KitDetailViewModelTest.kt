package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItem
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KitDetailViewModelTest {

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
    fun `load sucesso carrega detalhes do kit`() = runTest(testDispatcher) {
        val kit = Kit(
            id = 1L,
            gestanteId = 10L,
            gestanteNome = "Ana Paula",
            status = "MONTAGEM",
            itens = listOf(KitItem(1L, 1L, 5L, "Body RN", 2))
        )
        val viewModel = KitDetailViewModel(FakeKitRepo(kit = kit))

        viewModel.load(1L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is KitDetailUiState.Loaded)
        assertEquals("Ana Paula", (state as KitDetailUiState.Loaded).kit.gestanteNome)
        assertEquals(1, state.kit.itens.size)
    }

    @Test
    fun `entregar falha mantém estado Loaded com mensagem de erro e permite clearError`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kit, entregarResult = Result.failure(RuntimeException("Kit vazio não pode ser entregue")))
        )

        viewModel.load(1L)
        advanceUntilIdle()

        var delivered = false
        viewModel.entregar(1L) { delivered = true }
        advanceUntilIdle()

        assertEquals(false, delivered)
        val errState = viewModel.uiState.value as KitDetailUiState.Loaded
        assertEquals("Kit vazio não pode ser entregue", errState.error)
        assertEquals(false, errState.saving)

        viewModel.clearError()
        assertNull((viewModel.uiState.value as KitDetailUiState.Loaded).error)
    }

    @Test
    fun `entregar sucesso atualiza kit para ENTREGUE e chama callback`() = runTest(testDispatcher) {
        val kitMontagem = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val kitEntregue = kitMontagem.copy(status = "ENTREGUE")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kitMontagem, entregarResult = Result.success(kitEntregue))
        )

        viewModel.load(1L)
        advanceUntilIdle()

        var delivered = false
        viewModel.entregar(1L) { delivered = true }
        advanceUntilIdle()

        assertTrue(delivered)
        val finalState = viewModel.uiState.value as KitDetailUiState.Loaded
        assertEquals("ENTREGUE", finalState.kit.status)
    }

    private class FakeKitRepo(
        private val kit: Kit,
        private val entregarResult: Result<Kit> = Result.success(kit.copy(status = "ENTREGUE"))
    ) : KitRepository {
        override suspend fun listarTodos(): Result<List<Kit>> = Result.success(listOf(kit))
        override suspend fun buscarPorId(id: Long): Result<Kit> = Result.success(kit)
        override suspend fun criar(gestanteId: Long): Result<Kit> = Result.success(kit)
        override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit> = Result.success(kit)
        override suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit> = Result.success(kit)
        override suspend fun entregar(kitId: Long): Result<Kit> = entregarResult
        override suspend fun deletar(id: Long): Result<Unit> = Result.success(Unit)
    }
}
