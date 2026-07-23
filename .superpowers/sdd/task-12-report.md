# Task 12 Report: Mobile — Create VendaListaScreen + extract shared VendaDetalheContent

## Status
✅ Complete

## Commits
- `3566b28` — task-12: extract VendaDetalheContent to shared component, create VendaListaScreen

## Changes

### Part A: Extract VendaDetalheContent to shared component
- **Created:** `mobile/.../ui/components/VendaDetalheContent.kt`
  - Copied from `FiadoListScreen.kt` with `private` removed, in `com.projeto.mamaecontente.ui.components` package
- **Modified:** `mobile/.../ui/screens/FiadoListScreen.kt`
  - Removed the `private fun VendaDetalheContent(venda: Venda)` block (lines 275-404)
  - Added `import com.projeto.mamaecontente.ui.components.VendaDetalheContent`

### Part B: Create VendaListaScreen
- **Created:** `mobile/.../ui/screens/VendaListaScreen.kt`
  - Main `VendaListaScreen` composable following the plan spec
  - `VendaTitulo` — clickable when `venda.id != null`, opens detail bottom sheet
  - `VendaInfo` — shows client name, `StatusPagamentoChip`, payment method, total
  - Uses shared `VendaDetalheContent` for the bottom sheet
  - Uses `StatusPagamentoChip` from `VendaListagemScreen.kt` (same package)

### Fixes applied vs plan code:
- Removed `Modifier.weight(1f)` (not importable as top-level; unused in parent Row with `SpaceBetween`)
- Removed `venda.valorPago` reference (field does not exist on `Venda` model)
- Added `.clickable(onClick = onClick)` to `VendaTitulo` (plan's unused `onClick` parameter was dead code)

## Build summary
- `./gradlew :app:compileDevDebugKotlin` — **BUILD SUCCESSFUL** (no warnings)

## Report path
`D:\MaeContente\git\projeto-mamae-contente\.superpowers\sdd\task-12-report.md`
