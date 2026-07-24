# Phase 1 — Auth & Error Handling Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix Keycloak realm configuration, handle 401/403 globally on mobile, and return proper JSON on auth errors.

**Architecture:** Backend: Spring Security OAuth2 + GlobalExceptionHandler. Mobile: AuthInterceptor emits logout flow; AppNavigation observes and redirects.

**Tech Stack:** Spring Boot 3, Keycloak 26, Android Jetpack Compose, OkHttp Interceptor

## Global Constraints

- `keycloak.admin.realm` must be `mamae-contente` (not `master`)
- Client `mamae-contente-backend` must exist in realm `mamae-contente` with Service Account + role `manage-users`
- Client `mamae-contente-mobile` must have Direct Access Grants ON
- `AuthManager.logoutFlow` must use `SharedFlow<Unit>` (not StateFlow)
- `GlobalExceptionHandler` must return same JSON format as existing handlers

---

### Task 1: Fix Keycloak realm in backend config

**Files:**
- Modify: `backend/src/main/resources/application.yaml`
- Test: N/A (config change)

**Interfaces:**
- Consumes: nothing
- Produces: AdminUserService now authenticates against `mamae-contente` realm instead of `master`

- [ ] **Step 1: Change realm from master to mamae-contente**

In `application.yaml` line 24, change:
```yaml
    realm: master
```
to:
```yaml
    realm: mamae-contente
```

- [ ] **Step 2: Commit**

```bash
git add backend/src/main/resources/application.yaml
git commit -m "fix: change keycloak admin realm from master to mamae-contente"
```

---

### Task 2: Add AccessDeniedException handler to GlobalExceptionHandler

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/exception/GlobalExceptionHandler.java`
- Test: (implicit - covered by integration tests later)

**Interfaces:**
- Consumes: nothing
- Produces: 403 errors now return JSON in same format as 404/400

- [ ] **Step 1: Add import and handler method**

Add after the existing `@ExceptionHandler(Exception.class)` block:

```java
import org.springframework.security.access.AccessDeniedException;

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "Acesso negado: " + ex.getMessage());
    }
```

- [ ] **Step 2: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/exception/GlobalExceptionHandler.java
git commit -m "fix: add AccessDeniedException handler returning JSON 403"
```

---

### Task 3: Add logoutFlow to AuthManager

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt`
- Test: N/A (verified by Task 5 integration)

**Interfaces:**
- Consumes: nothing
- Produces: `AuthManager.logoutFlow: SharedFlow<Unit>` emitted when `clearTokens()` is called

- [ ] **Step 1: Add import and SharedFlow to AuthManager**

Add near the top of the file, after existing fields:

```kotlin
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

val logoutFlow: SharedFlow<Unit> get() = _logoutFlow
private val _logoutFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
```

- [ ] **Step 2: Emit on clearTokens()**

Inside `clearTokens()`, add at the end (after clearing all preferences):

```kotlin
_logoutFlow.tryEmit(Unit)
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt
git commit -m "feat: add logoutFlow SharedFlow to AuthManager"
```

---

### Task 4: Emit logoutFlow on 401/403 in AuthInterceptor

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt`
- Test: N/A (verified by Task 5 integration)

**Interfaces:**
- Consumes: `AuthManager.logoutFlow`
- Produces: 401 (after failed refresh) and 403 trigger `logoutFlow`

- [ ] **Step 1: Add logout emission after clearTokens on failed refresh**

In `AuthInterceptor.kt`, after `AuthManager.clearTokens()` on refresh failure (line ~34), add:

```kotlin
AuthManager._logoutFlow.tryEmit(Unit)
```

Wait — `_logoutFlow` is private. Instead, expose a method. Add to `AuthManager.kt`:

```kotlin
fun emitLogout() {
    _logoutFlow.tryEmit(Unit)
}
```

Then in `AuthInterceptor.kt`, replace `AuthManager.clearTokens()` with:

```kotlin
AuthManager.clearTokens()
AuthManager.emitLogout()
```

- [ ] **Step 2: Also handle 403 in the interceptor**

In `AuthInterceptor.kt`, change the condition on line 23 from:

```kotlin
if (response.code == 401) {
```
to:

```kotlin
if (response.code == 401 || response.code == 403) {
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt
git commit -m "feat: emit logoutFlow on 401/403 in AuthInterceptor"
```

---

### Task 5: Observe logoutFlow in AppNavigation and redirect to Login

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt`
- Test: N/A (manual verification)

**Interfaces:**
- Consumes: `AuthManager.logoutFlow`
- Produces: user redirected to LoginScreen when `logoutFlow` emits

- [ ] **Step 1: Add LaunchedEffect to observe logoutFlow**

In `AppNavigation.kt`, add before the `NavHost` block:

```kotlin
import kotlinx.coroutines.flow.collectLatest
import com.projeto.mamaecontente.auth.AuthManager

