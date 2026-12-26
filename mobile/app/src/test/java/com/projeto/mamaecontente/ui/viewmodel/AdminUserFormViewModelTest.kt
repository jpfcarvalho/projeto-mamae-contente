package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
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
class AdminUserFormViewModelTest {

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
    fun `loadPresets sucesso popula lista e limpa erro`() = runTest(testDispatcher) {
        val sampleUser = AdminUser(id = "user-1", username = "maria", email = "maria@ong.org")
        val presets = listOf(
            RolePreset(code = "VOLUNTARIA_ONG", nome = "Voluntária ONG", descricao = "Gestantes e kits", roles = listOf("ONG")),
            RolePreset(code = "OPERADORA_COMERCIAL", nome = "Comercial", descricao = "PDV e Caixa", roles = listOf("COMERCIAL"))
        )
        val fakeRepo = FakeAdminRepository(userToReturn = sampleUser, presetsResult = Result.success(presets))
        val viewModel = AdminUserFormViewModel(fakeRepo)

        advanceUntilIdle()

        assertEquals(presets, viewModel.presets.value)
        assertNull(viewModel.presetsError.value)
    }

    @Test
    fun `loadPresets falha expoe presetsError e permite retry`() = runTest(testDispatcher) {
        val sampleUser = AdminUser(id = "user-1", username = "maria", email = "maria@ong.org")
        val fakeRepo = FakeAdminRepository(
            userToReturn = sampleUser,
            presetsResult = Result.failure(RuntimeException("Rede indisponível"))
        )
        val viewModel = AdminUserFormViewModel(fakeRepo)

        advanceUntilIdle()

        assertTrue(viewModel.presets.value.isEmpty())
        assertEquals("Rede indisponível", viewModel.presetsError.value)

        val recovered = listOf(RolePreset(code = "ADMIN", nome = "Admin", descricao = "Total", roles = listOf("ADMIN")))
        fakeRepo.presetsResult = Result.success(recovered)
        viewModel.loadPresets()
        advanceUntilIdle()

        assertEquals(recovered, viewModel.presets.value)
        assertNull(viewModel.presetsError.value)
    }

    @Test
    fun `saveUser criacao com presetRoles chama assignRoles e dispara onSuccess`() = runTest(testDispatcher) {
        val createdUser = AdminUser(id = "new-42", username = "beatriz", email = "beatriz@ong.org")
        val fakeRepo = FakeAdminRepository(userToReturn = createdUser)
        val viewModel = AdminUserFormViewModel(fakeRepo)
        advanceUntilIdle()

        var successCalled = false
        viewModel.saveUser(
            nome = "Beatriz",
            sobrenome = "Almeida",
            email = "beatriz@ong.org",
            username = "beatriz",
            password = "Senha@123",
            presetRoles = listOf("ONG", "COMERCIAL")
        ) { successCalled = true }
        advanceUntilIdle()

        assertTrue(successCalled)
        assertEquals(1, fakeRepo.createUserCalls)
        assertEquals("new-42", fakeRepo.lastAssignedUserId)
        assertEquals(listOf("ONG", "COMERCIAL"), fakeRepo.lastAssignedRoles)
    }

    @Test
    fun `saveUser criacao sem presetRoles nao chama assignRoles`() = runTest(testDispatcher) {
        val createdUser = AdminUser(id = "new-43", username = "ana", email = "ana@ong.org")
        val fakeRepo = FakeAdminRepository(userToReturn = createdUser)
        val viewModel = AdminUserFormViewModel(fakeRepo)
        advanceUntilIdle()

        var successCalled = false
        viewModel.saveUser(
            nome = "Ana",
            sobrenome = "Costa",
            email = "ana@ong.org",
            username = "ana",
            password = "Senha@123",
            presetRoles = emptyList()
        ) { successCalled = true }
        advanceUntilIdle()

        assertTrue(successCalled)
        assertEquals(1, fakeRepo.createUserCalls)
        assertNull(fakeRepo.lastAssignedUserId)
    }

