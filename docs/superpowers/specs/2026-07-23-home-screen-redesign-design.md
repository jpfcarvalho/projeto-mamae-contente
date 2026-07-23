# Home Screen Redesign — Design Spec

## Overview

Redesign the Home screen from a simple vertical button list into a dashboard-style landing page with quick actions, alerts, and a daily summary. Add a bottom navigation bar (4 tabs) so the user can switch between major app sections without losing state.

## User Profile

- Primary: ONG manager (40+ years old, digitally familiar, uses smartphone)
- Secondary: Volunteers with role-based access (future auth)

## Architecture

### Bottom Navigation (4 tabs)

| Tab | Icon | Route(s) |
|-----|------|----------|
| **Início** | `Home` | `HomeScreen` (redesigned dashboard) |
| **Estoque** | `Inventory2` | `ArtesanatoListagem`, `ArtesanatoCadastro`, `ArtesanatoEdicao`, `DoacaoListagem`, `DoacaoCadastro`, `DoacaoEdicao` |
| **Vendas** | `ShoppingCart` | `BazarListagem`, `BazarCadastro`, `BazarEdicao`, `VendaAvulsa`, `VendaPDV` |
| **Caixa** | `AccountBalance` | `CaixaDashboard`, `Fiados`, `BazarVendas`, `AvulsaVendas`, `DoacaoFinanceiraLista` |

Each tab has its own navigation backstack (NavHost per tab or nested NavHost). Switching tabs preserves the state within each tab.

### Home Screen Layout (Início tab)

Three vertical blocks inside a scrollable Column:

#### Block 1: Header + Quick Actions

- **Top row:** AppLogo (left) + greeting text "Bom dia, [nome]!" (right). For now `nome` can be "Maria" or a hardcoded placeholder until auth is implemented.
- **Quick Actions Grid:** 2x2 card grid, each card is a clickable rounded card with icon + label:
  - **Venda Rápida** → navigates to `Screen.VendaAvulsa`
  - **Nova Doação** → opens doação dialog (reuse `DoacaoDialog` from `CaixaDashboardScreen`)
  - **Novo Bazar** → navigates to `Screen.BazarCadastro`
  - **Novo Artesanato** → navigates to `Screen.ArtesanatoCadastro`

#### Block 2: Alerts

Conditionally shown — only renders if there are active alerts. Each alert is a colored card with icon, message, and action button:

- **Fiados Pendentes:** Red-tinted card showing "X fiados pendentes — R$ Y total". Button "Ver Fiados" → navigates to `Screen.Fiados`.
- **Estoque Baixo:** Yellow/amber-tinted card showing "X itens com estoque crítico". Button "Ver Estoque" → navigates to `Screen.ArtesanatoListagem`.

Alert data comes from a new `HomeViewModel` that aggregates:
- `caixaRepository.getFiados()` → count + sum
- `artesanatoRepository.listar()` → filter where quantidade < threshold (e.g., 3)

#### Block 3: Summary

A single compact card showing totals from `CaixaConsolidado` (reuses existing `caixaRepository.getConsolidado()`):
- Total geral (bazar + avulso + doações)
- Fiados pendentes (count + total)

Future enhancement: date-filtered totals (today / this month) via new backend endpoints.

### HomeViewModel

New ViewModel (`HomeViewModel.kt`):

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val artesanatoRepository: ArtesanatoRepository
) : ViewModel() {
    // uiState: StateFlow<HomeUiState> with Idle/Loading/Success/Error
    // Success contains: consolidado (CaixaConsolidado), fiados (List<FiadoItem>), estoqueBaixoCount
    // fun carregarDados()
}
```

Reloads on resume (via `DisposableEffect` with `ON_RESUME`, same pattern as `CaixaDashboardScreen`).

Data sources:
- `caixaRepository.getConsolidado()` → total geral
- `caixaRepository.getFiados()` → fiados pendentes (count + total)
- `artesanatoRepository.getArtesanatos()` → filter local: `quantidade < 3`

### Bottom Navigation Component

New file: `BottomNavBar.kt` in `ui/components/`. A `NavigationBar` with 4 `NavigationBarItem`s. Currently all tabs are always accessible. Future auth can gate visibility.

### Navigation Restructure

`AppNavigation.kt` currently has a single `NavHost`. This needs to be restructured to:

```
Scaffold(bottomBar = { BottomNavBar(...) }) {
    // A single NavHost per tab, or
    // A wrapper that switches between 4 NavHosts
    // Simplest approach: one NavHost with the bottom nav managing route groups
}
```

Simplest implementation approach: one `NavHost` with bottom nav switching between 4 root composables, each of which is its own navigation graph.

## Files to Create

- `mobile/app/.../ui/viewmodel/HomeViewModel.kt`
- `mobile/app/.../ui/components/BottomNavBar.kt`

## Files to Modify

- `mobile/app/.../ui/screens/HomeScreen.kt` — full rewrite with dashboard layout
- `mobile/app/.../ui/AppNavigation.kt` — add bottom nav, restructure navigation
- `mobile/app/.../ui/Screen.kt` — no changes needed (all routes exist)

## Future Considerations

- Auth integration: `HomeViewModel` will receive user name; bottom nav tabs can be gated by role
- Pull-to-refresh on Home dashboard
- Real-time alert updates via WebSocket or polling