val scope = rememberCoroutineScope()

LaunchedEffect(Unit) {
    AuthManager.logoutFlow.collectLatest {
        rootNavController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt
git commit -m "feat: redirect to Login on logoutFlow emission"
```

---

### Task 6: Treat "Account is not fully set up" in AuthService

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthService.kt`
- Test: N/A (manual verification)

**Interfaces:**
- Consumes: Keycloak `error_description` from token endpoint
- Produces: user sees friendly Portuguese message instead of raw Keycloak error

- [ ] **Step 1: Add error message mapping**

In `AuthService.kt`, after line 43 where `msg` is extracted, add a mapping:

```kotlin
val msg = try {
    val raw = JSONObject(errorBody).optString("error_description", errorBody)
    when {
        raw.contains("Account is not fully set up", ignoreCase = true) ->
            "Conta não configurada completamente. Verifique se o email foi confirmado ou contate o administrador."
        raw.contains("Invalid user or credentials", ignoreCase = true) ||
        raw.contains("Invalid user or password", ignoreCase = true) ->
            "Usuário ou senha inválidos."
        else -> raw
    }
} catch (_: Exception) { errorBody }
```

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthService.kt
git commit -m "feat: add friendly error messages for login failures"
```

---

### Task 7: Update Keycloak README

**Files:**
- Modify: `keycloak/init/README.md`
- Test: N/A (documentation)

**Interfaces:**
- Consumes: nothing
- Produces: accurate bootstrap instructions

- [ ] **Step 1: Rewrite README with correct steps**

Replace the entire file with:

```markdown
# Bootstrap do Keycloak

Após iniciar os containers com `docker-compose up -d`:

1. Acesse http://localhost:8081
2. Login com admin / admin123
3. Crie o realm **mamae-contente**

4. Crie o client **mamae-contente-backend** (admin API):
   - Client ID: mamae-contente-backend
   - Client authentication: ON
   - Service accounts roles: ON
   - Standard flow: ON (default)
   - Vá em "Service Account Roles" → "Assign Role"
   - Selecione o realm **mamae-contente** (não master)
   - Atribua a role **manage-users** do realm-management
   - Anote o Client Secret gerado para usar como `KEYCLOAK_CLIENT_SECRET`

5. Crie o client **mamae-contente-mobile** (app):
   - Client ID: mamae-contente-mobile
   - Client authentication: OFF (public)
   - Standard flow: OFF (desabilitado)
   - **Direct Access Grants: ON** (necessário para login com senha)

6. Na aba "Realm Roles", crie as seguintes roles:

   **Módulo Comercial:**
   - `COMERCIAL`
   - `COMERCIAL_VENDA_EXCLUIR`
   - `COMERCIAL_CAIXA_VISUALIZAR`
   - `COMERCIAL_CAIXA_LANCAR`
   - `COMERCIAL_FIADO_CADASTRAR`
   - `COMERCIAL_ARTESANATO_VISUALIZAR`
   - `COMERCIAL_ARTESANATO_CADASTRAR`
   - `COMERCIAL_ARTESANATO_EXCLUIR`
   - `COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR`
   - `COMERCIAL_BAZAR_VISUALIZAR`
   - `COMERCIAL_BAZAR_CADASTRAR`
   - `COMERCIAL_BAZAR_EXCLUIR`
   - `COMERCIAL_PDV_REALIZAR`
   - `COMERCIAL_VENDA_AVULSA_REALIZAR`
   - `COMERCIAL_VENDA_VISUALIZAR`

   **Módulo ONG:**
   - `ONG`
   - `ONG_ITEMDOACAO_CADASTRAR`
   - `ONG_ITEMDOACAO_EXCLUIR`
   - `ONG_GESTANTE_CADASTRAR`
   - `ONG_GESTANTE_EXCLUIR`
   - `ONG_KIT_MONTAR`
   - `ONG_KIT_ENTREGAR`

   **Administração:**
   - `ADMIN`

7. Crie um usuário admin:
   - Username: admin
   - Email: admin@mamaecontente.org
   - Password: defina uma senha
   - **Required User Actions: deixe vazio** (remova UPDATE_PASSWORD se presente)
   - Na aba "Role Mappings", atribua a role `ADMIN`
```

- [ ] **Step 2: Commit**

```bash
git add keycloak/init/README.md
git commit -m "docs: update Keycloak bootstrap with correct realm and Direct Access Grants"
```
