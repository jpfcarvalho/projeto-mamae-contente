# Quality Improvement Plan — Design Spec

## Meta

- **Date:** 2026-07-24
- **Status:** Draft
- **Approach:** Sequential (Fase 1 → 2 → 3 → 4)

## Context

Monólito Modular (single Spring Boot deploy + Android app). Keycloak 26 OAuth2 ROPC.
Four independent areas needing improvement: auth/error handling, mobile UI consistency, backend code quality, and production deployment readiness.

---

## Fase 1 — Auth & Error Handling

### Objectives
1. Fix Keycloak realm inconsistency so `listUsers` works
2. Treat "Account is not fully set up" login error with a friendly message
3. Handle 401/403 globally on mobile with automatic redirect to login
4. Return proper JSON on 403 from backend

### Changes

**Backend**
- `application.yaml`: change `keycloak.admin.realm` from `master` to `mamae-contente`
- `GlobalExceptionHandler.java`: add `@ExceptionHandler(AccessDeniedException.class)` returning 403 JSON with same format as other errors
- `Git` to keep `application.yaml` changes tracked

**Mobile**
- `AuthService.kt`: detect `error_description` field from Keycloak; if it contains "Account is not fully set up" or similar, return a localized message ("Conta não configurada completamente. Verifique se o email foi confirmado ou contate o administrador.")
- `AuthManager.kt`: add `logoutFlow` as `SharedFlow<Unit>` emitted when `clearTokens()` is called
- `AuthInterceptor.kt`: on 401 after failed refresh (or on 403), emit `logoutFlow`
- `AppNavigation.kt`: observe `logoutFlow` via `LaunchedEffect` and navigate to `Screen.Login` route (clearing back stack)

**Keycloak README** (`keycloak/init/README.md`):
- Client `mamae-contente-backend`: created in **`mamae-contente`** realm (not master), Service Account ON, role `manage-users` from realm-management
- Client `mamae-contente-mobile`: Direct Access Grants ON (required for ROPC), Standard Flow OFF (no browser redirect)
- Realm roles: add all missing roles actually used in `@PreAuthorize` annotations:
  - `COMERCIAL_VENDA_VISUALIZAR`, `COMERCIAL_VENDA_AVULSA_REALIZAR`, `COMERCIAL_PDV_REALIZAR`, `COMERCIAL_BAZAR_VISUALIZAR`, `COMERCIAL_BAZAR_CADASTRAR`, `COMERCIAL_BAZAR_EXCLUIR`
- User creation: clear "Required User Actions" so login succeeds immediately

---

## Fase 2 — UI Module Standardization

### Objectives
Make Admin and ONG screens visually and structurally identical to the Comercial module.

### Reference Pattern (Comercial)
- `DefaultTopAppBar(title, navController)`
- `SearchBar` with 300ms debounce
- `PullToRefreshContainer` + `rememberPullToRefreshState`
- `Card` with `shapes.large`, `elevation = 2.dp`, `containerColor = surface`
- `FloatingActionButton` for "add"
- Lists: `PaddingValues(horizontal = 16.dp, vertical = 8.dp)`, `Arrangement.spacedBy(16.dp)`
- Forms: `DefaultTopAppBar` + `AppLogo` + `Card` wrapping `CustomTextField` + `PrimaryButton`
- `SnackbarHostState` for error/success feedback
- `navController` injected directly (not callbacks)
- `hiltViewModel()` called in composable, not in navigation
- `containerColor = MaterialTheme.colorScheme.background`
- Async images with `clip`, `ContentScale.Crop` on list cards (Admin no photo)

### Changes

**Navigation**
- `AdminNavigation.kt`: add `Scaffold` + `BottomNavBar` (items: Usuários, Permissões); extract `adminBottomNavItems`
- `OngNavigation.kt`: already has `Scaffold` + `BottomNavBar` but keep; migrate all composable calls to `navController` pattern
- `AppNavigation.kt`: change string literals `"comercial"`, `"admin"`, `"ong"` to `Screen.Comercial.route` etc.

