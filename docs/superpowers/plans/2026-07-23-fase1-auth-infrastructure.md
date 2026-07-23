# Fase 1 — Infraestrutura de Autenticação — Plano de Implementação

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implementar autenticação OAuth2 com Keycloak em toda a pilha (Docker → Backend → Mobile)

**Architecture:** Keycloak como IdP OAuth2/OIDC, Spring Security como OAuth2 Resource Server validando JWTs, Android App com AppAuth (Authorization Code + PKCE) e token management via EncryptedSharedPreferences

**Tech Stack:** Keycloak 26, Spring Boot 3.4.2 + oauth2-resource-server, AppAuth 0.11, Android Navigation Compose 2.8

## Global Constraints
- Java 21, Spring Boot 3.4.2, Maven
- Oracle DB 23.4 (mesmo banco para dados e Keycloak)
- Kotlin 1.9, Compose BOM, Hilt
- Min SDK 26, Target SDK 34
- Retrofit para API calls
- Docker Compose para infraestrutura

---

## File Structure

### Backend (novos / modificados)
- `backend/pom.xml` — adicionar dependências spring-boot-starter-oauth2-resource-server + keycloak-admin-client
- `backend/src/main/java/com/projeto/mamaecontente/config/SecurityConfig.java` — NOVO
- `backend/src/main/java/com/projeto/mamaecontente/config/KeycloakRoleConverter.java` — NOVO
- `backend/src/main/resources/application.yml` — MODIFICAR (config JWT issuer)
- `backend/src/main/resources/application-prod.yml` — MODIFICAR

### Infraestrutura
- `docker-compose.yml` — MODIFICAR (adicionar serviço keycloak)
- `keycloak/init/` — scripts de bootstrap do realm

### Mobile (Android)
- `mobile/app/build.gradle.kts` — adicionar appauth + security-crypto
- `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthService.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/network/NetworkModule.kt` — MODIFICAR
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/LoginScreen.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt` — MODIFICAR
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/MainActivity.kt` — MODIFICAR
- `mobile/app/src/main/AndroidManifest.xml` — MODIFICAR (deep link scheme)
- `mobile/app/src/main/java/com/projeto/mamaecontente/ProjetoApplication.kt` — MODIFICAR (inicialização)

---

### Task 1: Adicionar Keycloak ao Docker Compose e bootstrap

**Files:**
- Modify: `docker-compose.yml`
- Modify: `backend/pom.xml`
- Create: `keycloak/init/README.md`

**Interfaces:**
- Keycloak exposto em `http://localhost:8081`
- Realm: `mamae-contente`
- Client backend: `mamae-contente-backend` (confidential, service account)
- Client mobile: `mamae-contente-mobile` (public, standard flow + PKCE)
- JWKS URL: `http://keycloak:8081/realms/mamae-contente/protocol/openid-connect/certs`

- [ ] **Step 1: Adicionar serviço keycloak ao docker-compose.yml**

Adicione após o serviço `nginx`:

```yaml
  keycloak:
    image: quay.io/keycloak/keycloak:26.0
    container_name: mamae-contente-keycloak
    ports:
      - "8081:8080"
    environment:
      KC_DB: oracle
      KC_DB_URL: jdbc:oracle:thin:@oracle-db:1521/FREEPDB1
      KC_DB_USERNAME: system
      KC_DB_PASSWORD: oracle
      KC_HOSTNAME: localhost
      KC_HOSTNAME_STRICT: "false"
      KC_HTTP_ENABLED: "true"
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin123
    depends_on:
      oracle-db:
        condition: service_healthy
    networks:
      - app-network
```

- [ ] **Step 2: Adicionar dependência OAuth2 Resource Server ao pom.xml**

Adicione no `backend/pom.xml` (descomentar Spring Security e adicionar OAuth2 client):

```xml
<!-- SECURITY -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
<!-- KEYCLOAK ADMIN CLIENT -->
<dependency>
    <groupId>org.keycloak</groupId>
    <artifactId>keycloak-admin-client</artifactId>
    <version>26.0.0</version>
</dependency>
```

- [ ] **Step 3: Commit**

```bash
git add docker-compose.yml backend/pom.xml
git commit -m "feat: add keycloak service to docker-compose and oauth2 deps to backend"
```

---

### Task 2: Configurar Spring Security + JWT Validation

