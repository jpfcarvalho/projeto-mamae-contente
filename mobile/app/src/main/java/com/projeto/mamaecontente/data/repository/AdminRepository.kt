package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest

interface AdminRepository {
    suspend fun listUsers(): Result<List<AdminUser>>
    suspend fun getUser(id: String): Result<AdminUser>
    suspend fun createUser(request: CreateUserRequest): Result<AdminUser>
    suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser>
    suspend fun deleteUser(id: String): Result<Unit>
    suspend fun assignRoles(id: String, roles: List<String>): Result<Unit>
    suspend fun resetPassword(id: String, newPassword: String): Result<Unit>
}
