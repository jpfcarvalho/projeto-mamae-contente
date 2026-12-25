package com.projeto.mamaecontente.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.projeto.mamaecontente.ui.Screen

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

val bottomNavItems = listOf(
    BottomNavItem("Início", Icons.Default.Home, Screen.Home.route),
    BottomNavItem("Estoque", Icons.Default.Inventory2, Screen.ArtesanatoListagem.route),
    BottomNavItem("Vendas", Icons.Default.ShoppingCart, Screen.BazarListagem.route),
    BottomNavItem("Caixa", Icons.Default.AccountBalance, Screen.Caixa.route)
)

@Composable
fun BottomNavBar(navController: NavController, items: List<BottomNavItem> = bottomNavItems, startRoute: String = Screen.Home.route, onExit: (() -> Unit)? = null) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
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
        if (onExit != null) {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Apps, contentDescription = "Módulos") },
                label = { Text("Módulos") },
                selected = false,
                onClick = onExit
            )
        }
    }
}
