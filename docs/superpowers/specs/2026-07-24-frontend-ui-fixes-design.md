# Frontend UI Fixes — Design Spec

## Objective
Fix critical navigation crash, restore visual pattern consistency with Comercial module, and improve code quality across the mobile Android app.

## Phases

### Phase A — Critical
1. **AdminNavigation.kt** — Add `composable(Screen.AdminPermissionsList.route)` destination to prevent crash when tapping "Permissões" bottom nav tab.

### Phase B — Visual Pattern
2. **BazarListagemScreen** — Add SearchBar (300ms debounce) + PullToRefresh + FAB + Card items matching ArtesanatoListagemScreen pattern.
3. **DoacaoFinanceiraListScreen** — Add FAB for creating new donation + SearchBar + PullToRefresh.
4. **KitFormScreen** — Add `AppLogo` component (present in all other form screens).
5. **Delete buttons** — Add delete confirmation dialog to GestanteFormScreen (edit mode), AdminUserFormScreen (edit mode), KitDetailScreen.
6. **Extrato display** — Show extrato data in CaixaDashboardScreen (already loaded in CaixaViewModel).

### Phase C — Code Quality
7. **ViewModels** — Change initial state from `Loading` to `Idle`; add `Idle` sealed class where missing; expose StateFlow with `.asStateFlow()`; rename `BazarUiState.SuccessList` → `Success`.
8. **Unused imports** — Remove `CurrencyUtils` from VendaAvulsaScreen, VendaPDVScreen.
9. **Dead code** — Remove `resetState()` from ArtesanatoViewModel, BazarViewModel, DoacaoViewModel.
10. **Theme colors** — Replace hardcoded `Color(0xFF4CAF50)` with `MaterialTheme.colorScheme`; add `containerColor` to Scaffolds missing it.

## Non-goals
- No new screens or features beyond what's listed
- No backend changes
- No module selection screen changes (verify it works after login fix)
