package com.projeto.mamaecontente.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.screens.*
import com.projeto.mamaecontente.ui.viewmodel.ArtesanatoViewModel
import com.projeto.mamaecontente.ui.viewmodel.CaixaViewModel
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListViewModel
import com.projeto.mamaecontente.ui.viewmodel.DoacaoViewModel
import com.projeto.mamaecontente.ui.viewmodel.HomeViewModel
import com.projeto.mamaecontente.ui.viewmodel.VendaListaViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val startDestination = if (AuthManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            if (AuthManager.isLoggedIn()) {
                BottomNavBar(navController = navController)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = startDestination) {
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Home.route) {
                    val viewModel: HomeViewModel = hiltViewModel()
                    HomeScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.ArtesanatoListagem.route) {
                    val viewModel: ArtesanatoViewModel = hiltViewModel()
                    ArtesanatoListagemScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.ArtesanatoCadastro.route) {
                    val viewModel: ArtesanatoViewModel = hiltViewModel()
                    ArtesanatoCadastroScreen(navController = navController, viewModel = viewModel)
                }
                composable(
                    route = Screen.ArtesanatoEdicao.route + "/{artesanatoId}",
                    arguments = listOf(navArgument("artesanatoId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val viewModel: ArtesanatoViewModel = hiltViewModel()
                    val artesanatoId = backStackEntry.arguments?.getString("artesanatoId")?.toLongOrNull()
                    ArtesanatoCadastroScreen(
                        navController = navController,
                        artesanatoId = artesanatoId,
                        viewModel = viewModel
                    )
                }
                composable(Screen.BazarListagem.route) {
                    BazarListagemScreen(navController)
                }
                composable(Screen.BazarCadastro.route) {
                    BazarCadastroScreen(navController)
                }
                composable(
                    route = Screen.BazarEdicao.route + "/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val eventoId = backStackEntry.arguments?.getLong("eventoId")
                    BazarCadastroScreen(navController = navController, eventoId = eventoId)
                }
                composable(
                    route = Screen.VendaListagem.route + "/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val eventoId = backStackEntry.arguments?.getLong("eventoId") ?: return@composable
                    VendaListagemScreen(navController = navController, eventoId = eventoId)
                }
                composable(
                    route = Screen.VendaPDV.route + "/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val eventoId = backStackEntry.arguments?.getLong("eventoId") ?: return@composable
                    VendaPDVScreen(navController = navController, eventoId = eventoId)
                }
                composable(Screen.VendaAvulsa.route) {
                    VendaAvulsaScreen(navController = navController)
                }
                composable(
                    route = "${Screen.Caixa.route}?openDoacao={openDoacao}",
                    arguments = listOf(navArgument("openDoacao") {
                        type = NavType.BoolType
                        defaultValue = false
                    })
                ) { backStackEntry ->
                    val openDoacao = backStackEntry.arguments?.getBoolean("openDoacao") ?: false
                    val viewModel: CaixaViewModel = hiltViewModel()
                    CaixaDashboardScreen(
                        navController = navController,
                        viewModel = viewModel,
                        openDoacaoAutomatically = openDoacao
                    )
                }
                composable(Screen.Fiados.route) {
                    val viewModel: CaixaViewModel = hiltViewModel()
                    FiadoListScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.BazarVendas.route) {
                    val viewModel: VendaListaViewModel = hiltViewModel()
                    VendaListaScreen(navController = navController, tipo = "bazar", viewModel = viewModel)
                }
                composable(Screen.AvulsaVendas.route) {
                    val viewModel: VendaListaViewModel = hiltViewModel()
                    VendaListaScreen(navController = navController, tipo = "avulsa", viewModel = viewModel)
                }
                composable(Screen.DoacaoFinanceiraLista.route) {
                    val viewModel: DoacaoFinanceiraListViewModel = hiltViewModel()
                    DoacaoFinanceiraListScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.DoacaoListagem.route) {
                    val viewModel: DoacaoViewModel = hiltViewModel()
                    DoacaoListagemScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.DoacaoCadastro.route) {
                    val viewModel: DoacaoViewModel = hiltViewModel()
                    DoacaoCadastroScreen(navController = navController, viewModel = viewModel)
                }
                composable(
                    route = Screen.DoacaoEdicao.route + "/{doacaoId}",
                    arguments = listOf(navArgument("doacaoId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val viewModel: DoacaoViewModel = hiltViewModel()
                    val doacaoId = backStackEntry.arguments?.getLong("doacaoId")
                    DoacaoCadastroScreen(
                        navController = navController,
                        doacaoId = doacaoId,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
