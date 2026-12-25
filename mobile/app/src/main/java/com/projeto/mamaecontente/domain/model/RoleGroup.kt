package com.projeto.mamaecontente.domain.model

data class RoleGroup(
    val group: String,
    val groupDescription: String,
    val roles: List<RoleInfo>
)

data class RoleInfo(
    val key: String,
    val displayName: String
)

val allRoleGroups = listOf(
    RoleGroup("Comercial", "Acesso ao módulo Comercial", listOf(
        RoleInfo("COMERCIAL", "Acesso ao módulo Comercial"),
        RoleInfo("COMERCIAL_VENDA_EXCLUIR", "Excluir vendas"),
        RoleInfo("COMERCIAL_CAIXA_VISUALIZAR", "Visualizar caixa"),
        RoleInfo("COMERCIAL_CAIXA_LANCAR", "Lançar no caixa"),
        RoleInfo("COMERCIAL_FIADO_CADASTRAR", "Cadastrar fiado"),
        RoleInfo("COMERCIAL_ARTESANATO_VISUALIZAR", "Visualizar artesanato"),
        RoleInfo("COMERCIAL_ARTESANATO_CADASTRAR", "Cadastrar artesanato"),
        RoleInfo("COMERCIAL_ARTESANATO_EXCLUIR", "Excluir artesanato"),
        RoleInfo("COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR", "Excluir doação financeira"),
        RoleInfo("COMERCIAL_BAZAR_VISUALIZAR", "Visualizar bazar"),
        RoleInfo("COMERCIAL_BAZAR_CADASTRAR", "Cadastrar bazar"),
        RoleInfo("COMERCIAL_BAZAR_EXCLUIR", "Excluir bazar"),
        RoleInfo("COMERCIAL_PDV_REALIZAR", "Realizar PDV"),
        RoleInfo("COMERCIAL_VENDA_AVULSA_REALIZAR", "Realizar venda avulsa"),
        RoleInfo("COMERCIAL_VENDA_VISUALIZAR", "Visualizar vendas")
    )),
    RoleGroup("ONG", "Acesso ao módulo ONG", listOf(
        RoleInfo("ONG", "Acesso ao módulo ONG"),
        RoleInfo("ONG_ITEMDOACAO_CADASTRAR", "Cadastrar item de doação"),
        RoleInfo("ONG_ITEMDOACAO_EXCLUIR", "Excluir item de doação"),
        RoleInfo("ONG_GESTANTE_CADASTRAR", "Cadastrar gestante"),
        RoleInfo("ONG_GESTANTE_EXCLUIR", "Excluir gestante"),
        RoleInfo("ONG_KIT_MONTAR", "Montar kit"),
        RoleInfo("ONG_KIT_ENTREGAR", "Entregar kit")
    )),
    RoleGroup("Administração", "Acesso ao módulo Administração", listOf(
        RoleInfo("ADMIN", "Acesso total ao sistema")
    ))
)
