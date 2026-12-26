package com.projeto.mamaecontente.domain.model

data class UserSession(
    val id: String = "",
    val ipAddress: String? = null,
    val startedAt: String? = null,
    val lastAccessAt: String? = null,
    val clients: List<String> = emptyList()
)

data class AdminUser(
    val id: String = "",
    val username: String = "",
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val enabled: Boolean = true,
    val roles: List<String> = emptyList(),
    val online: Boolean = false,
    val activeSessionsCount: Int = 0,
    val lastLoginAt: String? = null,
    val lastAccessAt: String? = null,
    val presetName: String? = null,
    val activeSessions: List<UserSession> = emptyList()
) {
    fun displayName(): String =
        listOfNotNull(firstName?.trim()?.takeIf { it.isNotEmpty() }, lastName?.trim()?.takeIf { it.isNotEmpty() })
            .joinToString(" ")
            .ifBlank { username }
}

data class RolePreset(
    val code: String = "",
    val nome: String = "",
    val descricao: String = "",
    val roles: List<String> = emptyList(),
    val permissoesAmigaveis: List<String> = emptyList(),
    val permissoesBloqueadas: List<String> = emptyList(),
    val usuariosCount: Int = 0
)

data class AuditEntry(
    val id: String = "",
    val modulo: String = "",
    val acao: String = "",
    val entidade: String = "",
    val entidadeId: String = "",
    val titulo: String = "",
    val resumoDiff: String = "",
    val autorUsername: String = "",
    val autorNome: String = "",
    val ocorridoEm: String? = null
)

data class AdminDashboard(
    val totalVoluntarias: Int = 0,
    val voluntariasAtivas: Int = 0,
    val onlineAgora: Int = 0,
    val acoesHoje: Long = 0L,
    val contasInativas60Dias: Int = 0,
    val atividadeRecente: List<AuditEntry> = emptyList()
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
