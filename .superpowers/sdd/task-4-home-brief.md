# Task 4: Restructure AppNavigation with bottom nav

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt`

Replace the entire `AppNavigation()` function to wrap the NavHost in a Scaffold with a BottomNavBar.

Current code (for reference):
```kotlin
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        // ... 15+ composable routes
    }
}
```

Replace with:
```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.viewmodel.HomeViewModel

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

**IMPORTANT:** Keep ALL existing composable routes exactly as they are. Only modify:
1. Add the `import` lines above (merge with existing imports)
2. Wrap the NavHost inside `Scaffold(bottomBar = { BottomNavBar(...) }) { innerPadding -> Box(Modifier.padding(innerPadding)) { ... } }`
3. Change `HomeScreen(navController)` to `val viewModel: HomeViewModel = hiltViewModel(); HomeScreen(navController = navController, viewModel = viewModel)`

Build: `cd mobile && ./gradlew :app:compileDevDebugKotlin` (from project root)

If build errors: fix imports (remove unused ones, add any missing ones).

Commit.

Work from: D:\MaeContente\git\projeto-mamae-contente

## Report
Write to: D:\MaeContente\git\projeto-mamae-contente\.superpowers\sdd\task-4-home-report.md

Report back with ONLY: Status, Commit SHA, Build result, Concerns, Report path
