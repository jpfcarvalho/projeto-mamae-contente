package com.projeto.mamaecontente.domain.model

data class AdminUser(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val enabled: Boolean = true,
    val roles: List<String> = emptyList()
)

data class CreateUserRequest(
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val password: String
)

data class UpdateUserRequest(
    val email: String?,
    val firstName: String?,
    val lastName: String?,
    val enabled: Boolean
)
