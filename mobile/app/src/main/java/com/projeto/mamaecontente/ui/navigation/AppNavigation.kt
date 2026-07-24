package com.projeto.mamaecontente.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.collectLatest
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.screens.LoginScreen
import com.projeto.mamaecontente.ui.screens.moduleselection.ModuleSelectionScreen

@Composable
fun AppNavigation() {
    val rootNavController = rememberNavController()
    val startDestination = if (AuthManager.isLoggedIn()) Screen.ModuleSelection.route else Screen.Login.route

    LaunchedEffect(Unit) {
        AuthManager.logoutFlow.collectLatest {
            rootNavController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = rootNavController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    rootNavController.navigate(Screen.ModuleSelection.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.ModuleSelection.route) {
            ModuleSelectionScreen(
                onNavigateToModule = { module ->
                    rootNavController.navigate(module)
                },
                onLogout = {
                    AuthManager.clearTokens()
                    AuthManager.emitLogout()
                }
            )
        }
        composable("comercial") {
            ComercialNavigation(
                onExit = { rootNavController.popBackStack() }
            )
        }
        composable("admin") {
            AdminNavigation(
                onExit = { rootNavController.popBackStack() }
            )
        }
        composable("ong") {
            OngNavigation(
                onExit = { rootNavController.popBackStack() }
            )
        }
    }
}
