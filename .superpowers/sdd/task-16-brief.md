# Task 16: Mobile — Register new routes in AppNavigation

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt`

**Steps:**
1. Add 3 new composable routes after the Fiados composable (line ~81):

```kotlin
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
```

2. Add imports:
```kotlin
import com.projeto.mamaecontente.ui.viewmodel.VendaListaViewModel
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListViewModel
```

3. Build: `./gradlew :app:compileDevDebugKotlin`
4. Commit

**IMPORTANT:** Check existing imports — screens are already imported via `import com.projeto.mamaecontente.ui.screens.*`. Only the ViewModel imports are needed.

Work from: mobile directory
