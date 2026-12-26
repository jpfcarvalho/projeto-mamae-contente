package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.domain.model.AdminDashboard
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.AuditEntry
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest

interface AdminRepository {
    suspend fun listUsers(): Result<List<AdminUser>>
    suspend fun getUser(id: String): Result<AdminUser>
    suspend fun createUser(request: CreateUserRequest): Result<AdminUser>
    suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser>
    suspend fun deleteUser(id: String): Result<Unit>
    suspend fun assignRoles(id: String, roles: List<String>): Result<Unit>
    suspend fun resetPassword(id: String, newPassword: String): Result<Unit>
    suspend fun revokeSessions(id: String): Result<Unit>
    suspend fun getDashboard(): Result<AdminDashboard>
    suspend fun listRolePresets(): Result<List<RolePreset>>
    suspend fun listAudit(
        modulo: String? = null,
        acao: String? = null,
        busca: String? = null,
        page: Int = 0,
        size: Int = 20
    ): Result<PageResponse<AuditEntry>>
}
