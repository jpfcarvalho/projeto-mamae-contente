package com.projeto.mamaecontente.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.White

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val matchRoutes: Set<String> = emptySet()
)

val bottomNavItems = listOf(
    BottomNavItem(
        label = "Início",
        icon = Icons.Default.Home,
        route = Screen.Home.route,
        matchRoutes = setOf(Screen.VendasPendentes.route)
    ),
    BottomNavItem(
        label = "Estoque",
        icon = Icons.Default.Inventory2,
        route = Screen.ArtesanatoListagem.route,
        matchRoutes = setOf(Screen.ArtesanatoCadastro.route, Screen.ArtesanatoEdicao.route)
    ),
    BottomNavItem(
        label = "Vendas",
        icon = Icons.Default.ShoppingCart,
        route = Screen.BazarListagem.route,
        matchRoutes = setOf(
            Screen.BazarCadastro.route,
            Screen.BazarEdicao.route,
            Screen.VendaListagem.route,
            Screen.VendaPDV.route,
            Screen.VendaAvulsa.route
        )
    ),
    BottomNavItem(
        label = "Caixa",
        icon = Icons.Default.AccountBalance,
        route = Screen.Caixa.route,
        matchRoutes = setOf(
            Screen.Fiados.route,
            Screen.BazarVendas.route,
            Screen.AvulsaVendas.route,
            Screen.DoacaoFinanceiraLista.route
        )
    )
)

internal fun isBottomNavItemSelected(currentRoute: String?, item: BottomNavItem): Boolean {
    if (currentRoute.isNullOrBlank()) return false
    val baseRoute = currentRoute.substringBefore("?").substringBefore("/")
    return baseRoute == item.route || baseRoute in item.matchRoutes
}

@Composable
fun BottomNavBar(
    navController: NavController,
    items: List<BottomNavItem> = bottomNavItems,
    startRoute: String = Screen.Home.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = White,
        tonalElevation = 2.dp
    ) {
        items.forEach { item ->
            val selected = isBottomNavItemSelected(currentRoute, item)
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = selected,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrownPrimary,
                    selectedTextColor = BrownPrimary,
                    indicatorColor = PrimaryContainerWarm,
                    unselectedIconColor = TextMutedBrown,
                    unselectedTextColor = TextMutedBrown
                ),
                onClick = {
                    if (item.route == startRoute) {
                        navController.popBackStack(startRoute, inclusive = false, saveState = true)
                    } else {
                        navController.navigate(item.route) {
                            popUpTo(startRoute) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
