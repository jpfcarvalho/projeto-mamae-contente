# Frontend UI Fixes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix critical navigation crash, restore visual pattern consistency, and improve code quality across the mobile app.

**Architecture:** 3 sequential phases — Critical fixes first, then visual pattern alignment, then code quality cleanup.

**Tech Stack:** Kotlin, Jetpack Compose, Hilt, Retrofit

## Global Constraints

- All screens must follow the Comercial module visual pattern (Scaffold with containerColor, SearchBar, PullToRefresh, FAB, Card items)
- No backend changes
- Build must pass after each task

---

### Task A1: Fix missing AdminPermissionsList destination in AdminNavigation

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AdminNavigation.kt`

- [ ] **Step 1: Read AdminNavigation.kt to find where to add the destination**

- [ ] **Step 2: Add composable destination for admin_permissions_list route**

After the existing `admin_user_form` composable, add:

```kotlin
        composable(Screen.AdminPermissionsList.route) {
            AdminPermissionsScreen(
                onBack = { navController.popBackStack() }
            )
        }
```

Also check if `AdminPermissionsScreen` exists and has the correct signature.

- [ ] **Step 3: Build to verify**

```bash
cd mobile && gradlew assembleDevDebug
```
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AdminNavigation.kt
git commit -m "fix: add missing admin_permissions_list destination to AdminNavigation"
```

---

### Task B1: Add SearchBar + PullToRefresh to BazarListagemScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/bazar/BazarListagemScreen.kt`

- [ ] **Step 1: Read current BazarListagemScreen to understand structure**

- [ ] **Step 2: Add SearchBar state and filtered list logic**

Add at the top of the composable:
```kotlin
    var searchQuery by remember { mutableStateOf("") }
    val filteredList = remember(artesanatos, searchQuery) {
        if (searchQuery.isBlank()) artesanatos
        else artesanatos.filter { it.nome?.contains(searchQuery, ignoreCase = true) == true }
    }
```

Add SearchBar between TopAppBar and LazyColumn:
```kotlin
        SearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
```

Wrap LazyColumn in PullToRefresh:
```kotlin
        PullToRefresh(
            isRefreshing = /* state */,
            onRefresh = { viewModel.getBazarEventos() },
            state = rememberPullToRefreshState()
        ) {
            LazyColumn(...) { ... }
        }
```

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**

---

### Task B2: Add FAB + SearchBar + PullToRefresh to DoacaoFinanceiraListScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/DoacaoFinanceiraListScreen.kt`

- [ ] **Step 1: Read current DoacaoFinanceiraListScreen**

- [ ] **Step 2: Add Scaffold with FAB, SearchBar, and PullToRefresh**

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**

---

### Task B3: Add AppLogo to KitFormScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/kit/KitFormScreen.kt`

- [ ] **Step 1: Read KitFormScreen**

- [ ] **Step 2: Add AppLogo component at the top (following GestanteFormScreen pattern)**

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**

---

### Task B4: Add delete buttons to GestanteFormScreen, AdminUserFormScreen, KitDetailScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/gestante/GestanteFormScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/kit/KitDetailScreen.kt`

- [ ] **Step 1: Read each screen and understand current structure**

- [ ] **Step 2: Add delete button with confirmation dialog to GestanteFormScreen (edit mode only)**

- [ ] **Step 3: Add delete button to AdminUserFormScreen (edit mode only)**

- [ ] **Step 4: Add delete button to KitDetailScreen**

- [ ] **Step 5: Build and verify**

- [ ] **Step 6: Commit**

---

### Task B5: Display extrato data in CaixaDashboardScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/caixa/CaixaDashboardScreen.kt`

- [ ] **Step 1: Read CaixaDashboardScreen and CaixaViewModel**

- [ ] **Step 2: Add extrato section to the dashboard**

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**

---

### Task C1: Standardize ViewModels (initial state, asStateFlow, sealed classes)

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/AdminUserListViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/AdminPermissionsViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/GestanteListViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/KitListViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/KitDetailViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/BazarViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/GestanteFormViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/KitCriarViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/AdminUserFormViewModel.kt`

- [ ] **Step 1: Change all ViewModels with `Loading` initial state to use `Idle` instead; add `Idle` to sealed class where missing**

- [ ] **Step 2: Add `.asStateFlow()` to all ViewModels that expose raw `_uiState`**

- [ ] **Step 3: Rename `BazarUiState.SuccessList` to `Success` and update all references**

- [ ] **Step 4: Build and verify**

- [ ] **Step 5: Commit**

---

### Task C2: Remove unused imports and dead code

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/venda/VendaAvulsaScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/venda/VendaPDVScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/ArtesanatoViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/BazarViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/DoacaoViewModel.kt`

- [ ] **Step 1: Remove `import com.projeto.mamaecontente.util.CurrencyUtils` from VendaAvulsaScreen.kt and VendaPDVScreen.kt**

- [ ] **Step 2: Remove `resetState()` function from ArtesanatoViewModel.kt, BazarViewModel.kt, DoacaoViewModel.kt**

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**

---

### Task C3: Fix theme colors and containerColor

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/bazar/BazarListagemScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/FiadoListScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/venda/VendaListagemScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/caixa/CaixaDashboardScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/DoacaoFinanceiraListScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/comercial/venda/VendaListaScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminPermissionsScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/ong/kit/KitDetailScreen.kt`

- [ ] **Step 1: Replace hardcoded `Color(0xFF4CAF50)` with `MaterialTheme.colorScheme.primary` or `MaterialTheme.colorScheme.tertiary` as appropriate**

- [ ] **Step 2: Add `containerColor = MaterialTheme.colorScheme.background` to Scaffolds missing it**

- [ ] **Step 3: Build and verify**

- [ ] **Step 4: Commit**
