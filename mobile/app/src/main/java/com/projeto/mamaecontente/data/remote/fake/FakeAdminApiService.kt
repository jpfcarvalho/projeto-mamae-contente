package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.AdminApiService
import com.projeto.mamaecontente.data.remote.PageMetadata
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.domain.model.AdminDashboard
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.AuditEntry
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import com.projeto.mamaecontente.domain.model.UserSession
import kotlinx.coroutines.delay

class FakeAdminApiService : AdminApiService {

    private val mockUsers = mutableListOf(
        AdminUser(
            id = "1",
            username = "admin",
            email = "admin@mamaecontente.org",
            firstName = "João",
            lastName = "Admin",
            enabled = true,
            roles = listOf("ADMIN", "COMERCIAL", "ONG"),
            online = true,
            activeSessionsCount = 1,
            lastLoginAt = "2026-12-25T14:22:00",
            lastAccessAt = "2026-12-25T14:25:00",
            presetName = "Administradora",
            activeSessions = listOf(UserSession("s-1", "192.168.0.10", "2026-12-25T14:22:00", "2026-12-25T14:25:00", listOf("mamae-contente-mobile")))
        ),
        AdminUser(
            id = "2",
            username = "maria",
            email = "maria@mamaecontente.org",
            firstName = "Maria",
            lastName = "Silva",
            enabled = true,
            roles = listOf("COMERCIAL", "COMERCIAL_PDV_REALIZAR"),
            online = true,
            activeSessionsCount = 1,
            lastLoginAt = "2026-12-25T13:10:00",
            lastAccessAt = "2026-12-25T14:18:00",
            presetName = "Caixa / PDV",
            activeSessions = listOf(UserSession("s-2", "192.168.0.21", "2026-12-25T13:10:00", "2026-12-25T14:18:00", listOf("mamae-contente-mobile")))
        ),
        AdminUser(
            id = "3",
            username = "ana",
            email = "ana@mamaecontente.org",
            firstName = "Ana Paula",
            lastName = "Costa",
            enabled = true,
            roles = listOf("ONG", "ONG_KIT_MONTAR"),
            online = false,
            activeSessionsCount = 0,
            lastLoginAt = "2026-12-23T18:40:00",
            presetName = "Voluntária ONG"
        )
    )

    private val mockAudit = mutableListOf(
        AuditEntry(
            id = "ENV-101-VENDA-142",
            modulo = "VENDAS",
            acao = "CRIOU",
            entidade = "Venda",
            entidadeId = "142",
            titulo = "Venda #142",
            resumoDiff = "Total: R$ 85,00 • PIX • PAGO",
            autorUsername = "maria",
            autorNome = "Maria Silva",
            ocorridoEm = "2026-12-25T14:22:00"
        ),
        AuditEntry(
            id = "ENV-100-ITEMDOACAO-3",
            modulo = "ONG",
            acao = "EDITOU",
            entidade = "ItemDoacao",
            entidadeId = "3",
            titulo = "Item Doação: Fralda RN",
            resumoDiff = "Quantidade: 18 > 15 (-3)",
            autorUsername = "ana",
            autorNome = "Ana Paula Costa",
            ocorridoEm = "2026-12-25T13:45:00"
        ),
        AuditEntry(
            id = "ADM-12",
            modulo = "ADMIN",
            acao = "REVOGOU",
            entidade = "SESSAO",
            entidadeId = "3",
            titulo = "Sessão Keycloak: Ana Paula Costa",
            resumoDiff = "Sessão encerrada manualmente pelo painel administrativo",
            autorUsername = "admin",
            autorNome = "João Admin",
            ocorridoEm = "2026-12-25T11:10:00"
        )
    )

    override suspend fun listUsers(): List<AdminUser> {
        delay(250)
        return mockUsers.toList()
    }

    override suspend fun getUser(id: String): AdminUser {
        delay(200)
        return mockUsers.find { it.id == id } ?: throw Exception("Usuário não encontrado")
    }

    override suspend fun createUser(request: CreateUserRequest): AdminUser {
        delay(250)
        val novoId = ((mockUsers.maxOfOrNull { it.id.toLongOrNull() ?: 0L } ?: 0L) + 1L).toString()
        val novo = AdminUser(
            id = novoId,
            username = request.username,
            email = request.email,
            firstName = request.firstName,
            lastName = request.lastName,
            enabled = true,
            presetName = "Sem perfil"
        )
        mockUsers.add(novo)
        return novo
    }

    override suspend fun updateUser(id: String, request: UpdateUserRequest): AdminUser {
        delay(250)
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
        delay(250)
        mockUsers.removeAll { it.id == id }
        return retrofit2.Response.success(null)
    }

    override suspend fun assignRoles(id: String, body: Map<String, List<String>>): retrofit2.Response<Void> {
        delay(200)
        val roles = body["roles"] ?: return retrofit2.Response.success(null)
        val index = mockUsers.indexOfFirst { it.id == id }
        if (index != -1) {
            val preset = when {
                roles.contains("ADMIN") -> "Administradora"
                roles.contains("COMERCIAL_CAIXA_LANCAR") -> "Coordenação Comercial"
                roles.contains("COMERCIAL") -> "Caixa / PDV"
                roles.contains("ONG") -> "Voluntária ONG"
                else -> "Personalizado"
            }
            mockUsers[index] = mockUsers[index].copy(roles = roles, presetName = preset)
        }
        return retrofit2.Response.success(null)
    }

