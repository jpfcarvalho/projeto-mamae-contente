package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.AdminApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.domain.model.AdminDashboard
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.AuditEntry
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val apiService: AdminApiService
) : AdminRepository {

    override suspend fun listUsers(): Result<List<AdminUser>> = safeApiCall { apiService.listUsers() }

    override suspend fun getUser(id: String): Result<AdminUser> = safeApiCall { apiService.getUser(id) }

    override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> = safeApiCall { apiService.createUser(request) }

    override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = safeApiCall { apiService.updateUser(id, request) }

    override suspend fun deleteUser(id: String): Result<Unit> = safeApiCall {
        val response = apiService.deleteUser(id)
        if (response.isSuccessful) Unit else throw Exception("Erro ao deletar usuário: ${response.code()}")
    }

    override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> = safeApiCall {
        val response = apiService.assignRoles(id, mapOf("roles" to roles))
        if (response.isSuccessful) Unit else throw Exception("Erro ao atribuir permissões: ${response.code()}")
    }

    override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> = safeApiCall {
        val response = apiService.resetPassword(id, mapOf("password" to newPassword))
        if (response.isSuccessful) Unit else throw Exception("Erro ao redefinir senha: ${response.code()}")
    }

    override suspend fun revokeSessions(id: String): Result<Unit> = safeApiCall {
        val response = apiService.revokeSessions(id)
        if (response.isSuccessful) Unit else throw Exception("Erro ao encerrar sessão: ${response.code()}")
    }

    override suspend fun getDashboard(): Result<AdminDashboard> = safeApiCall { apiService.getDashboard() }

    override suspend fun listRolePresets(): Result<List<RolePreset>> = safeApiCall { apiService.listRolePresets() }

    override suspend fun listAudit(
        modulo: String?,
        acao: String?,
        busca: String?,
        page: Int,
        size: Int
    ): Result<PageResponse<AuditEntry>> = safeApiCall {
        apiService.listAudit(modulo = modulo, acao = acao, busca = busca, page = page, size = size)
    }
}
