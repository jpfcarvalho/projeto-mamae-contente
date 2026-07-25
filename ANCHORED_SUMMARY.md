# Projeto Mamãe Contente - Anchored Summary

## Objective
Full-stack web + mobile app for NGO management — bazar/event sales (PDV), donation tracking, gestational kit assembly/delivery, financial dashboard, admin user/role management.

## Architecture
- **Backend:** Java 17, Spring Boot 3 + Keycloak 25 (OAuth2/JWT), PostgreSQL 16, Nginx reverse proxy
- **Mobile:** Kotlin, Jetpack Compose, Hilt/Dagger, Retrofit, Direct Access Grants (ROPC) login

## Work State
### Completed
- **Fase 1 (Auth):** Keycloak integration, OAuth2 resource server, role-based access (`COMERCIAL`, `ONG`, `ADMIN`)
- **Fase 2 (UI):** 6 screens (Artesanato CRUD, Doacao, Bazar/Evento, Venda, Fiado, Caixa)
- **Fase 3 (Backend):** 5 controllers (Artesanato, Doacao, Bazar, Venda, Caixa/Fiado), 45+ endpoints
- **Fase 4 (Production):** Externalized env vars, Actuator health, `.env`/`.env.example`, Nginx rate limiting (30r/s), Keycloak `KC_HOSTNAME_STRICT`
- **Backend tests:** 86 tests, 0 failures
- **Code review:** Error messages with IDs (GestanteServiceImpl, KitServiceImpl), pagination on Gestante/Kit controllers, CaixaServiceTest assertion — all fixed
- **DI fix (mobile):** `AdminApiService`, `GestanteApiService`, `KitApiService` + their repositories added to `AppModule.kt`
- **Login rewrite (mobile):** `AuthService.kt` uses Direct Access Grants (ROPC), `LoginScreen.kt` rewritten with username/password fields, AppAuth dependency removed
- **API alignment (mobile):** `GestanteApiService.listarTodas()` and `KitApiService.listarTodos()` changed from `List<T>` to `PageResponse<T>`, fake services updated
- **Frontend UI Fixes (10 commits):**
  - A1: Added missing `admin_permissions_list` destination in `AdminNavigation.kt`; refactored `AdminUserListScreen` for reuse with `onUserClick` param
  - B1: Added SearchBar + PullToRefresh to `BazarListagemScreen`
  - B2: Added SearchBar + PullToRefresh + containerColor to `DoacaoFinanceiraListScreen`
  - B3: Added AppLogo to `KitFormScreen`
  - B4: Added delete buttons with confirmation dialogs to `GestanteFormScreen`, `AdminUserFormScreen`, `KitDetailScreen` (with corresponding ViewModel methods)
  - B5: Added extrato display section to `CaixaDashboardScreen`
  - C1: Standardized 9 ViewModels — added `Idle` state, `.asStateFlow()`, renamed `BazarUiState.SuccessList` → `Success`
  - C2: Removed unused `resetState()` from ArtesanatoViewModel, BazarViewModel, DoacaoViewModel; removed unused `CurrencyUtils` import
  - C3: Replaced hardcoded `Color(0xFF4CAF50)` with `MaterialTheme.colorScheme.primary`; added `containerColor` to FiadoListScreen, VendaListaScreen Scaffolds
- **Clean build:** `assembleDevDebug` BUILD SUCCESSFUL (all 10 phases verified)

### Next
- Final review of all changes
- Deploy or merge decisions

## Key Ports
- Backend API: `8080`
- Keycloak: `8081`
- PostgreSQL: `5432`
- Nginx: `80`/`443`
