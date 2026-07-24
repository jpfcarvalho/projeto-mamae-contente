# Phase 2 — UI Module Standardization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Refactor all ONG and Admin screens to visually and structurally match the Comercial module pattern.

**Architecture:** Each screen uses `DefaultTopAppBar` + `SearchBar` + `PullToRefresh` + `Card`-based items + `FloatingActionButton`. Navigation uses `navController` injection (not callbacks). Rotas usam `Screen` sealed class.

**Tech Stack:** Jetpack Compose, Material 3, Navigation Compose, Hilt, Coil

## Global Constraints

- All screens must use `navController` parameter (not callbacks like `onAdd`, `onEdit`)
- ViewModels injected via `hiltViewModel()` in composable, not in navigation
- Lists: `Card` with `shapes.large`, `elevation = 2.dp`, `containerColor = surface`
- Lists: `PaddingValues(horizontal = 16.dp, vertical = 8.dp)`, `Arrangement.spacedBy(16.dp)`
- Forms: `DefaultTopAppBar` + `AppLogo` + `Card` wrapping fields + `CustomTextField` + `PrimaryButton`
- Shared components: `DefaultTopAppBar`, `SearchBar`, `CustomTextField`, `PrimaryButton`, `AppLogo`, `BottomNavBar`
- Admin screens have NO photo/image (no AsyncImage)

---

### Task 1: Refactor AdminNavigation to match Comercial pattern

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AdminNavigation.kt`
- Test: N/A (compile check)

**Interfaces:**
- Consumes: `BottomNavItem`, `BottomNavBar`
- Produces: AdminNavigation with Scaffold + BottomNavBar + navController injection

- [ ] **Step 1: Add adminBottomNavItems and Scaffold**

Replace `AdminNavigation.kt` entirely:

```kotlin
package com.projeto.mamaecontente.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.components.BottomNavItem
import com.projeto.mamaecontente.ui.screens.admin.AdminPermissionsScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminUserFormScreen
import com.projeto.mamaecontente.ui.screens.admin.AdminUserListScreen

val adminBottomNavItems = listOf(
    BottomNavItem("Usuários", Icons.Default.People, Screen.AdminUserList.route),
    BottomNavItem("Permissões", Icons.Default.Security, Screen.AdminPermissionsList.route)
)

@Composable
fun AdminNavigation(onExit: () -> Unit) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController, items = adminBottomNavItems, startRoute = adminBottomNavItems.first().route) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = adminBottomNavItems.first().route) {
                composable(Screen.AdminUserList.route) {
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.AdminUserListViewModel = hiltViewModel()
                    AdminUserListScreen(navController = navController, viewModel = viewModel)
                }
                composable(
                    route = "${Screen.AdminUserForm.route}/{userId}",
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getString("userId")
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
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
                    val viewModel: com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsViewModel = hiltViewModel()
                    AdminPermissionsScreen(navController = navController, userId = userId, viewModel = viewModel)
                }
            }
        }
    }
}
```

Note: `Screen.AdminPermissionsList` is a new route. Add to `Screen.kt` sealed class.

- [ ] **Step 2: Add AdminPermissionsList route to Screen.kt**

In `Screen.kt` sealed class, add:
```kotlin
object AdminPermissionsList : Screen("admin_permissions_list")
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AdminNavigation.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt
git commit -m "refactor: AdminNavigation uses Scaffold + BottomNavBar + navController injection"
```

---

### Task 2: Refactor AppNavigation to use Screen sealed class for module routes

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt`
- Test: N/A (compile check)

**Interfaces:**
- Consumes: `Screen.Comercial`, `Screen.Admin`, `Screen.Ong` routes
- Produces: no more string literals for module navigation

- [ ] **Step 1: Add module routes to Screen.kt**

```kotlin
object Comercial : Screen("comercial")
object Admin : Screen("admin")
object Ong : Screen("ong")
```

- [ ] **Step 2: Update AppNavigation.kt**

Replace string literals with Screen references:
```kotlin
composable(Screen.Comercial.route) { ... }
composable(Screen.Admin.route) { ... }
composable(Screen.Ong.route) { ... }
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt
git commit -m "refactor: use Screen sealed class for module routes"
```

---

### Task 3: Refactor GestanteListScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/GestanteListScreen.kt`
- Test: N/A (compile check)

**Interfaces:**
- Consumes: `DefaultTopAppBar`, `SearchBar`, `PullToRefresh`, `Card`, `FloatingActionButton`
- Produces: screen matching ArtesanatoListagemScreen pattern

- [ ] **Step 1: Rewrite GestanteListScreen**

