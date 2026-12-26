package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminDashboard
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.AuditEntry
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
class AdminGovernanceViewModelsTest {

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
    fun `AdminDashboardViewModel carrega KPIs e atividade recente com sucesso`() = runTest {
        val dashboard = AdminDashboard(
            totalVoluntarias = 12,
            voluntariasAtivas = 11,
            onlineAgora = 3,
            acoesHoje = 28L,
            contasInativas60Dias = 2,
            atividadeRecente = listOf(
                AuditEntry(id = "ADM-1", modulo = "ADMIN", acao = "REVOGOU", titulo = "Sessão", resumoDiff = "Manual")
            )
        )
        val vm = AdminDashboardViewModel(FakeGovernanceAdminRepo(dashboardResult = Result.success(dashboard)))

        vm.loadDashboard()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is AdminDashboardUiState.Success)
        val loaded = (state as AdminDashboardUiState.Success).dashboard
        assertEquals(3, loaded.onlineAgora)
        assertEquals(28L, loaded.acoesHoje)
        assertEquals(1, loaded.atividadeRecente.size)
    }

    @Test
    fun `AdminAuditViewModel filtra por modulo e termo de busca`() = runTest {
        val repo = FakeGovernanceAdminRepo(
            auditResult = Result.success(
                PageResponse(
                    content = listOf(
                        AuditEntry(id = "ENV-1", modulo = "VENDAS", acao = "CRIOU", titulo = "Venda #142", resumoDiff = "PIX")
                    )
                )
            )
        )
        val vm = AdminAuditViewModel(repo)

        vm.selectModulo("VENDAS")
        advanceUntilIdle()
        assertEquals("VENDAS", repo.lastAuditModulo)
        assertEquals(1, vm.uiState.value.entries.size)
        assertFalse(vm.uiState.value.isLoading)

        vm.updateSearch("142")
        advanceUntilIdle()
        assertEquals("142", repo.lastAuditBusca)
    }

    @Test
    fun `AdminRolePresetsViewModel seleciona primeiro preset por padrao e permite trocar selecao`() = runTest {
        val presets = listOf(
            RolePreset(code = "ADMINISTRADORA", nome = "Administradora", usuariosCount = 2),
            RolePreset(code = "CAIXA_PDV", nome = "Caixa / PDV", usuariosCount = 4)
        )
        val vm = AdminRolePresetsViewModel(FakeGovernanceAdminRepo(presetsResult = Result.success(presets)))

        vm.loadPresets()
        advanceUntilIdle()

        assertEquals("ADMINISTRADORA", vm.uiState.value.selectedPreset?.code)

        vm.selectPreset("CAIXA_PDV")
        assertEquals("CAIXA_PDV", vm.uiState.value.selectedPreset?.code)
    }

    @Test
    fun `AdminUserListViewModel revokeUserSessions emite mensagem de sucesso e recarrega lista`() = runTest {
        val repo = FakeGovernanceAdminRepo(
            usersResult = Result.success(listOf(AdminUser(id = "2", username = "maria", online = false)))
        )
        val vm = AdminUserListViewModel(repo)

        vm.revokeUserSessions("2", "Maria Silva")
        advanceUntilIdle()

        assertEquals("2", repo.lastRevokedUserId)
        assertEquals("Sessão de Maria Silva encerrada com sucesso.", vm.actionMessage.value)
        assertTrue(vm.uiState.value is AdminUserListUiState.Success)

        vm.clearActionMessage()
        assertNull(vm.actionMessage.value)
    }

    @Test
    fun `AdminUser displayName trata campos nulos do Gson sem NPE`() {
        val nullFieldsUser = AdminUser(id = "9", username = "voluntaria.nova", email = null, firstName = null, lastName = null)
        assertEquals("voluntaria.nova", nullFieldsUser.displayName())

        val partialUser = AdminUser(id = "10", username = "ana", firstName = "Ana", lastName = null)
        assertEquals("Ana", partialUser.displayName())
    }

    @Test
    fun `AdminAuditViewModel debounce evita multiplas chamadas imediatas durante digitacao`() = runTest {
        val repo = FakeGovernanceAdminRepo()
        val vm = AdminAuditViewModel(repo)

        vm.updateSearch("f")
        vm.updateSearch("fr")
        vm.updateSearch("fralda")
        advanceUntilIdle()

        assertEquals(1, repo.auditCallsCount)
        assertEquals("fralda", repo.lastAuditBusca)
    }

    private class FakeGovernanceAdminRepo(
        private val usersResult: Result<List<AdminUser>> = Result.success(emptyList()),
        private val dashboardResult: Result<AdminDashboard> = Result.success(AdminDashboard()),
        private val presetsResult: Result<List<RolePreset>> = Result.success(emptyList()),
        private val auditResult: Result<PageResponse<AuditEntry>> = Result.success(PageResponse(emptyList())),
        private val revokeResult: Result<Unit> = Result.success(Unit)
    ) : AdminRepository {
        var lastAuditModulo: String? = null
        var lastAuditBusca: String? = null
        var lastRevokedUserId: String? = null
        var auditCallsCount: Int = 0

        override suspend fun listUsers() = usersResult
        override suspend fun getUser(id: String) = Result.failure<AdminUser>(UnsupportedOperationException())
        override suspend fun createUser(request: CreateUserRequest) = Result.failure<AdminUser>(UnsupportedOperationException())
        override suspend fun updateUser(id: String, request: UpdateUserRequest) = Result.failure<AdminUser>(UnsupportedOperationException())
        override suspend fun deleteUser(id: String) = Result.success(Unit)
        override suspend fun assignRoles(id: String, roles: List<String>) = Result.success(Unit)
        override suspend fun resetPassword(id: String, newPassword: String) = Result.success(Unit)
        override suspend fun revokeSessions(id: String): Result<Unit> {
            lastRevokedUserId = id
            return revokeResult
        }
        override suspend fun getDashboard() = dashboardResult
        override suspend fun listRolePresets() = presetsResult
        override suspend fun listAudit(modulo: String?, acao: String?, busca: String?, page: Int, size: Int): Result<PageResponse<AuditEntry>> {
            auditCallsCount++
            lastAuditModulo = modulo
            lastAuditBusca = busca
            return auditResult
        }
    }
}
