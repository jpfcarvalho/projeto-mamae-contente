package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.data.repository.GestanteRepository
import com.projeto.mamaecontente.data.repository.KitRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.Gestante
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GestanteAndAdminViewModelsTest {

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
    fun `GestanteListViewModel carrega gestantes e agrupa kits por gestanteId`() = runTest(testDispatcher) {
        val gestantes = listOf(
            Gestante(id = 1L, nome = "Maria Silva", contato = "(11) 99999-0000", dataPrevistaParto = "2026-12-15"),
            Gestante(id = 2L, nome = "Ana Oliveira", dataPrevistaParto = "2027-01-20")
        )
        val kits = listOf(
            Kit(id = 10L, gestanteId = 1L, gestanteNome = "Maria Silva", status = "MONTAGEM"),
            Kit(id = 11L, gestanteId = 1L, gestanteNome = "Maria Silva", status = "ENTREGUE")
        )
        val vm = GestanteListViewModel(FakeGestanteRepo(Result.success(gestantes)), FakeKitRepo(Result.success(kits)))

        vm.load()
        advanceUntilIdle()

        val state = vm.uiState.value as GestanteListUiState.Success
        assertEquals(2, state.list.size)
        assertEquals(2, vm.kitsPorGestante.value[1L]?.size)
        assertTrue(vm.kitsPorGestante.value[2L].isNullOrEmpty())
    }

    @Test
    fun `GestanteListViewModel degrada graciosamente quando listar kits falha e propaga erro de gestantes`() = runTest(testDispatcher) {
        val gestantes = listOf(Gestante(id = 1L, nome = "Maria Silva", dataPrevistaParto = "2026-12-15"))
        val vmOk = GestanteListViewModel(
            FakeGestanteRepo(Result.success(gestantes)),
            FakeKitRepo(Result.failure(RuntimeException("Erro kits")))
        )
        vmOk.load()
        advanceUntilIdle()
        assertTrue(vmOk.uiState.value is GestanteListUiState.Success)
        assertTrue(vmOk.kitsPorGestante.value.isEmpty())

        val vmErr = GestanteListViewModel(
            FakeGestanteRepo(Result.failure(RuntimeException("Falha gestantes"))),
            FakeKitRepo()
        )
        vmErr.load()
        advanceUntilIdle()
        assertEquals("Falha gestantes", (vmErr.uiState.value as GestanteListUiState.Error).message)
    }

    @Test
    fun `GestanteFormViewModel carrega gestante, filtra kits e trata erro de load`() = runTest(testDispatcher) {
        val gestante = Gestante(id = 1L, nome = "Maria Silva", dataPrevistaParto = "2026-12-15")
        val kits = listOf(
            Kit(id = 10L, gestanteId = 1L, gestanteNome = "Maria Silva", status = "MONTAGEM"),
            Kit(id = 12L, gestanteId = 2L, gestanteNome = "Outra", status = "ENTREGUE")
        )
        val vm = GestanteFormViewModel(
            FakeGestanteRepo(buscarResult = Result.success(gestante)),
            FakeKitRepo(Result.success(kits))
        )

        vm.load(1L)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is GestanteFormUiState.Loaded)
        assertEquals(1, vm.kitsDaGestante.value.size)

        val vmErr = GestanteFormViewModel(
            FakeGestanteRepo(buscarResult = Result.failure(RuntimeException("Não encontrada"))),
            FakeKitRepo()
        )
        vmErr.load(99L)
        advanceUntilIdle()
        assertEquals("Não encontrada", (vmErr.uiState.value as GestanteFormUiState.Error).message)
    }

    @Test
    fun `GestanteFormViewModel save cria, atualiza com trim e retorna para Idle no sucesso`() = runTest(testDispatcher) {
        val repo = FakeGestanteRepo()
        val vm = GestanteFormViewModel(repo, FakeKitRepo())

        var created = false
        vm.save(null, " Maria ", "   ", " 119999 ", " 2026-12-15 ", "  ") { created = true }
        advanceUntilIdle()
        assertTrue(created)
        assertTrue(vm.uiState.value is GestanteFormUiState.Idle)
        assertEquals("Maria", repo.lastSaved?.nome)
        assertNull(repo.lastSaved?.endereco)
        assertEquals("119999", repo.lastSaved?.contato)
        assertEquals("2026-12-15", repo.lastSaved?.dataPrevistaParto)
        assertNull(repo.lastSaved?.observacoes)

        var updated = false
        vm.save(7L, "Maria Editada", "Rua B", "", "2026-12-20", "Obs") { updated = true }
        advanceUntilIdle()
        assertTrue(updated)
        assertEquals(7L, repo.lastUpdatedId)
    }

    @Test
    fun `GestanteFormViewModel save falha e deletar sucesso e falha`() = runTest(testDispatcher) {
        val vmSaveErr = GestanteFormViewModel(
            FakeGestanteRepo(salvarResult = Result.failure(RuntimeException("Erro ao salvar"))),
            FakeKitRepo()
        )
        var savedErr = false
        vmSaveErr.save(null, "Maria", "", "", "2026-12-15", "") { savedErr = true }
        advanceUntilIdle()
        assertFalse(savedErr)
        assertEquals("Erro ao salvar", (vmSaveErr.uiState.value as GestanteFormUiState.Error).message)

        val vmDelOk = GestanteFormViewModel(FakeGestanteRepo(deletarResult = Result.success(Unit)), FakeKitRepo())
        var deleted = false
        vmDelOk.deletar(1L) { deleted = true }
        advanceUntilIdle()
        assertTrue(deleted)
        assertTrue(vmDelOk.uiState.value is GestanteFormUiState.Idle)

        val vmDelErr = GestanteFormViewModel(
            FakeGestanteRepo(deletarResult = Result.failure(RuntimeException("Não é possível excluir esta gestante"))),
            FakeKitRepo()
        )
        var deletedErr = false
        vmDelErr.deletar(1L) { deletedErr = true }
        advanceUntilIdle()
        assertFalse(deletedErr)
        assertTrue((vmDelErr.uiState.value as GestanteFormUiState.Error).message.contains("Não é possível excluir"))
    }

    @Test
    fun `AdminUserListViewModel carrega sucesso e traduz HttpException e IOException`() = runTest(testDispatcher) {
        val users = listOf(AdminUser("1", "admin", "admin@ong.org", "Admin", "ONG", true, listOf("ADMIN")))
        val vmOk = AdminUserListViewModel(FakeAdminRepo(Result.success(users)))
        vmOk.loadUsers()
        advanceUntilIdle()
        assertEquals(1, (vmOk.uiState.value as AdminUserListUiState.Success).users.size)

        val http500 = HttpException(Response.error<Any>(500, "err".toResponseBody("text/plain".toMediaType())))
        val http504 = HttpException(Response.error<Any>(504, "err".toResponseBody("text/plain".toMediaType())))
        val http403 = HttpException(Response.error<Any>(403, "err".toResponseBody("text/plain".toMediaType())))
        val http401 = HttpException(Response.error<Any>(401, "err".toResponseBody("text/plain".toMediaType())))

        val vm500 = AdminUserListViewModel(FakeAdminRepo(Result.failure(http500)))
        vm500.loadUsers()
        advanceUntilIdle()
        val msg500 = (vm500.uiState.value as AdminUserListUiState.Error).message
        assertTrue(msg500.contains("temporariamente indisponível"))
        assertFalse(msg500.contains("Keycloak"))

        assertTrue(vm500.formatAdminError(http504).contains("temporariamente indisponível"))
        assertTrue(vm500.formatAdminError(http403).contains("permissão"))
        assertTrue(vm500.formatAdminError(http401).contains("sessão expirou"))
        assertTrue(vm500.formatAdminError(IOException("Failed to connect")).contains("Falha de conexão"))
        assertEquals("Erro ao carregar voluntários.", vm500.formatAdminError(RuntimeException("   ")))
    }

    private class FakeGestanteRepo(
        private val listResult: Result<List<Gestante>> = Result.success(emptyList()),
        private val buscarResult: Result<Gestante> = Result.success(Gestante(id = 1L, nome = "Maria")),
        private val salvarResult: Result<Gestante> = Result.success(Gestante(id = 1L, nome = "Maria")),
        private val deletarResult: Result<Unit> = Result.success(Unit)
    ) : GestanteRepository {
        var lastSaved: Gestante? = null
        var lastUpdatedId: Long? = null
        override suspend fun listarTodas(): Result<List<Gestante>> = listResult
        override suspend fun buscarPorId(id: Long): Result<Gestante> = buscarResult
        override suspend fun salvar(gestante: Gestante): Result<Gestante> {
            lastSaved = gestante
            return salvarResult
        }
        override suspend fun atualizar(id: Long, gestante: Gestante): Result<Gestante> {
            lastUpdatedId = id
            lastSaved = gestante
            return salvarResult
        }
        override suspend fun deletar(id: Long): Result<Unit> = deletarResult
    }

    private class FakeKitRepo(
        private val listResult: Result<List<Kit>> = Result.success(emptyList())
    ) : KitRepository {
        override suspend fun listarTodos(): Result<List<Kit>> = listResult
        override suspend fun buscarPorId(id: Long): Result<Kit> = Result.failure(UnsupportedOperationException())
        override suspend fun criar(gestanteId: Long): Result<Kit> = Result.failure(UnsupportedOperationException())
        override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit> = Result.failure(UnsupportedOperationException())
        override suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit> = Result.failure(UnsupportedOperationException())
        override suspend fun entregar(kitId: Long): Result<Kit> = Result.failure(UnsupportedOperationException())
        override suspend fun deletar(id: Long): Result<Unit> = Result.success(Unit)
    }

    private class FakeAdminRepo(
        private val listResult: Result<List<AdminUser>>
    ) : AdminRepository {
        override suspend fun listUsers(): Result<List<AdminUser>> = listResult
        override suspend fun getUser(id: String): Result<AdminUser> = Result.failure(UnsupportedOperationException())
        override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> = Result.failure(UnsupportedOperationException())
        override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = Result.failure(UnsupportedOperationException())
        override suspend fun deleteUser(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> = Result.success(Unit)
        override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> = Result.success(Unit)
        override suspend fun revokeSessions(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun getDashboard() = Result.success(com.projeto.mamaecontente.domain.model.AdminDashboard())
        override suspend fun listRolePresets() = Result.success(emptyList<com.projeto.mamaecontente.domain.model.RolePreset>())
        override suspend fun listAudit(modulo: String?, acao: String?, busca: String?, page: Int, size: Int) =
            Result.success(com.projeto.mamaecontente.data.remote.PageResponse<com.projeto.mamaecontente.domain.model.AuditEntry>(emptyList()))
    }
}
