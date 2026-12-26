package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.ItemDoacaoRepository
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItem
import com.projeto.mamaecontente.domain.model.KitItemRequest
import com.projeto.mamaecontente.domain.model.Tamanho
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `load sucesso carrega detalhes do kit e filtra itens de doacao com estoque positivo`() = runTest(testDispatcher) {
        val kit = Kit(
            id = 1L,
            gestanteId = 10L,
            gestanteNome = "Ana Paula",
            status = "MONTAGEM",
            itens = listOf(KitItem(1L, 1L, 5L, "Body RN", 2))
        )
        val estoque = listOf(
            ItemDoacao(5L, "Body RN", "Roupas", Tamanho.RN, Genero.U, 4, ""),
            ItemDoacao(6L, "Fralda Zerada", "Fraldas", null, Genero.U, 0, "")
        )
        val viewModel = KitDetailViewModel(FakeKitRepo(kit = kit), FakeItemDoacaoRepo(Result.success(estoque)))

        viewModel.load(1L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is KitDetailUiState.Loaded)
        assertEquals("Ana Paula", (state as KitDetailUiState.Loaded).kit.gestanteNome)
        assertEquals(1, state.kit.itens.size)
        assertEquals(1, viewModel.itensDisponiveis.value.size)
        assertEquals("Body RN", viewModel.itensDisponiveis.value.first().nome)
        assertNull(viewModel.erroItensDisponiveis.value)
    }

    @Test
    fun `load falha em buscarPorId expoe KitDetailUiState Error`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kit, buscarResult = Result.failure(RuntimeException("Kit não encontrado"))),
            FakeItemDoacaoRepo(Result.success(emptyList()))
        )

        viewModel.load(1L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is KitDetailUiState.Error)
        assertEquals("Kit não encontrado", (state as KitDetailUiState.Error).message)
    }

    @Test
    fun `load falha em getDoacoes expoe erroItensDisponiveis e recarregar limpa erro`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val itemRepo = FakeItemDoacaoRepo(Result.failure(RuntimeException("Sem conexão")))
        val viewModel = KitDetailViewModel(FakeKitRepo(kit = kit), itemRepo)

        viewModel.load(1L)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is KitDetailUiState.Loaded)
        assertEquals("Sem conexão", viewModel.erroItensDisponiveis.value)
        assertTrue(viewModel.itensDisponiveis.value.isEmpty())

        itemRepo.result = Result.success(listOf(ItemDoacao(5L, "Body RN", "Roupas", Tamanho.RN, Genero.U, 3, "")))
        viewModel.recarregarItensDisponiveis()
        advanceUntilIdle()

        assertNull(viewModel.erroItensDisponiveis.value)
        assertEquals(1, viewModel.itensDisponiveis.value.size)
    }

    @Test
    fun `adicionarItem sucesso atualiza kit, chama onSuccess e recarrega estoque`() = runTest(testDispatcher) {
        val kitInicial = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val kitAtualizado = kitInicial.copy(itens = listOf(KitItem(2L, 1L, 5L, "Body RN", 1)))
        val itemRepo = FakeItemDoacaoRepo(Result.success(listOf(ItemDoacao(5L, "Body RN", "Roupas", Tamanho.RN, Genero.U, 4, ""))))
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kitInicial, adicionarResult = Result.success(kitAtualizado)),
            itemRepo
        )

        viewModel.load(1L)
        advanceUntilIdle()

        var callbackCalled = false
        viewModel.adicionarItem(1L, 5L, 1) { callbackCalled = true }
        advanceUntilIdle()

        assertTrue(callbackCalled)
        val state = viewModel.uiState.value as KitDetailUiState.Loaded
        assertEquals(1, state.kit.itens.size)
        assertFalse(state.saving)
        assertEquals(2, itemRepo.getDoacoesCalls)
    }

    @Test
    fun `adicionarItem falha mantem Loaded com erro e nao chama onSuccess`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kit, adicionarResult = Result.failure(RuntimeException("Estoque insuficiente"))),
            FakeItemDoacaoRepo(Result.success(emptyList()))
        )

        viewModel.load(1L)
        advanceUntilIdle()

        var callbackCalled = false
        viewModel.adicionarItem(1L, 5L, 99) { callbackCalled = true }
        advanceUntilIdle()

        assertFalse(callbackCalled)
        val state = viewModel.uiState.value as KitDetailUiState.Loaded
        assertEquals("Estoque insuficiente", state.error)
        assertFalse(state.saving)
    }

    @Test
    fun `removerItem sucesso atualiza kit e recarrega estoque`() = runTest(testDispatcher) {
        val kitComItem = Kit(
            id = 1L,
            gestanteId = 10L,
            gestanteNome = "Ana Paula",
            status = "MONTAGEM",
            itens = listOf(KitItem(2L, 1L, 5L, "Body RN", 1))
        )
        val kitVazio = kitComItem.copy(itens = emptyList())
        val itemRepo = FakeItemDoacaoRepo(Result.success(emptyList()))
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kitComItem, removerResult = Result.success(kitVazio)),
            itemRepo
        )

        viewModel.load(1L)
        advanceUntilIdle()

        viewModel.removerItem(1L, 2L)
        advanceUntilIdle()

        val state = viewModel.uiState.value as KitDetailUiState.Loaded
        assertTrue(state.kit.itens.isEmpty())
        assertFalse(state.saving)
        assertEquals(2, itemRepo.getDoacoesCalls)
    }

    @Test
    fun `removerItem falha mantem Loaded com erro`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kit, removerResult = Result.failure(RuntimeException("Erro ao remover"))),
            FakeItemDoacaoRepo(Result.success(emptyList()))
        )

        viewModel.load(1L)
        advanceUntilIdle()

        viewModel.removerItem(1L, 2L)
        advanceUntilIdle()

        val state = viewModel.uiState.value as KitDetailUiState.Loaded
        assertEquals("Erro ao remover", state.error)
        assertFalse(state.saving)
    }

    @Test
    fun `entregar falha mantém estado Loaded com mensagem de erro e permite clearError`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val viewModel = KitDetailViewModel(
            FakeKitRepo(kit = kit, entregarResult = Result.failure(RuntimeException("Kit vazio não pode ser entregue"))),
            FakeItemDoacaoRepo(Result.success(emptyList()))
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
            FakeKitRepo(kit = kitMontagem, entregarResult = Result.success(kitEntregue)),
            FakeItemDoacaoRepo(Result.success(emptyList()))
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

    @Test
    fun `deletarKit sucesso chama onSuccess e falha mantem Loaded com erro`() = runTest(testDispatcher) {
        val kit = Kit(id = 1L, gestanteId = 10L, gestanteNome = "Ana Paula", status = "MONTAGEM")
        val repoSucesso = FakeKitRepo(kit = kit, deletarResult = Result.success(Unit))
        val vmSucesso = KitDetailViewModel(repoSucesso, FakeItemDoacaoRepo(Result.success(emptyList())))

        vmSucesso.load(1L)
        advanceUntilIdle()

        var deleted = false
        vmSucesso.deletarKit(1L) { deleted = true }
        advanceUntilIdle()
        assertTrue(deleted)

        val repoFalha = FakeKitRepo(kit = kit, deletarResult = Result.failure(RuntimeException("Não permitido")))
        val vmFalha = KitDetailViewModel(repoFalha, FakeItemDoacaoRepo(Result.success(emptyList())))
        vmFalha.load(1L)
        advanceUntilIdle()

        var deletedFalha = false
        vmFalha.deletarKit(1L) { deletedFalha = true }
        advanceUntilIdle()
        assertFalse(deletedFalha)
        val errState = vmFalha.uiState.value as KitDetailUiState.Loaded
        assertEquals("Não permitido", errState.error)
        assertFalse(errState.saving)
    }

    private class FakeKitRepo(
        private val kit: Kit,
        private val buscarResult: Result<Kit> = Result.success(kit),
        private val adicionarResult: Result<Kit> = Result.success(kit),
        private val removerResult: Result<Kit> = Result.success(kit),
        private val entregarResult: Result<Kit> = Result.success(kit.copy(status = "ENTREGUE")),
        private val deletarResult: Result<Unit> = Result.success(Unit)
    ) : KitRepository {
        override suspend fun listarTodos(): Result<List<Kit>> = Result.success(listOf(kit))
        override suspend fun buscarPorId(id: Long): Result<Kit> = buscarResult
        override suspend fun criar(gestanteId: Long): Result<Kit> = Result.success(kit)
        override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit> = adicionarResult
        override suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit> = removerResult
        override suspend fun entregar(kitId: Long): Result<Kit> = entregarResult
        override suspend fun deletar(id: Long): Result<Unit> = deletarResult
    }

    private class FakeItemDoacaoRepo(
        var result: Result<List<ItemDoacao>>
    ) : ItemDoacaoRepository {
        var getDoacoesCalls = 0
        override suspend fun getDoacoes(categoria: String?, tamanho: String?): Result<List<ItemDoacao>> {
            getDoacoesCalls++
            return result
        }
        override suspend fun getDoacaoById(id: Long): Result<ItemDoacao> = Result.failure(UnsupportedOperationException())
        override suspend fun addDoacao(doacao: ItemDoacao): Result<ItemDoacao> = Result.success(doacao)
        override suspend fun updateDoacao(id: Long, doacao: ItemDoacao): Result<ItemDoacao> = Result.success(doacao)
        override suspend fun deleteDoacao(id: Long): Result<Unit> = Result.success(Unit)
    }
}