    override suspend fun resetPassword(id: String, body: Map<String, String>): retrofit2.Response<Void> {
        delay(200)
        return retrofit2.Response.success(null)
    }

    override suspend fun revokeSessions(id: String): retrofit2.Response<Void> {
        delay(200)
        val index = mockUsers.indexOfFirst { it.id == id }
        if (index != -1) {
            val user = mockUsers[index]
            mockUsers[index] = user.copy(online = false, activeSessionsCount = 0, activeSessions = emptyList())
            mockAudit.add(
                0,
                AuditEntry(
                    id = "ADM-${mockAudit.size + 1}",
                    modulo = "ADMIN",
                    acao = "REVOGOU",
                    entidade = "SESSAO",
                    entidadeId = id,
                    titulo = "Sessão Keycloak: ${user.firstName} ${user.lastName}".trim(),
                    resumoDiff = "Sessão encerrada manualmente pelo painel administrativo",
                    autorUsername = "admin",
                    autorNome = "João Admin",
                    ocorridoEm = "2026-12-25T15:00:00"
                )
            )
        }
        return retrofit2.Response.success(null)
    }

    override suspend fun getDashboard(): AdminDashboard {
        delay(250)
        return AdminDashboard(
            totalVoluntarias = mockUsers.size,
            voluntariasAtivas = mockUsers.count { it.enabled },
            onlineAgora = mockUsers.count { it.online },
            acoesHoje = mockAudit.size.toLong(),
            contasInativas60Dias = 1,
            atividadeRecente = mockAudit.take(5)
        )
    }

    override suspend fun listRolePresets(): List<RolePreset> {
        delay(200)
        return listOf(
            RolePreset(
                code = "ADMINISTRADORA",
                nome = "Administradora",
                descricao = "Acesso total, auditoria e gestão de voluntárias",
                roles = listOf("ADMIN", "COMERCIAL", "ONG"),
                permissoesAmigaveis = listOf(
                    "Gerenciar voluntárias, perfis e encerrar sessões",
                    "Consultar auditoria completa de dados (_aud)",
                    "Acesso irrestrito aos módulos Comercial e ONG"
                ),
                permissoesBloqueadas = emptyList(),
                usuariosCount = mockUsers.count { it.presetName == "Administradora" }
            ),
            RolePreset(
                code = "COORDENACAO_COMERCIAL",
                nome = "Coordenação Comercial",
                descricao = "Bazares, estoque, caixa e fechamento financeiro",
                roles = listOf("COMERCIAL", "COMERCIAL_CAIXA_LANCAR", "COMERCIAL_BAZAR_CADASTRAR"),
                permissoesAmigaveis = listOf(
                    "Criar e gerenciar bazares e estoque de artesanatos",
                    "Consultar caixa, lançar doações financeiras e gerir fiados",
                    "Realizar e estornar vendas"
                ),
                permissoesBloqueadas = listOf("Acessar auditoria ou gerenciar voluntárias"),
                usuariosCount = mockUsers.count { it.presetName == "Coordenação Comercial" }
            ),
            RolePreset(
                code = "CAIXA_PDV",
                nome = "Caixa / PDV",
                descricao = "Vendas online/offline e consulta de artesanatos",
                roles = listOf("COMERCIAL", "COMERCIAL_PDV_REALIZAR"),
                permissoesAmigaveis = listOf(
                    "Registrar vendas no PDV (online e offline)",
                    "Consultar catálogo de artesanatos",
                    "Visualizar eventos de bazar ativos"
                ),
                permissoesBloqueadas = listOf("Excluir vendas ou alterar lançamentos do caixa"),
                usuariosCount = mockUsers.count { it.presetName == "Caixa / PDV" }
            ),
            RolePreset(
                code = "VOLUNTARIA_ONG",
                nome = "Voluntária ONG",
                descricao = "Gestantes, doações e montagem/entrega de kits",
                roles = listOf("ONG", "ONG_KIT_MONTAR", "ONG_KIT_ENTREGAR"),
                permissoesAmigaveis = listOf(
                    "Cadastrar e atualizar estoque de doações",
                    "Cadastrar gestantes e acompanhar histórico",
                    "Montar e entregar kits enxoval"
                ),
                permissoesBloqueadas = listOf("Excluir cadastros da ONG ou acessar o Caixa"),
                usuariosCount = mockUsers.count { it.presetName == "Voluntária ONG" }
            )
        )
    }

    override suspend fun listAudit(
        modulo: String?,
        acao: String?,
        busca: String?,
        page: Int,
        size: Int
    ): PageResponse<AuditEntry> {
        delay(200)
        val filtered = mockAudit.filter { entry ->
            (modulo.isNullOrBlank() || modulo.equals("TODOS", ignoreCase = true) || entry.modulo.equals(modulo, ignoreCase = true)) &&
                (acao.isNullOrBlank() || acao.equals("TODOS", ignoreCase = true) || entry.acao.equals(acao, ignoreCase = true)) &&
                (busca.isNullOrBlank() || entry.titulo.contains(busca, ignoreCase = true) ||
                    entry.resumoDiff.contains(busca, ignoreCase = true) ||
                    entry.autorNome.contains(busca, ignoreCase = true))
        }
        return PageResponse(
            content = filtered,
            page = PageMetadata(size = size, number = page, totalElements = filtered.size.toLong(), totalPages = 1)
        )
    }
}
