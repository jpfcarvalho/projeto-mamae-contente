package com.projeto.mamaecontente.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.components.BottomNavItem
import com.projeto.mamaecontente.ui.screens.ong.GestanteFormScreen
import com.projeto.mamaecontente.ui.screens.ong.GestanteListScreen
import com.projeto.mamaecontente.ui.screens.ong.KitDetailScreen
import com.projeto.mamaecontente.ui.screens.ong.KitFormScreen
import com.projeto.mamaecontente.ui.screens.ong.KitListScreen
import com.projeto.mamaecontente.ui.viewmodel.GestanteListViewModel
import com.projeto.mamaecontente.ui.viewmodel.KitListViewModel

val ongBottomNavItems = listOf(
    BottomNavItem(
        label = "Doações",
        icon = Icons.Default.Inventory2,
        route = Screen.DoacaoListagem.route,
        matchRoutes = setOf(Screen.DoacaoCadastro.route, Screen.DoacaoEdicao.route)
    ),
    BottomNavItem(
        label = "Gestantes",
        icon = Icons.Default.Favorite,
        route = Screen.GestanteList.route,
        matchRoutes = setOf(Screen.GestanteForm.route, Screen.GestanteEdicao.route)
    ),
    BottomNavItem(
        label = "Kits",
        icon = Icons.Default.CardGiftcard,
        route = Screen.KitList.route,
        matchRoutes = setOf(Screen.KitForm.route, Screen.KitDetail.route)
    )
)

@Composable
fun OngNavigation(
    onExit: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isAtModuleRoot = backStackEntry == null || navController.previousBackStackEntry == null

    BackHandler(enabled = isAtModuleRoot) {
        onExit()
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController, items = ongBottomNavItems, startRoute = ongBottomNavItems.first().route) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = ongBottomNavItems.first().route) {
                composable(Screen.DoacaoListagem.route) {
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel =
                        androidx.hilt.navigation.compose.hiltViewModel()
                    com.projeto.mamaecontente.ui.screens.DoacaoListagemScreen(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
                composable(Screen.DoacaoCadastro.route) {
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel = hiltViewModel()
                    com.projeto.mamaecontente.ui.screens.DoacaoCadastroScreen(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
                composable(
                    route = Screen.DoacaoEdicao.route + "/{doacaoId}",
                    arguments = listOf(navArgument("doacaoId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel = hiltViewModel()
                    val doacaoId = backStackEntry.arguments?.getLong("doacaoId")
                    com.projeto.mamaecontente.ui.screens.DoacaoCadastroScreen(
                        navController = navController,
                        doacaoId = doacaoId,
                        viewModel = viewModel
                    )
                }
                composable(Screen.GestanteList.route) {
                    val viewModel: GestanteListViewModel = hiltViewModel()
                    GestanteListScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.GestanteForm.route) {
                    GestanteFormScreen(navController = navController, gestanteId = null)
                }
                composable(
                    route = "${Screen.GestanteEdicao.route}/{gestanteId}",
                    arguments = listOf(navArgument("gestanteId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("gestanteId")
                    GestanteFormScreen(navController = navController, gestanteId = id)
                }
                composable(Screen.KitList.route) {
                    val viewModel: KitListViewModel = hiltViewModel()
                    KitListScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.KitForm.route) {
                    KitFormScreen(navController = navController)
                }
                composable(
                    route = "${Screen.KitDetail.route}/{kitId}",
                    arguments = listOf(navArgument("kitId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val kitId = backStackEntry.arguments?.getLong("kitId") ?: return@composable
                    KitDetailScreen(navController = navController, kitId = kitId)
                }
            }
        }
    }
}
