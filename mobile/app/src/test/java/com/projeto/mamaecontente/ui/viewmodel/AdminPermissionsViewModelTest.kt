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
class AdminPermissionsViewModelTest {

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
    fun `loadRoles sucesso carrega lista de roles do usuário`() = runTest(testDispatcher) {
        val repo = FakeAdminRepo(roles = listOf("ONG", "ONG_KIT_MONTAR"))
        val viewModel = AdminPermissionsViewModel(repo)

        viewModel.loadRoles("u-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is AdminPermissionsUiState.Loaded)
        assertEquals(listOf("ONG", "ONG_KIT_MONTAR"), (state as AdminPermissionsUiState.Loaded).selectedRoles)
    }

    @Test
    fun `saveRoles envia roles selecionadas e dispara callback`() = runTest(testDispatcher) {
        val repo = FakeAdminRepo(roles = listOf("ONG"))
        val viewModel = AdminPermissionsViewModel(repo)

        viewModel.loadRoles("u-1")
        advanceUntilIdle()

        var saved = false
        val novasRoles = listOf("ONG", "ONG_KIT_ENTREGAR")
        viewModel.saveRoles(novasRoles) { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        assertEquals(novasRoles, repo.lastAssignedRoles)
    }

    private class FakeAdminRepo(private val roles: List<String>) : AdminRepository {
        var lastAssignedRoles: List<String>? = null
        override suspend fun listUsers(): Result<List<AdminUser>> = Result.success(emptyList())
        override suspend fun getUser(id: String): Result<AdminUser> =
            Result.success(AdminUser(id = id, username = "voluntaria", roles = roles))
        override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> = Result.failure(UnsupportedOperationException())
        override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = Result.failure(UnsupportedOperationException())
        override suspend fun deleteUser(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> {
            lastAssignedRoles = roles
            return Result.success(Unit)
        }
        override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> = Result.success(Unit)
        override suspend fun revokeSessions(id: String): Result<Unit> = Result.success(Unit)
        override suspend fun getDashboard() = Result.success(com.projeto.mamaecontente.domain.model.AdminDashboard())
        override suspend fun listRolePresets() = Result.success(emptyList<com.projeto.mamaecontente.domain.model.RolePreset>())
        override suspend fun listAudit(modulo: String?, acao: String?, busca: String?, page: Int, size: Int) =
            Result.success(com.projeto.mamaecontente.data.remote.PageResponse<com.projeto.mamaecontente.domain.model.AuditEntry>(emptyList()))
    }
}
