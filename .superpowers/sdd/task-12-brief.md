# Task 12: Mobile — Create VendaListaScreen + extract shared VendaDetalheContent

**Scope:** Extract VendaDetalheContent private composable from FiadoListScreen into a shared component file, then create VendaListaScreen that uses it.

**Files to Create:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/VendaDetalheContent.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/VendaListaScreen.kt`

**Files to Modify:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/FiadoListScreen.kt` (remove private VendaDetalheContent, add import)

### Part A: Extract VendaDetalheContent shared component

1. Create `ui/components/VendaDetalheContent.kt`
2. Copy the `private fun VendaDetalheContent(venda: Venda)` from FiadoListScreen.kt (lines ~275-404) into this new file, removing `private` modifier
3. Package: `com.projeto.mamaecontente.ui.components`
4. All needed imports already exist in FiadoListScreen.kt for this content - use the same imports in the new file

### Part B: Update FiadoListScreen

1. Remove the `private fun VendaDetalheContent(venda: Venda)` block (lines 275-404)
2. Remove any imports that become unused (only if build fails from unused imports)
3. Add import: `import com.projeto.mamaecontente.ui.components.VendaDetalheContent`

### Part C: Create VendaListaScreen

Create `ui/screens/VendaListaScreen.kt` following the plan code at `docs/superpowers/plans/2026-07-22-caixa-vendas-listas-delecao.md` "Task 12: Mobile — Create VendaListaScreen" (lines ~709-917).

Changes from the plan:
- `VendaDetalheContent(venda = venda)` in ModalBottomSheet now works via `import com.projeto.mamaecontente.ui.components.VendaDetalheContent`
- `StatusPagamentoChip` import: `import com.projeto.mamaecontente.ui.screens.StatusPagamentoChip`
- Keep all existing imports in the plan's code

### Build & Commit

5. Build: `./gradlew :app:compileDevDebugKotlin`
6. Commit all changed/new files together

Work from: mobile directory
