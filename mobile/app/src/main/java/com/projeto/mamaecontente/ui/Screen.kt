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
    object DoacaoListagem : Screen("doacao_listagem")
    object DoacaoCadastro : Screen("doacao_cadastro")
    object DoacaoEdicao : Screen("doacao_edicao")
    object Caixa : Screen("caixa")
    object Fiados : Screen("fiados")
    object BazarVendas : Screen("bazar_vendas")
    object AvulsaVendas : Screen("avulsa_vendas")
    object DoacaoFinanceiraLista : Screen("doacao_financeira_lista")
}
