package com.projeto.mamaecontente.ui.components

import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.navigation.adminBottomNavItems
import com.projeto.mamaecontente.ui.navigation.ongBottomNavItems
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomNavBarTest {

    @Test
    fun `seleciona aba Caixa mesmo quando rota inclui query parameter openDoacao`() {
        val caixaItem = bottomNavItems.first { it.route == Screen.Caixa.route }
        val homeItem = bottomNavItems.first { it.route == Screen.Home.route }

        assertTrue(isBottomNavItemSelected("${Screen.Caixa.route}?openDoacao={openDoacao}", caixaItem))
        assertTrue(isBottomNavItemSelected("${Screen.Caixa.route}?openDoacao=true", caixaItem))
        assertTrue(isBottomNavItemSelected(Screen.Fiados.route, caixaItem))
        assertTrue(isBottomNavItemSelected(Screen.BazarVendas.route, caixaItem))
        assertTrue(isBottomNavItemSelected(Screen.DoacaoFinanceiraLista.route, caixaItem))
        assertFalse(isBottomNavItemSelected("${Screen.Caixa.route}?openDoacao={openDoacao}", homeItem))
    }

    @Test
    fun `seleciona aba correta em subtelas com path arguments no Comercial, ONG e Admin`() {
        val vendasItem = bottomNavItems.first { it.route == Screen.BazarListagem.route }
        val estoqueItem = bottomNavItems.first { it.route == Screen.ArtesanatoListagem.route }
        val kitsItem = ongBottomNavItems.first { it.route == Screen.KitList.route }
        val voluntariosItem = adminBottomNavItems.first { it.route == Screen.AdminUserList.route }
        val perfisItem = adminBottomNavItems.first { it.route == Screen.AdminPermissionsList.route }

        assertTrue(isBottomNavItemSelected("${Screen.VendaPDV.route}/{eventoId}", vendasItem))
        assertTrue(isBottomNavItemSelected("${Screen.ArtesanatoEdicao.route}/{artesanatoId}", estoqueItem))
        assertTrue(isBottomNavItemSelected("${Screen.KitDetail.route}/{kitId}", kitsItem))
        assertTrue(isBottomNavItemSelected(Screen.AdminUserForm.route, voluntariosItem))
        assertTrue(isBottomNavItemSelected("${Screen.AdminUserForm.route}/{userId}", voluntariosItem))
        assertTrue(isBottomNavItemSelected("${Screen.AdminPermissions.route}/{userId}", perfisItem))
        assertFalse(isBottomNavItemSelected(null, vendasItem))
    }
}
