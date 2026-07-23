# Task 13: Mobile — Create DoacaoFinanceiraListScreen

**Files to Create:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/DoacaoFinanceiraListScreen.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/DoacaoFinanceiraListViewModel.kt`

**IMPORTANT CONTEXT:**
- DoacaoFinanceiraRepository already has `listar()` and `deletar(id)` — added in Task 8
- DoacaoFinanceiraApiService already has `deletar(id)` — added in Task 8
- FormatUtils.formatarDataISO is available
- `Icons.Default.VolunteerActivism` exists for empty state

**Steps:**
1. Create DoacaoFinanceiraListViewModel.kt as specified in the plan (Task 13, lines ~1108-1153)
2. Create DoacaoFinanceiraListScreen.kt as specified in the plan (Task 13, lines ~941-1101)
3. Build: `./gradlew :app:compileDevDebugKotlin`
4. Commit

Work from: mobile directory

Full code in: `docs/superpowers/plans/2026-07-22-caixa-vendas-listas-delecao.md` at "Task 13: Mobile — Create DoacaoFinanceiraListScreen" section
