package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.ImageUploadRepository
import com.projeto.mamaecontente.data.repository.ItemDoacaoRepository
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import com.projeto.mamaecontente.domain.usecase.UploadImagemUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArtesanatoAndDoacaoViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fakeImagePart(): MultipartBody.Part =
        MultipartBody.Part.createFormData("file", "foto.jpg", "bytes".toRequestBody("image/jpeg".toMediaType()))

    // ---- ArtesanatoViewModel ----

    @Test
    fun `ArtesanatoViewModel getArtesanatos sucesso atualiza lista e uiState`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(1L, "Manta Tricô", "Bege", 45.0, 5)
        val repo = FakeArtesanatoRepository(listResult = Result.success(listOf(item)))
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(FakeImageUploadRepository()))

        vm.getArtesanatos()
        advanceUntilIdle()

        assertEquals(listOf(item), vm.artesanatos.value)
        assertEquals(ArtesanatoUiState.SuccessList(listOf(item)), vm.uiState.value)
    }

    @Test
    fun `ArtesanatoViewModel getArtesanatos falha emite Error`() = runTest(testDispatcher) {
        val repo = FakeArtesanatoRepository(listResult = Result.failure(RuntimeException("Timeout")))
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(FakeImageUploadRepository()))

        vm.getArtesanatos()
        advanceUntilIdle()

        assertEquals(ArtesanatoUiState.Error("Timeout"), vm.uiState.value)
    }

    @Test
    fun `ArtesanatoViewModel getArtesanatoById emite SuccessItem e Error`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(2L, "Sapatinho", "Lã", 30.0, 3)
        val repo = FakeArtesanatoRepository(byIdResult = Result.success(item))
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(FakeImageUploadRepository()))
        val events = mutableListOf<ArtesanatoEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events.add(it) } }

        vm.getArtesanatoById(2L)
        advanceUntilIdle()

        assertEquals(listOf(ArtesanatoEvent.SuccessItem(item)), events)

        repo.byIdResult = Result.failure(RuntimeException("Não encontrado"))
        vm.getArtesanatoById(99L)
        advanceUntilIdle()

        assertEquals(ArtesanatoEvent.Error("Não encontrado"), events.last())
        job.cancel()
    }

    @Test
    fun `ArtesanatoViewModel addArtesanato faz upload de imagem, salva e recarrega lista`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(null, "Manta", "Lã", 50.0, 2)
        val repo = FakeArtesanatoRepository()
        val uploader = FakeImageUploadRepository(Result.success("https://cdn.ong/manta.jpg"))
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(uploader))
        val events = mutableListOf<ArtesanatoEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events.add(it) } }

        vm.addArtesanato(item, fakeImagePart())
        advanceUntilIdle()

        assertEquals("https://cdn.ong/manta.jpg", repo.lastAdded?.urlImagem)
        assertTrue(events.contains(ArtesanatoEvent.SuccessSave))
        assertEquals(1, repo.listCalls)
        job.cancel()
    }

    @Test
    fun `ArtesanatoViewModel addArtesanato aborta quando upload falha`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(null, "Manta", "Lã", 50.0, 2)
        val repo = FakeArtesanatoRepository()
        val uploader = FakeImageUploadRepository(Result.failure(RuntimeException("Cloudinary 500")))
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(uploader))
        val events = mutableListOf<ArtesanatoEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events.add(it) } }

        vm.addArtesanato(item, fakeImagePart())
        advanceUntilIdle()

        assertEquals(null, repo.lastAdded)
        assertTrue(events.single() is ArtesanatoEvent.Error)
        assertTrue((events.single() as ArtesanatoEvent.Error).message.contains("Cloudinary 500"))
        job.cancel()
    }

    @Test
    fun `ArtesanatoViewModel updateArtesanato e deleteArtesanato emitem eventos esperados`() = runTest(testDispatcher) {
        val item = ArtesanatoItem(5L, "Touca", "Algodão", 25.0, 4)
        val repo = FakeArtesanatoRepository()
        val vm = ArtesanatoViewModel(repo, UploadImagemUseCase(FakeImageUploadRepository()))
        val events = mutableListOf<ArtesanatoEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events.add(it) } }

        vm.updateArtesanato(5L, item, null)
        advanceUntilIdle()
        assertEquals(5L, repo.lastUpdatedId)
        assertEquals(listOf(ArtesanatoEvent.SuccessSave), events)

        events.clear()
        vm.deleteArtesanato(5L)
        advanceUntilIdle()
        assertEquals(5L, repo.lastDeletedId)
        assertEquals(listOf(ArtesanatoEvent.SuccessDelete), events)

        events.clear()
        repo.deleteResult = Result.failure(RuntimeException("Vinculado a venda"))
        vm.deleteArtesanato(5L)
        advanceUntilIdle()
        assertEquals(listOf(ArtesanatoEvent.Error("Vinculado a venda")), events)
        job.cancel()
    }

    // ---- DoacaoViewModel ----

    @Test
    fun `DoacaoViewModel getDoacoes repassa filtros e trata erro`() = runTest(testDispatcher) {
        val item = ItemDoacao(1L, "Body RN", "Roupas", Tamanho.RN, Genero.U, 10)
        val repo = FakeItemDoacaoRepository(listResult = Result.success(listOf(item)))
        val vm = DoacaoViewModel(repo, UploadImagemUseCase(FakeImageUploadRepository()))

        vm.getDoacoes(categoria = "Roupas", tamanho = Tamanho.RN)
        advanceUntilIdle()

        assertEquals("Roupas", repo.lastCategoria)
        assertEquals("RN", repo.lastTamanho)
        assertEquals(listOf(item), vm.doacoes.value)
        assertEquals(DoacaoUiState.SuccessList(listOf(item)), vm.uiState.value)

        repo.listResult = Result.failure(RuntimeException("Sem conexão"))
        vm.getDoacoes()
        advanceUntilIdle()
        assertEquals(DoacaoUiState.Error("Sem conexão"), vm.uiState.value)
    }

    @Test
    fun `DoacaoViewModel CRUD completo com upload e falha de upload`() = runTest(testDispatcher) {
        val item = ItemDoacao(3L, "Fralda P", "Fraldas", null, Genero.U, 8)
        val repo = FakeItemDoacaoRepository(byIdResult = Result.success(item))
        val uploader = FakeImageUploadRepository(Result.success("https://cdn.ong/fralda.jpg"))
        val vm = DoacaoViewModel(repo, UploadImagemUseCase(uploader))
        val events = mutableListOf<DoacaoEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events.add(it) } }

        vm.getDoacaoById(3L)
        advanceUntilIdle()
        assertEquals(listOf(DoacaoEvent.SuccessItem(item)), events)

        events.clear()
        vm.addDoacao(item, fakeImagePart())
        advanceUntilIdle()
        assertEquals("https://cdn.ong/fralda.jpg", repo.lastAdded?.urlImagem)
        assertEquals(listOf(DoacaoEvent.SuccessSave), events)

        events.clear()
        vm.updateDoacao(3L, item, null)
        advanceUntilIdle()
        assertEquals(3L, repo.lastUpdatedId)
        assertEquals(1, repo.updateCalls)
        assertEquals(listOf(DoacaoEvent.SuccessSave), events)

        events.clear()
        vm.deleteDoacao(3L)
        advanceUntilIdle()
        assertEquals(3L, repo.lastDeletedId)
        assertEquals(listOf(DoacaoEvent.SuccessDelete), events)

        events.clear()
        repo.updateCalls = 0
        uploader.result = Result.failure(RuntimeException("Upload falhou"))
        vm.updateDoacao(3L, item, fakeImagePart())
        advanceUntilIdle()
        assertEquals(0, repo.updateCalls)
        assertEquals(1, events.size)
        assertTrue(events.single() is DoacaoEvent.Error)
        assertTrue((events.single() as DoacaoEvent.Error).message.contains("Upload falhou"))
        job.cancel()
    }

    private class FakeImageUploadRepository(
        var result: Result<String> = Result.success("https://cdn.ong/default.jpg")
    ) : ImageUploadRepository {
        override suspend fun uploadImage(file: MultipartBody.Part): Result<String> = result
    }

    private class FakeArtesanatoRepository(
        var listResult: Result<List<ArtesanatoItem>> = Result.success(emptyList()),
        var byIdResult: Result<ArtesanatoItem> = Result.failure(RuntimeException("empty")),
        var deleteResult: Result<Unit> = Result.success(Unit)
    ) : ArtesanatoRepository {
        var listCalls = 0
        var lastAdded: ArtesanatoItem? = null
        var lastUpdatedId: Long? = null
        var lastDeletedId: Long? = null

        override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> {
            listCalls++
            return listResult
        }
        override suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem> = byIdResult
        override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
            lastAdded = artesanato
            return Result.success(artesanato.copy(id = 10L))
        }
        override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
            lastUpdatedId = id
            return Result.success(artesanato)
        }
        override suspend fun deleteArtesanato(id: Long): Result<Unit> {
            lastDeletedId = id
            return deleteResult
        }
    }

    private class FakeItemDoacaoRepository(
        var listResult: Result<List<ItemDoacao>> = Result.success(emptyList()),
        var byIdResult: Result<ItemDoacao> = Result.failure(RuntimeException("empty"))
    ) : ItemDoacaoRepository {
        var lastCategoria: String? = null
        var lastTamanho: String? = null
        var lastAdded: ItemDoacao? = null
        var lastUpdatedId: Long? = null
        var updateCalls: Int = 0
        var lastDeletedId: Long? = null

        override suspend fun getDoacoes(categoria: String?, tamanho: String?): Result<List<ItemDoacao>> {
            lastCategoria = categoria
            lastTamanho = tamanho
            return listResult
        }
        override suspend fun getDoacaoById(id: Long): Result<ItemDoacao> = byIdResult
        override suspend fun addDoacao(doacao: ItemDoacao): Result<ItemDoacao> {
            lastAdded = doacao
            return Result.success(doacao.copy(id = 20L))
        }
        override suspend fun updateDoacao(id: Long, doacao: ItemDoacao): Result<ItemDoacao> {
            updateCalls++
            lastUpdatedId = id
            return Result.success(doacao)
        }
        override suspend fun deleteDoacao(id: Long): Result<Unit> {
            lastDeletedId = id
            return Result.success(Unit)
        }
    }
}
