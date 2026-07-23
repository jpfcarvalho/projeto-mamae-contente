# Home Screen Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign the Home screen from a vertical button list into a dashboard with quick actions, alerts, and summary, plus add a 4-tab bottom navigation bar.

**Architecture:** Add a bottom navigation bar wrapping the existing NavHost. Create a HomeViewModel that aggregates data from CaixaRepository and ArtesanatoRepository. Rewrite HomeScreen with a scrollable dashboard layout (quick action grid, alert cards, summary section).

**Tech Stack:** Jetpack Compose, Hilt, Navigation Compose, Material3

---
### Task 1: Create BottomNavBar component

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/BottomNavBar.kt`

**Interfaces:**
- Produces: `BottomNavBar(navController: NavController)` composable with 4 tabs

- [ ] **Step 1: Create BottomNavBar composable**

`BottomNavBar.kt`:
```kotlin
package com.projeto.mamaecontente.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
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
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/BottomNavBar.kt
git commit -m "feat: create BottomNavBar component"
```

---
### Task 2: Create HomeViewModel

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/HomeViewModel.kt`

**Interfaces:**
- Consumes: `CaixaRepository.getConsolidado()`, `CaixaRepository.getFiados()`, `ArtesanatoRepository.getArtesanatos()`
- Produces: `HomeViewModel` with `uiState: StateFlow<HomeUiState>`

- [ ] **Step 1: Create HomeViewModel**

```kotlin
package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.FiadoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(
        val consolidado: CaixaConsolidado,
        val fiados: List<FiadoItem>,
        val estoqueBaixoCount: Int
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val artesanatoRepository: ArtesanatoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun carregarDados() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            val consolidadoResult = caixaRepository.getConsolidado()
            val fiadosResult = caixaRepository.getFiados()
            val artesanatoResult = artesanatoRepository.getArtesanatos()

            consolidadoResult.onSuccess { consolidado ->
                val fiados = fiadosResult.getOrDefault(emptyList())
                val estoqueBaixo = artesanatoResult.getOrDefault(emptyList())
                    .count { it.quantidade < 3 }
                _uiState.value = HomeUiState.Success(consolidado, fiados, estoqueBaixo)
            }.onFailure { error ->
                _uiState.value = HomeUiState.Error(error.message ?: "Erro ao carregar dados")
            }
        }
    }
}
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/HomeViewModel.kt
git commit -m "feat: create HomeViewModel"
```

---
### Task 3: Rewrite HomeScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/HomeScreen.kt`

**Interfaces:**
- Consumes: `HomeViewModel`, `CaixaViewModel` (for doação dialog), `Screen` routes
- Produces: New dashboard layout HomeScreen

- [ ] **Step 1: Rewrite HomeScreen with dashboard layout**

Replace entire HomeScreen.kt content:

```kotlin
package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alert
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.viewmodel.HomeUiState
import com.projeto.mamaecontente.ui.viewmodel.HomeViewModel
import com.projeto.mamaecontente.util.FormatUtils

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.carregarDados()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold { padding ->
        when (val state = uiState) {
            is HomeUiState.Loading, is HomeUiState.Idle -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is HomeUiState.Success -> {
                val data = state
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppLogo(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(max = 60.dp)
                        )
                        Text(
                            "Bom dia!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Section: Quick Actions
                    Text(
                        "Ações Rápidas",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.ShoppingCart,
                            label = "Venda Rápida",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.VendaAvulsa.route) }
                        )
                        QuickActionCard(
                            icon = Icons.Default.VolunteerActivism,
                            label = "Nova Doação",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.Caixa.route) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.Storefront,
                            label = "Novo Bazar",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.BazarCadastro.route) }
                        )
                        QuickActionCard(
                            icon = Icons.Default.Inventory2,
                            label = "Novo Artesanato",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.ArtesanatoCadastro.route) }
                        )
                    }

                    // Section: Alerts
                    if (data.fiados.isNotEmpty() || data.estoqueBaixoCount > 0) {
                        Text(
                            "Alertas",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )

                        if (data.fiados.isNotEmpty()) {
                            val totalFiado = data.fiados.sumOf { it.valorOriginal }
                            AlertCard(
                                icon = Icons.Default.Alert,
                                title = "Fiados Pendentes",
                                message = "${data.fiados.size} fiado(s) — ${FormatUtils.formatarMoeda(totalFiado)}",
                                backgroundColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                actionLabel = "Ver Fiados",
                                onAction = { navController.navigate(Screen.Fiados.route) }
                            )
                        }

                        if (data.estoqueBaixoCount > 0) {
                            AlertCard(
                                icon = Icons.Default.Alert,
                                title = "Estoque Baixo",
                                message = "$data.estoqueBaixoCount itens com estoque crítico",
                                backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                actionLabel = "Ver Estoque",
                                onAction = { navController.navigate(Screen.ArtesanatoListagem.route) }
                            )
                        }
                    }

                    // Section: Summary
                    Text(
                        "Resumo",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryRow("Bazar", FormatUtils.formatarMoeda(data.consolidado.totalBazar))
                            SummaryRow("Vendas Avulsas", FormatUtils.formatarMoeda(data.consolidado.totalVendaAvulsa))
                            SummaryRow("Doações", FormatUtils.formatarMoeda(data.consolidado.totalDoacao))
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.fillMaxWidth().height(1.dp)
                                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                            )
                            Spacer(Modifier.height(4.dp))
                            SummaryRow(
                                "Total Geral",
                                FormatUtils.formatarMoeda(data.consolidado.totalGeral),
                                bold = true
                            )
                        }
                    }
                }
            }
            is HomeUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }


    // Note: "Nova Doação" quick action navigates to Caixa screen
    // where the DoacaoDialog is available. Future extraction of
    // DoacaoDialog as a shared component would allow inline use here.
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AlertCard(
    icon: ImageVector,
    title: String,
    message: String,
    backgroundColor: Color,
    contentColor: Color,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = contentColor,
                modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = contentColor, fontSize = 15.sp)
                Text(message, color = contentColor.copy(alpha = 0.8f), fontSize = 13.sp)
            }
            TextButton(onClick = onAction) {
                Text(actionLabel, color = contentColor)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(value, fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/HomeScreen.kt
git commit -m "feat: rewrite HomeScreen with dashboard layout"
```

---
### Task 4: Restructure AppNavigation — add bottom nav

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt`

- [ ] **Step 1: Add bottom nav bar wrapping the existing NavHost**

Replace `AppNavigation()` content:

```kotlin
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
                composable(Screen.Home.route) {
                    val viewModel: HomeViewModel = hiltViewModel()
                    HomeScreen(navController = navController, viewModel = viewModel)
                }
                // ... rest of existing composable routes unchanged
            }
        }
    }
}
```

Add imports:
```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.material3.Scaffold
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.viewmodel.HomeViewModel
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt
git commit -m "feat: add BottomNavBar to AppNavigation"
```

---
### Task 5: Final verification

- [ ] **Step 1: Full build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin
```

Expected: BUILD SUCCESSFUL, no errors.

- [ ] **Step 2: Verify bottom nav tabs navigate correctly**

By inspection of the code:
- BottomNavBar has 4 tabs routing to Home, ArtesanatoListagem, BazarListagem, Caixa
- Each tab uses popUpTo + saveState/restoreState for proper backstack management
- HomeScreen has quick actions, alerts, and summary sections
- Data reloads on resume via DisposableEffect
