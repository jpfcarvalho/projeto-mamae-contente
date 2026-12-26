package com.projeto.mamaecontente.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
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
import com.projeto.mamaecontente.ui.screens.admin.AdminAuditScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminDashboardScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminPermissionsListScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminPermissionsScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminUserFormScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminUserListScreen
import com.projeto.mamaecontente.ui.viewmodel.AdminAuditViewModel
import com.projeto.mamaecontente.ui.viewmodel.AdminDashboardViewModel
import com.projeto.mamaecontente.ui.viewmodel.AdminRolePresetsViewModel
import com.projeto.mamaecontente.ui.viewmodel.AdminUserListViewModel

val adminBottomNavItems = listOf(
    BottomNavItem("Resumo", Icons.Default.Dashboard, Screen.AdminDashboard.route),
    BottomNavItem(
        label = "Voluntários",
        icon = Icons.Default.People,
        route = Screen.AdminUserList.route,
        matchRoutes = setOf(Screen.AdminUserForm.route)
    ),
    BottomNavItem(
        label = "Perfis",
        icon = Icons.Default.Security,
        route = Screen.AdminPermissionsList.route,
        matchRoutes = setOf(Screen.AdminPermissions.route)
    ),
    BottomNavItem("Auditoria", Icons.Default.History, Screen.AdminAudit.route)
)

@Composable
fun AdminNavigation(onExit: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isAtModuleRoot = backStackEntry == null || navController.previousBackStackEntry == null

    BackHandler(enabled = isAtModuleRoot) {
        onExit()
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                navController = navController,
                items = adminBottomNavItems,
                startRoute = adminBottomNavItems.first().route
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = adminBottomNavItems.first().route) {
                composable(Screen.AdminDashboard.route) {
                    val viewModel: AdminDashboardViewModel = hiltViewModel()
                    AdminDashboardScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.AdminUserList.route) {
                    val viewModel: AdminUserListViewModel = hiltViewModel()
                    AdminUserListScreen(
                        navController = navController,
                        viewModel = viewModel,
                        onUserClick = { userId -> navController.navigate("${Screen.AdminUserForm.route}/$userId") }
                    )
                }
                composable(Screen.AdminPermissionsList.route) {
                    val viewModel: AdminRolePresetsViewModel = hiltViewModel()
                    AdminPermissionsListScreen(navController = navController, viewModel = viewModel)
                }
                composable(Screen.AdminAudit.route) {
                    val viewModel: AdminAuditViewModel = hiltViewModel()
                    AdminAuditScreen(navController = navController, viewModel = viewModel)
                }
                composable(
                    route = "${Screen.AdminUserForm.route}/{userId}",
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { entry ->
                    val userId = entry.arguments?.getString("userId")
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.AdminUserFormViewModel = hiltViewModel()
                    AdminUserFormScreen(navController = navController, userId = userId, viewModel = viewModel)
                }
                composable(Screen.AdminUserForm.route) {
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.AdminUserFormViewModel = hiltViewModel()
                    AdminUserFormScreen(navController = navController, userId = null, viewModel = viewModel)
                }
                composable(
                    route = "${Screen.AdminPermissions.route}/{userId}",
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { entry ->
                    val userId = entry.arguments?.getString("userId") ?: return@composable
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsViewModel = hiltViewModel()
                    AdminPermissionsScreen(navController = navController, userId = userId, viewModel = viewModel)
                }
            }
        }
    }
}