Replace entire file with Comercial-pattern version:
- `DefaultTopAppBar(title = "Gestantes", navController)`
- `SearchBar` with 300ms debounce
- `PullToRefreshContainer`
- `FloatingActionButton` for "Nova Gestante"
- `Card`-based items showing name and data prevista parto
- Inject `navController: NavController` and `viewModel: GestanteListViewModel = hiltViewModel()`

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/GestanteListScreen.kt
git commit -m "refactor: GestanteListScreen matches Comercial pattern"
```

---

### Task 4: Refactor GestanteFormScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/GestanteFormScreen.kt`
- Test: N/A (compile check)

**Interfaces:**
- Consumes: `DefaultTopAppBar`, `AppLogo`, `Card`, `CustomTextField`, `PrimaryButton`
- Produces: form matching ArtesanatoCadastroScreen pattern

- [ ] **Step 1: Rewrite GestanteFormScreen**

Replace entire file with Comercial-pattern version:
- `DefaultTopAppBar(title = "Nova Gestante" / "Editar Gestante", navController)`
- `AppLogo`
- `Card` wrapping `CustomTextField` fields
- `PrimaryButton` for save
- `SnackbarHostState`
- Inject `navController: NavController`, `gestanteId: Long?`, `viewModel: GestanteFormViewModel`

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/GestanteFormScreen.kt
git commit -m "refactor: GestanteFormScreen matches Comercial pattern"
```

---

### Task 5: Refactor KitListScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitListScreen.kt`
- Test: N/A (compile check)

**Interfaces:**
- Consumes: `DefaultTopAppBar`, `SearchBar`, `PullToRefresh`, `Card`, `FloatingActionButton`
- Produces: screen matching DoacaoListagemScreen pattern

- [ ] **Step 1: Rewrite KitListScreen**

Replace with Comercial-pattern version:
- `DefaultTopAppBar(title = "Kits", navController)`
- `SearchBar` + `PullToRefresh` + FAB
- `Card`-based items showing gestante name, items count, status chip
- Inject `navController` and `viewModel`

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitListScreen.kt
git commit -m "refactor: KitListScreen matches Comercial pattern"
```

---

### Task 6: Refactor KitFormScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitFormScreen.kt`
- Test: N/A (compile check)

- [ ] **Step 1: Rewrite KitFormScreen**

Replace with Comercial-pattern version:
- `DefaultTopAppBar(title = "Novo Kit", navController)`
- `SearchBar` to filter gestantes
- `Card`-based gestante selection list
- `SnackbarHostState` for errors
- `LinearProgressIndicator` during save
- Inject `navController` and viewModels

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitFormScreen.kt
git commit -m "refactor: KitFormScreen matches Comercial pattern"
```

---

### Task 7: Refactor KitDetailScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitDetailScreen.kt`
- Test: N/A (compile check)

- [ ] **Step 1: Rewrite KitDetailScreen**

Replace with Comercial-pattern version:
- `DefaultTopAppBar(title = "Kit", navController)`
- `SnackbarHostState` for errors
- Standard buttons (`PrimaryButton`, `OutlinedButton`) for actions
- `Card` for kit info section
- Inject `navController` and `viewModel`

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/KitDetailScreen.kt
git commit -m "refactor: KitDetailScreen matches Comercial pattern"
```

---

### Task 8: Refactor OngNavigation to use navController pattern

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/OngNavigation.kt`
- Test: N/A (compile check)

- [ ] **Step 1: Update all composable calls to pass navController**

Replace callback-style calls with `navController` injection:
```kotlin
composable(Screen.GestanteList.route) {
    val viewModel: GestanteListViewModel = hiltViewModel()
    GestanteListScreen(navController = navController, viewModel = viewModel)
}
```
Same for all other routes.

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/OngNavigation.kt
git commit -m "refactor: OngNavigation uses navController injection"
```

---

### Task 9: Refactor Admin screens (list, form, permissions)

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserListScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminPermissionsScreen.kt`
- Test: N/A (compile check)

- [ ] **Step 1: Rewrite AdminUserListScreen**

- `DefaultTopAppBar(title = "Voluntários", navController)` + SearchBar + PullToRefresh + FAB
- Card items (name, email, Ativo/Inativo chip, no photo)
- Inject `navController` and `viewModel`

- [ ] **Step 2: Rewrite AdminUserFormScreen**

- `DefaultTopAppBar` + `AppLogo` + `Card` + `CustomTextField` + `PrimaryButton`
- Gerenciar Permissões button
- Inject `navController` and `viewModel`

- [ ] **Step 3: Rewrite AdminPermissionsScreen**

- `DefaultTopAppBar` + role groups in Cards with checkboxes
- Save button at bottom
- Inject `navController` and `viewModel`

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/
git commit -m "refactor: Admin screens match Comercial pattern"
```

---

### Task 10: Verify compilation

- [ ] **Step 1: Compile mobile project**

```bash
cd mobile && ./gradlew compileDevDebugKotlin
```
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Fix any compilation errors**

If errors, navigate to each reported file and fix imports/parameters.

- [ ] **Step 3: Commit any fixes**

```bash
git commit -m "fix: compilation errors after UI standardization"
```