**Screens — GestanteListScreen**
- Replace `ListItem`+`HorizontalDivider` with `Card`-based items
- Add `DefaultTopAppBar` + `SearchBar` + `PullToRefresh`
- Add `FloatingActionButton` for "Nova Gestante"
- Inject `navController`, use `hiltViewModel()`

**Screens — GestanteFormScreen**
- Add `DefaultTopAppBar` + `AppLogo` + `Card` wrapping fields
- Use `CustomTextField` instead of raw `OutlinedTextField`
- Use `PrimaryButton` for save
- Add `SnackbarHostState`

**Screens — KitListScreen**
- Card-based items with status color chip
- `DefaultTopAppBar` + `SearchBar` + `PullToRefresh` + FAB
- `navController` injection

**Screens — KitFormScreen**
- Card-based gestante selection
- `DefaultTopAppBar` + `SnackbarHost`

**Screens — KitDetailScreen**
- `DefaultTopAppBar` + `SnackbarHost`
- Standard buttons for "Adicionar Item" / "Entregar Kit"

**Screens — AdminUserListScreen**
- `DefaultTopAppBar` + `SearchBar` + `PullToRefresh` + FAB
- Card items (no photo, just name/email/status)
- No avatar/AsyncImage

**Screens — AdminUserFormScreen**
- `DefaultTopAppBar` + `AppLogo` + `Card` + `CustomTextField` + `PrimaryButton`

**Screens — AdminPermissionsScreen**
- `DefaultTopAppBar` + checkboxes grouped in Cards per role group

---

## Fase 3 — Backend Quality

### Objectives
Fix pagination, N+1 queries, code duplication, validation gaps, missing error handlers, and increase test coverage to >80%.

### Changes

**Pagination (high)**
- `ArtesanatoServiceImpl.listar(Pageable)` → `repository.findAll(pageable)`. Interface changes from `List<DTO>` to `Page<DTO>`. REST contract already returns `Page`, mobile already expects it — no breakage.
- `EventoBazarServiceImpl.listarTodos(Pageable)` → `repository.findAll(pageable)`. Same note.
- `ItemDoacaoServiceImpl.listarTodos(..., Pageable)` → `repository.findAll(spec, pageable)`. Same note.
- Remove all `PageImpl` usage from controllers.
- All other list endpoints to add `Pageable` (contract change — mobile API services must be updated):
  - `CaixaController.fiados()`, `CaixaController.extrato()`
  - `VendaQueryController.listarBazar()`, `listarAvulsas()`
  - `VendaController.listar()`
  - `DoacaoFinanceiraController.listar()`
  - `GestanteController.listarTodas()`
  - `KitController.listarTodos()`
- Mobile: update all API service interfaces (`GestanteApiService`, `KitApiService`, `VendaApiService`, `DoacaoFinanceiraApiService`, `CaixaApiService`) to accept `Pageable` parameters and return `Page<DTO>` wrapper. Update ViewModels to handle pagination state (current page, loading more, end of list).

**N+1 in KitServiceImpl**
- Replace `kitItemRepository.findByKitId(kit.getId())` in `toDTO()` loop with a single `kitItemRepository.findAllByKitIdIn(kitIds)` call before the mapping loop.
- Add method `findAllByKitIdIn(Collection<Long> ids)` to `KitItemRepository`.

**CaixaServiceImpl — redundant queries**
- `consolidado()`: replace `vendaRepository.findAll()` + `findByEventoIdIsNotNull()` + `findByEventoIdIsNull()` with a single `findAll()`, then partition the list in memory. Or add a single JPQL query with aggregation.

**Code duplication — VendaServiceImpl**
- Extract `processarItens(Venda venda, List<ItemVendaRequestDTO> itensDTO)` from both `realizarVenda()` and `realizarVendaAvulsa()`.

**Validation**
- `ArtesanatoController.salvar()`: add `@Valid` annotation to `@RequestBody ArtesanatoDTO`.