    @Test
    fun `saveUser falha parcial em assignRoles emite Error e retry nao duplica createUser`() = runTest(testDispatcher) {
        val createdUser = AdminUser(id = "new-99", username = "carla", email = "carla@ong.org")
        val fakeRepo = FakeAdminRepository(
            userToReturn = createdUser,
            assignRolesResult = Result.failure(RuntimeException("Timeout Keycloak"))
        )
        val viewModel = AdminUserFormViewModel(fakeRepo)
        advanceUntilIdle()
        assertFalse(viewModel.hasPendingCreatedUser.value)

        var successCalled = false
        viewModel.saveUser(
            nome = "Carla",
            sobrenome = "Dias",
            email = "carla@ong.org",
            username = "carla",
            password = "Senha@123",
            presetRoles = listOf("ONG")
        ) { successCalled = true }
        advanceUntilIdle()

        assertFalse(successCalled)
        assertTrue(viewModel.hasPendingCreatedUser.value)
        assertEquals(1, fakeRepo.createUserCalls)
        val errorState = viewModel.uiState.value
        assertTrue(errorState is AdminUserFormUiState.Error)
        assertTrue((errorState as AdminUserFormUiState.Error).message.contains("Conta criada"))

        // Segundo retry ainda falhando deve manter hasPendingCreatedUser = true sem duplicar createUser
        viewModel.saveUser(
            nome = "Carla",
            sobrenome = "Dias",
            email = "carla@ong.org",
            username = "carla",
            password = "Senha@123",
            presetRoles = listOf("ONG")
        ) { successCalled = true }
        advanceUntilIdle()

        assertFalse(successCalled)
        assertTrue(viewModel.hasPendingCreatedUser.value)
        assertEquals(1, fakeRepo.createUserCalls)

        // Retry bem-sucedido deve reutilizar o ID já criado e limpar hasPendingCreatedUser
        fakeRepo.assignRolesResult = Result.success(Unit)
        viewModel.saveUser(
            nome = "Carla",
            sobrenome = "Dias",
            email = "carla@ong.org",
            username = "carla",
            password = "Senha@123",
            presetRoles = listOf("ONG")
        ) { successCalled = true }
        advanceUntilIdle()

        assertTrue(successCalled)
        assertFalse(viewModel.hasPendingCreatedUser.value)
        assertEquals(1, fakeRepo.createUserCalls)
        assertEquals("new-99", fakeRepo.lastAssignedUserId)
        assertEquals(listOf("ONG"), fakeRepo.lastAssignedRoles)
    }

    @Test
    fun `resetPassword sucesso preserva estado Loaded e dispara callback`() = runTest(testDispatcher) {
        val sampleUser = AdminUser(
            id = "user-1",
            username = "maria",
            email = "maria@ong.org",
            firstName = "Maria",
            lastName = "Silva"
        )
        val fakeRepo = FakeAdminRepository(userToReturn = sampleUser)
        val viewModel = AdminUserFormViewModel(fakeRepo)

        viewModel.loadUser("user-1")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is AdminUserFormUiState.Loaded)

        var callbackCalled = false
        viewModel.resetPassword("NovaSenha@123") { callbackCalled = true }
        advanceUntilIdle()

        assertTrue(callbackCalled)
        assertEquals("NovaSenha@123", fakeRepo.lastResetPassword)
        val finalState = viewModel.uiState.value
        assertTrue(finalState is AdminUserFormUiState.Loaded)
        assertEquals(sampleUser, (finalState as AdminUserFormUiState.Loaded).user)
    }

    @Test
    fun `resetPassword falha emite estado Error`() = runTest(testDispatcher) {
        val sampleUser = AdminUser(id = "user-1", username = "maria", email = "maria@ong.org")
        val fakeRepo = FakeAdminRepository(
            userToReturn = sampleUser,
            resetPasswordResult = Result.failure(RuntimeException("Keycloak indisponível"))
        )
        val viewModel = AdminUserFormViewModel(fakeRepo)

        viewModel.loadUser("user-1")
        advanceUntilIdle()

        var callbackCalled = false
        viewModel.resetPassword("NovaSenha@123") { callbackCalled = true }
        advanceUntilIdle()

        assertEquals(false, callbackCalled)
        val finalState = viewModel.uiState.value
        assertTrue(finalState is AdminUserFormUiState.Error)
        assertEquals("Keycloak indisponível", (finalState as AdminUserFormUiState.Error).message)
    }

    private class FakeAdminRepository(
        private val userToReturn: AdminUser,
        private val resetPasswordResult: Result<Unit> = Result.success(Unit),
        var presetsResult: Result<List<RolePreset>> = Result.success(emptyList()),
        var assignRolesResult: Result<Unit> = Result.success(Unit)
    ) : AdminRepository {
        var lastResetPassword: String? = null
        var createUserCalls: Int = 0
        var lastAssignedUserId: String? = null
        var lastAssignedRoles: List<String>? = null

        override suspend fun listUsers(): Result<List<AdminUser>> = Result.success(listOf(userToReturn))
        override suspend fun getUser(id: String): Result<AdminUser> = Result.success(userToReturn)
        override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> {
            createUserCalls++
            return Result.success(userToReturn)
        }
        override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = Result.success(userToReturn)
        override suspend fun deleteUser(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> {
            lastAssignedUserId = id
            lastAssignedRoles = roles
            return assignRolesResult
        }
        override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> {
            lastResetPassword = newPassword
            return resetPasswordResult
        }
        override suspend fun revokeSessions(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun getDashboard() = Result.success(com.projeto.mamaecontente.domain.model.AdminDashboard())
        override suspend fun listRolePresets() = presetsResult
        override suspend fun listAudit(modulo: String?, acao: String?, busca: String?, page: Int, size: Int) =
            Result.success(com.projeto.mamaecontente.data.remote.PageResponse<com.projeto.mamaecontente.domain.model.AuditEntry>(emptyList()))
    }
}