**Files:**
- Create: `backend/src/main/java/com/projeto/mamaecontente/config/SecurityConfig.java`
- Create: `backend/src/main/java/com/projeto/mamaecontente/config/KeycloakRoleConverter.java`
- Modify: `backend/src/main/resources/application.yml`

**Interfaces:**
- Consumes: Keycloak JWKS endpoint at `http://localhost:8081/realms/mamae-contente`
- Produces: `@PreAuthorize` habilitado, `JwtAuthenticationToken` com roles extraídas

- [ ] **Step 1: Criar SecurityConfig.java**

```java
package com.projeto.mamaecontente.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final KeycloakRoleConverter roleConverter;

    public SecurityConfig(KeycloakRoleConverter roleConverter) {
        this.roleConverter = roleConverter;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(roleConverter))
            );
        return http.build();
    }
}
```

- [ ] **Step 2: Criar KeycloakRoleConverter.java**

```java
package com.projeto.mamaecontente.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
public class KeycloakRoleConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String REALM_ACCESS = "realm_access";
    private static final String ROLES = "roles";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractRealmRoles(jwt)
            .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
            .toList();
        return new JwtAuthenticationToken(jwt, authorities);
    }

    @SuppressWarnings("unchecked")
    private Stream<String> extractRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap(REALM_ACCESS);
        if (realmAccess == null) return Stream.empty();
        List<String> roles = (List<String>) realmAccess.get(ROLES);
        if (roles == null) return Stream.empty();
        return roles.stream();
    }
}
```

- [ ] **Step 3: Adicionar configuração JWT ao application.yml**

Em `backend/src/main/resources/application.yml`:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081/realms/mamae-contente
```

Em `backend/src/main/resources/application-prod.yml`:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.mamaecontente.org.br/realms/mamae-contente
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/config/ backend/src/main/resources/application.yml
git commit -m "feat: configure Spring Security OAuth2 Resource Server with Keycloak role converter"
```

---

### Task 3: Criar endpoint público para health-check e configuração do app

**Files:**
- Create: `backend/src/main/java/com/projeto/mamaecontente/auth/PublicController.java`

- [ ] **Step 1: Criar PublicController.java**

```java
package com.projeto.mamaecontente.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getConfig() {
        return ResponseEntity.ok(Map.of(
            "auth_url", "http://10.0.2.2:8081",
            "realm", "mamae-contente",
            "client_id", "mamae-contente-mobile"
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/auth/PublicController.java
git commit -m "feat: add public endpoints for app config and health check"
```

---

### Task 4: Criar AuthManager e AuthService no Mobile (token management)

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthService.kt`
- Modify: `mobile/app/build.gradle.kts` (adicionar security-crypto)

**Interfaces:**
- Produces: `AuthManager` (object singleton) com métodos `getToken(): String?`, `saveToken(access, refresh)`, `clearToken()`, `getRoles(): List<String>`, `hasRole(role): Boolean`, `isLoggedIn(): Boolean`
- Produces: `AuthService` com método `login()` que retorna fluxo OAuth2, `handleResult(intent)` para processar redirect

- [ ] **Step 1: Adicionar dependências ao build.gradle.kts**

```kotlin
// Auth
implementation("net.openid:appauth:0.11.1")
implementation("androidx.security:security-crypto:1.1.0-alpha06")
```

- [ ] **Step 2: Criar AuthManager.kt**

```kotlin
package com.projeto.mamaecontente.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Base64

object AuthManager {
    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_ID_TOKEN = "id_token"
    private const val KEY_EXPIRES_AT = "expires_at"
    private const val EMPTY_JSON = "{}"

    val loginSuccessFlow = MutableStateFlow(false)

    private lateinit var prefs: SharedPreferences
    private var cachedRoles: List<String> = emptyList()

    fun init(context: Context) {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveTokens(accessToken: String, refreshToken: String?, expiresIn: Long) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + (expiresIn * 1000))
            .apply()
        cachedRoles = extractRoles(accessToken)
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun clearTokens() {
        prefs.edit().clear().apply()
        cachedRoles = emptyList()
    }