**403 JSON handler**
- `GlobalExceptionHandler`: add method `handleAccessDenied(AccessDeniedException ex)` returning 403 JSON.

**AdminUserService token refresh**
- `getKeycloak()`: recreate the `Keycloak` instance on every call (remove caching) since the underlying token pool handles reuse. Or add a scheduled eviction (e.g., clear cached instance every 5 minutes). Simpler approach: remove `synchronized` singleton caching and let Keycloak Admin Client's built-in token management handle it.

**Transactional consistency**
- Add `@Transactional(readOnly = true)` to `KitServiceImpl.listarTodos()`, `GestanteServiceImpl.listarTodas()`.

**Error message consistency**
- Standardize to `"X não encontrado com ID: " + id` format across all services.

**Logging**
- `ImageController.uploadImage()`: log `IOException` before returning 500.

**Tests (target >80% line AND branch coverage)**
- Fix `TestcontainersConfiguration` (currently 18 test errors). Ensure H2 in-memory or Testcontainers with Oracle works reliably.
- Add tests for:
  - `AdminUserService` + `AdminUserController` (mock Keycloak admin client)
  - `GestanteService` + `GestanteController`
  - `KitController` (use existing `KitServiceImplTest` as base)
  - `CaixaService` + `CaixaController`
  - `VendaService` + `VendaController` + `VendaAvulsaController` + `VendaQueryController`
  - `DoacaoFinanceiraService` + `DoacaoFinanceiraController`
  - `EventoBazarService` + `EventoBazarController`
  - `ImageController`
- Tests must be meaningful: verify business rules (stock reservation, status transitions), edge cases (duplicate, not found, invalid state), and security (`@PreAuthorize` annotation presence).
- Use `@WebMvcTest` for controller tests (mock services), `@DataJpaTest` for repository tests, `@SpringBootTest` for integration tests.

---

## Fase 4 — Production & Multi-Instance Readiness

### Objectives
Remove hardcoded values, enable horizontal scaling of backend, harden Keycloak for prod, secure secrets.

### Changes

**Nginx (`nginx/conf.d/default.conf`)**
- Add `upstream backend` block with multiple `server backend:8080` entries for load balancing.
- Add `limit_req_zone $binary_remote_addr zone=api:10m rate=30r/s` and `limit_req zone=api burst=50 nodelay;` in the location block.
- Keep existing proxy headers.

**Backend configuration**
- `application.yaml`: change `spring.security.oauth2.resourceserver.jwt.issuer-uri` from `http://localhost:8081` to `${KEYCLOAK_ISSUER_URI:http://localhost:8081}`.
- Change `keycloak.admin.server-url` from `http://localhost:8081` to `${KEYCLOAK_ADMIN_URL:http://localhost:8081}`.
- `application-prod.yaml`: add placeholders for all environment-specific values.

**Secrets management**
- `docker-compose.yml`: replace inline passwords with `${VAR_NAME}` references.
- Create `.env.example` with dummy values documenting all required variables.
- Variables to externalize: `ORACLE_PASSWORD`, `KEYCLOAK_ADMIN_PASSWORD`, `KC_DB_PASSWORD`, `KEYCLOAK_CLIENT_SECRET`, `CLOUDINARY_*`.

**Health checks**
- Add `spring-boot-starter-actuator` dependency (check if already present).
- Expose `/actuator/health` endpoint.
- Nginx can optionally use `proxy_next_upstream` with health checks.

**Keycloak hardening**
- `docker-compose.yml`: set `KC_HOSTNAME_STRICT: "true"` and `KC_HOSTNAME` via environment variable.
- Remove `start-dev` from production command (already correct in `docker-compose.yml`, only override uses it).

---

## Out of Scope (for this plan)
- Database indexes (user explicitly excluded)
- Keycloak clustering (user explicitly excluded)
- API documentation / OpenAPI
- Rate limiting at application level
- Caching layer (Redis, etc.)
- CI/CD pipeline
