package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.AdminApiService
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import kotlinx.coroutines.delay

class FakeAdminApiService : AdminApiService {

    private val mockUsers = mutableListOf(
        AdminUser("1", "admin", "admin@mamaecontente.org", "Admin", "Sistema", true, listOf("ADMIN")),
        AdminUser("2", "joao", "joao@mamaecontente.org", "João", "Silva", true, listOf("COMERCIAL")),
        AdminUser("3", "maria", "maria@mamaecontente.org", "Maria", "Santos", true, listOf("ONG"))
    )

    override suspend fun listUsers(): List<AdminUser> {
        delay(500)
        return mockUsers.toList()
    }

    override suspend fun getUser(id: String): AdminUser {
        delay(300)
        return mockUsers.find { it.id == id } ?: throw Exception("Usuário não encontrado")
    }

    override suspend fun createUser(request: CreateUserRequest): AdminUser {
        delay(500)
        val novoId = ((mockUsers.maxOfOrNull { it.id.toLongOrNull() ?: 0L } ?: 0L) + 1L).toString()
        val novo = AdminUser(
            id = novoId,
            username = request.username,
            email = request.email,
            firstName = request.firstName,
            lastName = request.lastName,
            enabled = true
        )
        mockUsers.add(novo)
        return novo
    }

    override suspend fun updateUser(id: String, request: UpdateUserRequest): AdminUser {
        delay(500)
        val index = mockUsers.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = mockUsers[index]
            mockUsers[index] = current.copy(
                email = request.email ?: current.email,
                firstName = request.firstName ?: current.firstName,
                lastName = request.lastName ?: current.lastName,
                enabled = request.enabled
            )
            return mockUsers[index]
        }
        throw Exception("Usuário não encontrado")
    }

    override suspend fun deleteUser(id: String): retrofit2.Response<Void> {
        delay(500)
        mockUsers.removeAll { it.id == id }
        return retrofit2.Response.success(null)
    }

    override suspend fun assignRoles(id: String, body: Map<String, List<String>>): retrofit2.Response<Void> {
        delay(300)
        val roles = body["roles"] ?: return retrofit2.Response.success(null)
        val index = mockUsers.indexOfFirst { it.id == id }
        if (index != -1) {
            mockUsers[index] = mockUsers[index].copy(roles = roles)
        }
        return retrofit2.Response.success(null)
    }

    override suspend fun resetPassword(id: String, body: Map<String, String>): retrofit2.Response<Void> {
        delay(300)
        return retrofit2.Response.success(null)
    }
}
