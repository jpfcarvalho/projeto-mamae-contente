# Task 14: Mobile — Make dashboard cards clickable

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/CaixaDashboardScreen.kt`

**Steps:**
1. Replace the 3 `StatCard` calls with clickable Cards that navigate:
   - Bazar → `navController.navigate(Screen.BazarVendas.route)`
   - Vendas Avulsas → `navController.navigate(Screen.AvulsaVendas.route)`  
   - Doações → `navController.navigate(Screen.DoacaoFinanceiraLista.route)`

2. Remove the now-unused `private fun StatCard(...)` composable (keep TotalGeralCard, PaymentRow, DoacaoDialog)

3. The `clickable` import already exists. `import androidx.navigation.NavController` already exists.

**Reference:** The exact code to use is in the plan at `docs/superpowers/plans/2026-07-22-caixa-vendas-listas-delecao.md` "Task 14: Mobile — Make dashboard cards clickable" section (lines ~1195-1281)

4. Build: `./gradlew :app:compileDevDebugKotlin`
5. Commit

Work from: mobile directory
