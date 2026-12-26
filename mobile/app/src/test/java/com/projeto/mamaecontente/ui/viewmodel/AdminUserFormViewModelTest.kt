package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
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
        private val resetPasswordResult: Result<Unit> = Result.success(Unit)
    ) : AdminRepository {
        var lastResetPassword: String? = null

        override suspend fun listUsers(): Result<List<AdminUser>> = Result.success(listOf(userToReturn))
        override suspend fun getUser(id: String): Result<AdminUser> = Result.success(userToReturn)
        override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> = Result.success(userToReturn)
        override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = Result.success(userToReturn)
        override suspend fun deleteUser(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> = Result.success(Unit)
        override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> {
            lastResetPassword = newPassword
            return resetPasswordResult
        }
        override suspend fun revokeSessions(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun getDashboard() = Result.success(com.projeto.mamaecontente.domain.model.AdminDashboard())
        override suspend fun listRolePresets() = Result.success(emptyList<com.projeto.mamaecontente.domain.model.RolePreset>())
        override suspend fun listAudit(modulo: String?, acao: String?, busca: String?, page: Int, size: Int) =
            Result.success(com.projeto.mamaecontente.data.remote.PageResponse<com.projeto.mamaecontente.domain.model.AuditEntry>(emptyList()))
    }
}
