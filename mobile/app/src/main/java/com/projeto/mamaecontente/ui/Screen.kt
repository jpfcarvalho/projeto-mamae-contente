package com.projeto.mamaecontente.ui

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object ArtesanatoListagem : Screen("artesanato_listagem")
    object ArtesanatoCadastro : Screen("artesanato_cadastro")
    object ArtesanatoEdicao : Screen("artesanato_edicao")
    object BazarListagem : Screen("bazar_listagem")
    object BazarCadastro : Screen("bazar_cadastro")
    object BazarEdicao : Screen("bazar_edicao")
    object VendaListagem : Screen("venda_listagem")
    object VendaPDV : Screen("venda_pdv")
    object VendaAvulsa : Screen("venda_avulsa")
    object VendasPendentes : Screen("vendas_pendentes")
    object DoacaoListagem : Screen("doacao_listagem")
    object DoacaoCadastro : Screen("doacao_cadastro")
    object DoacaoEdicao : Screen("doacao_edicao")
    object Caixa : Screen("caixa")
    object Fiados : Screen("fiados")
    object BazarVendas : Screen("bazar_vendas")
    object AvulsaVendas : Screen("avulsa_vendas")
    object DoacaoFinanceiraLista : Screen("doacao_financeira_lista")

    // Module routes
    object Comercial : Screen("comercial")
    object Admin : Screen("admin")
    object Ong : Screen("ong")
    object ModuleSelection : Screen("module_selection")

    // ONG routes
    object GestanteList : Screen("gestante_list")
    object GestanteForm : Screen("gestante_form")
    object GestanteEdicao : Screen("gestante_edicao")
    object KitList : Screen("kit_list")
    object KitForm : Screen("kit_form")
    object KitDetail : Screen("kit_detail")

    // Admin routes
    object AdminDashboard : Screen("admin_dashboard")
    object AdminUserList : Screen("admin_user_list")
    object AdminUserForm : Screen("admin_user_form")
    object AdminPermissions : Screen("admin_permissions")
    object AdminPermissionsList : Screen("admin_permissions_list")
    object AdminAudit : Screen("admin_audit")
}