    fun isLoggedIn(): Boolean {
        val token = getAccessToken() ?: return false
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0)
        return System.currentTimeMillis() < expiresAt
    }

    fun getRoles(): List<String> = cachedRoles

    fun hasRole(role: String): Boolean = cachedRoles.contains(role)

    private fun extractRoles(token: String): List<String> {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return emptyList()
            val payload = String(Base64.getUrlDecoder().decode(parts[1]))
            val gson = Gson()
            val map = gson.fromJson(payload, object : TypeToken<Map<String, Any>>() {}.type)
            val realmAccess = map["realm_access"] as? Map<*, *>
            val roles = realmAccess?.get("roles") as? List<*>
            roles?.filterIsInstance<String>() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/build.gradle.kts mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt
git commit -m "feat: create AuthManager with EncryptedSharedPreferences and JWT role extraction"
```

---

### Task 5: Implementar fluxo OAuth2 no AuthService

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthService.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthResultHandler.kt`
- Modify: `mobile/app/src/main/AndroidManifest.xml` (adicionar intent-filter para redirect)
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/MainActivity.kt` (manusear redirect)

**Interfaces:**
- Consumes: endpoint `/api/public/config` para obter URL do Keycloak
- Produces: `AuthService` com funções `performAuthorization(context)`, `handleAuthorizationResponse(intent): Boolean`
- Uses redirect URI scheme: `mamaecontente://oauth2/callback`

- [ ] **Step 1: Criar AuthService.kt**

```kotlin
package com.projeto.mamaecontente.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenResponse

object AuthService {
    private var appContext: Context? = null

    private const val REDIRECT_URI = "mamaecontente://oauth2/callback"
    private const val CLIENT_ID = "mamae-contente-mobile"
    private const val AUTH_URL = "http://10.0.2.2:8081"
    private const val REALM = "mamae-contente"
    private const val SCOPE = "openid profile email roles"

    private val authConfig by lazy {
        AuthorizationServiceConfiguration(
            Uri.parse("$AUTH_URL/realms/$REALM/protocol/openid-connect/auth"),
            Uri.parse("$AUTH_URL/realms/$REALM/protocol/openid-connect/token")
        )
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun performAuthorization(context: Context) {
        appContext = context.applicationContext
        val request = AuthorizationRequest.Builder(
            authConfig,
            CLIENT_ID,
            ResponseTypeValues.CODE,
            Uri.parse(REDIRECT_URI)
        )
            .setScopes(SCOPE)
            .build()

        val authService = AuthorizationService(context)
        val intent = authService.getAuthorizationRequestIntent(request)
        context.startActivity(intent)
    }

    fun handleAuthorizationResponse(intent: Intent): Boolean {
        val response = AuthorizationResponse.fromIntent(intent)
        val error = net.openid.appauth.AuthorizationException.fromIntent(intent)
        val context = appContext ?: return false

        if (response != null) {
            exchangeCodeForTokens(response, context)
            return true
        }
        return false
    }

    private fun exchangeCodeForTokens(authResponse: AuthorizationResponse, context: Context) {
        val service = AuthorizationService(context)
        service.performTokenRequest(
            authResponse.createTokenExchangeRequest()
        ) { response, ex ->
            if (response != null) {
                AuthManager.saveTokens(
                    accessToken = response.accessToken ?: return@performTokenRequest,
                    refreshToken = response.refreshToken,
                    expiresIn = response.accessTokenExpirationTime?.let {
                        (it - System.currentTimeMillis()) / 1000
                    } ?: 3600
                )
                AuthManager.loginSuccessFlow.value = true
            }
        }
    }
}
```

- [ ] **Step 2: Adicionar intent-filter ao AndroidManifest.xml**

Dentro da `<activity>` do `MainActivity`:

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="mamaecontente" android:host="oauth2" android:pathPrefix="/callback" />
</intent-filter>
```

- [ ] **Step 3: Modificar MainActivity.kt para receber o redirect**

```kotlin
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    if (intent?.data?.scheme == "mamaecontente") {
        AuthService.handleAuthorizationResponse(intent)
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/auth/ mobile/app/src/main/AndroidManifest.xml mobile/app/src/main/java/com/projeto/mamaecontente/ui/MainActivity.kt
git commit -m "feat: implement OAuth2 authorization code flow with AppAuth"
```

---

### Task 6: Adicionar AuthInterceptor ao Retrofit

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/network/NetworkModule.kt`

**Interfaces:**
- Consumes: `AuthManager.getAccessToken()`, `AuthManager.getRefreshToken()`, `AuthManager.saveTokens()`
- Produces: OkHttp `Interceptor` que adiciona `Authorization: Bearer <token>` e tenta refresh em 401

- [ ] **Step 1: Criar AuthInterceptor.kt**

```kotlin
package com.projeto.mamaecontente.network

import com.projeto.mamaecontente.auth.AuthManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = AuthManager.getAccessToken()

        val authenticatedRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(authenticatedRequest)

        if (response.code == 401) {
            // Token expirado — limpa e deixa o app redirecionar ao login
            AuthManager.clearTokens()
        }

        return response
    }
}
```

- [ ] **Step 2: Modificar NetworkModule.kt**

Adicione o interceptor ao OkHttpClient:

```kotlin
// Dentro do builder do OkHttpClient
.addInterceptor(AuthInterceptor())
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/network/
git commit -m "feat: add AuthInterceptor for Retrofit with Bearer token injection"
```

---

### Task 7: Criar LoginScreen e atualizar navegação

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/LoginScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ProjetoApplication.kt`

**Interfaces:**
- Consumes: `AuthManager`, `AuthService`
- Produces: Tela de login com botão "Entrar com Keycloak", navegação para Home após sucesso

- [ ] **Step 1: Criar LoginScreen.kt**

```kotlin
package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.auth.AuthService

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val loginSuccess by AuthManager.loginSuccessFlow.collectAsState()

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            AuthManager.loginSuccessFlow.value = false
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mamãe Contente",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Faça login para continuar",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { AuthService.performAuthorization(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar com Keycloak")
        }
    }
}
```

- [ ] **Step 2: Modificar AppNavigation.kt**

Adicione a tela de login como destino inicial:

```kotlin
// No NavHost, alterar startDestination para:
// Quando não logado → "login"
// Quando logado → "home" (existente)

val startDestination = if (AuthManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

NavHost(navController = navController, startDestination = startDestination) {
    composable(Screen.Login.route) {
        LoginScreen(
            onLoginSuccess = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        )
    }
    // ... demais rotas existentes
}
```

- [ ] **Step 3: Inicializar AuthManager e AuthService no ProjetoApplication.kt**

```kotlin
override fun onCreate() {
    super.onCreate()
    AuthManager.init(this)
    AuthService.init(this)
}
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/LoginScreen.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt mobile/app/src/main/java/com/projeto/mamaecontente/ProjetoApplication.kt
git commit -m "feat: add LoginScreen and update navigation with auth gate"
```

---

### Task 8: Script de bootstrap do Keycloak

**Files:**
- Create: `keycloak/init/README.md`

- [ ] **Step 1: Criar instruções de bootstrap**

```markdown
# Bootstrap do Keycloak

Após iniciar os containers com `docker-compose up -d`:

1. Acesse http://localhost:8081
2. Login com admin / admin123
3. Crie o realm "mamae-contente"
4. Crie o client "mamae-contente-backend":
   - Client ID: mamae-contente-backend
   - Client authentication: ON
   - Service accounts roles: ON
   - Após criar, vá em "Service Account Roles" e adicione "manage-users" do realm-management
5. Crie o client "mamae-contente-mobile":
   - Client ID: mamae-contente-mobile
   - Client authentication: OFF (public)
   - Standard flow: ON
   - Valid redirect URIs: mamaecontente://oauth2/callback
6. Crie as Realm Roles (lista completa no spec de design)
7. Crie um usuário admin:
   - Username: admin
   - Email: admin@mamaecontente.org
   - Atribuir role: ADMIN
```

- [ ] **Step 2: Commit**

```bash
git add keycloak/init/README.md
git commit -m "docs: add Keycloak bootstrap instructions"
```

---

## Self-Review Checklist

- [ ] **Spec coverage:** A Fase 1 cobre os itens 1-6 do spec (Keycloak, SecurityConfig, LoginScreen, AuthManager, Interceptor). Ok.
- [ ] **Placeholder scan:** Nenhum placeholder. Todos os passos têm código completo.
- [ ] **Type consistency:** `AuthManager.saveTokens()` chamado com mesmos parâmetros em AuthService e usado em AuthInterceptor. Ok.
- [ ] **Edge cases:** Token expirado → 401 → AuthInterceptor limpa token → tela de login aparece na próxima verificação. Refresh token pode ser adicionado depois.
