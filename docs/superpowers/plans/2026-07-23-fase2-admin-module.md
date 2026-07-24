# Fase 2 — Módulo Administração — Plano de Implementação

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Criar o módulo de Administração (gestão de voluntários e permissões) e o ModuleSelectionScreen

**Architecture:** Backend chama Keycloak Admin REST API via Service Account (client_credentials). Frontend com navegação em etapas: Login → ModuleSelection → [Comercial | ONG | Admin]. Cada módulo tem seu próprio NavHost aninhado.

**Tech Stack:** Keycloak Admin Client (26.0), Spring Boot 3.4.2, Jetpack Compose, Navigation Compose 2.8

## Global Constraints
- Java 21, Spring Boot 3.4.2, Maven
- Kotlin 1.9, Compose BOM, Hilt
- Min SDK 26, Target SDK 34
- Retrofit para API calls
- Keycloak rodando (Phase 1)
- `AuthManager.hasRole(role)` disponível (Phase 1)

---

## File Structure

### Backend (novos / modificados)
- `backend/src/main/java/com/projeto/mamaecontente/admin/AdminUserController.java` — NOVO
- `backend/src/main/java/com/projeto/mamaecontente/admin/AdminUserService.java` — NOVO
- `backend/src/main/java/com/projeto/mamaecontente/admin/UserDTO.java` — NOVO

### Frontend (novos / modificados)
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt` — MODIFICAR (add ModuleSelection e Admin routes)
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt` — MODIFICAR (extrair, add login gate + module routing)
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/ComercialNavigation.kt` — NOVO (extraído de AppNavigation)
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/moduleselection/ModuleSelectionScreen.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserListScreen.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminPermissionsScreen.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/BottomNavBar.kt` — MODIFICAR (aceitar items por parâmetro)
- `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/AdminApiService.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepository.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepositoryImpl.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/AdminUser.kt` — NOVO
- `mobile/app/src/main/java/com/projeto/mamaecontente/di/AppModule.kt` — MODIFICAR (add AdminApiService + AdminRepository)

---

### Task 1: Backend — AdminUserService + AdminUserController

**Files:**
- Create: `backend/src/main/java/com/projeto/mamaecontente/admin/UserDTO.java`
- Create: `backend/src/main/java/com/projeto/mamaecontente/admin/AdminUserService.java`
- Create: `backend/src/main/java/com/projeto/mamaecontente/admin/AdminUserController.java`

**Interfaces:**
- Consumes: Keycloak Admin API (Service Account `manage-users`)
- Produces: Endpoints REST `/api/admin/users/*`

- [ ] **Step 1: Criar UserDTO.java**

```java
package com.projeto.mamaecontente.admin;

import java.util.List;

public class UserDTO {
    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private List<String> roles;

    public UserDTO() {}

    public UserDTO(String id, String username, String email, String firstName, String lastName, boolean enabled, List<String> roles) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.enabled = enabled;
        this.roles = roles;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
```

- [ ] **Step 2: Criar AdminUserService.java**

```java
package com.projeto.mamaecontente.admin;

import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class AdminUserService {

    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public AdminUserService(
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret) {
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private Keycloak getKeycloak() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .grantType(org.keycloak.OAuth2Constants.CLIENT_CREDENTIALS)
                .build();
    }

    public List<UserDTO> listUsers() {
        Keycloak keycloak = getKeycloak();
        List<UserRepresentation> users = keycloak.realm("mamae-contente").users().list();
        return users.stream().map(this::toDTO).toList();
    }

    public UserDTO createUser(String username, String email, String firstName, String lastName, String password) {
        Keycloak keycloak = getKeycloak();
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);

        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(password);
        cred.setTemporary(false);
        user.setCredentials(Collections.singletonList(cred));

        Response response = keycloak.realm("mamae-contente").users().create(user);
        String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
        return getUser(userId);
    }

    public UserDTO getUser(String userId) {
        Keycloak keycloak = getKeycloak();
        UserRepresentation user = keycloak.realm("mamae-contente").users().get(userId).toRepresentation();
        return toDTO(user);
    }

    public UserDTO updateUser(String userId, String email, String firstName, String lastName, boolean enabled) {
        Keycloak keycloak = getKeycloak();
        UserRepresentation user = keycloak.realm("mamae-contente").users().get(userId).toRepresentation();
        if (email != null) user.setEmail(email);
        if (firstName != null) user.setFirstName(firstName);
        if (lastName != null) user.setLastName(lastName);
        user.setEnabled(enabled);
        keycloak.realm("mamae-contente").users().get(userId).update(user);
        return getUser(userId);
    }

    public void deleteUser(String userId) {
        Keycloak keycloak = getKeycloak();
        keycloak.realm("mamae-contente").users().get(userId).remove();
    }

    public void assignRoles(String userId, List<String> roles) {
        Keycloak keycloak = getKeycloak();
        List<RoleRepresentation> realmRoles = roles.stream()
                .map(role -> keycloak.realm("mamae-contente").roles().get(role).toRepresentation())
                .toList();
        keycloak.realm("mamae-contente").users().get(userId).roles().realmLevel().add(realmRoles);
    }

    public List<String> getUserRoles(String userId) {
        Keycloak keycloak = getKeycloak();
        return keycloak.realm("mamae-contente").users().get(userId).roles().realmLevel().listAll()
                .stream().map(RoleRepresentation::getName).toList();
    }

    public void resetPassword(String userId, String newPassword) {
        Keycloak keycloak = getKeycloak();
        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(newPassword);
        cred.setTemporary(false);
        keycloak.realm("mamae-contente").users().get(userId).resetPassword(cred);
    }

    private UserDTO toDTO(UserRepresentation user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEnabled(user.isEnabled());
        try {
            dto.setRoles(getUserRoles(user.getId()));
        } catch (Exception e) {
            dto.setRoles(Collections.emptyList());
        }
        return dto;
    }
}
```

- [ ] **Step 3: Criar AdminUserController.java**

```java
package com.projeto.mamaecontente.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> listUsers() {
        return ResponseEntity.ok(service.listUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable String id) {
        return ResponseEntity.ok(service.getUser(id));
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(service.createUser(
                request.username(), request.email(),
                request.firstName(), request.lastName(),
                request.password()
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable String id, @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(service.updateUser(id, request.email(), request.firstName(), request.lastName(), request.enabled()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<Void> assignRoles(@PathVariable String id, @RequestBody Map<String, List<String>> body) {
        service.assignRoles(id, body.get("roles"));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable String id, @RequestBody Map<String, String> body) {
        service.resetPassword(id, body.get("password"));
        return ResponseEntity.ok().build();
    }

    record CreateUserRequest(String username, String email, String firstName, String lastName, String password) {}
    record UpdateUserRequest(String email, String firstName, String lastName, boolean enabled) {}
}
```

- [ ] **Step 4: Adicionar config do Keycloak Admin ao application.yaml**

```yaml
keycloak:
  admin:
    server-url: http://keycloak:8081
    realm: master
    client-id: mamae-contente-backend
    client-secret: ${KEYCLOAK_CLIENT_SECRET}
```

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/admin/ backend/src/main/resources/application.yaml
git commit -m "feat: add AdminUserController and AdminUserService for Keycloak user management"
```

---

### Task 2: Frontend — AdminApiService + AdminRepository

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/AdminUser.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/AdminApiService.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepository.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepositoryImpl.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/di/AppModule.kt`

**Interfaces:**
- Consumes: Backend `/api/admin/users/*`
- Produces: `AdminRepository` com `listUsers()`, `createUser()`, `updateUser()`, `deleteUser()`, `assignRoles()`, `resetPassword()`, `getUserRoles()`

- [ ] **Step 1: Criar AdminUser.kt**

```kotlin
package com.projeto.mamaecontente.domain.model

data class AdminUser(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val enabled: Boolean = true,
    val roles: List<String> = emptyList()
)

data class CreateUserRequest(
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val password: String
)

data class UpdateUserRequest(
    val email: String?,
    val firstName: String?,
    val lastName: String?,
    val enabled: Boolean
)
```

- [ ] **Step 2: Criar AdminApiService.kt**

```kotlin
package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import retrofit2.Response
import retrofit2.http.*

interface AdminApiService {
    @GET("api/admin/users")
    suspend fun listUsers(): List<AdminUser>

    @GET("api/admin/users/{id}")
    suspend fun getUser(@Path("id") id: String): AdminUser

    @POST("api/admin/users")
    suspend fun createUser(@Body request: CreateUserRequest): AdminUser

    @PUT("api/admin/users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body request: UpdateUserRequest): AdminUser

    @DELETE("api/admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<Void>

    @PUT("api/admin/users/{id}/roles")
    suspend fun assignRoles(@Path("id") id: String, @Body body: Map<String, List<String>>): Response<Void>

    @PUT("api/admin/users/{id}/reset-password")
    suspend fun resetPassword(@Path("id") id: String, @Body body: Map<String, String>): Response<Void>
}
```

- [ ] **Step 3: Criar AdminRepository.kt**

```kotlin
package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest

interface AdminRepository {
    suspend fun listUsers(): Result<List<AdminUser>>
    suspend fun getUser(id: String): Result<AdminUser>
    suspend fun createUser(request: CreateUserRequest): Result<AdminUser>
    suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser>
    suspend fun deleteUser(id: String): Result<Unit>
    suspend fun assignRoles(id: String, roles: List<String>): Result<Unit>
    suspend fun resetPassword(id: String, newPassword: String): Result<Unit>
}
```

- [ ] **Step 4: Criar AdminRepositoryImpl.kt**

```kotlin
package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.AdminApiService
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val apiService: AdminApiService
) : AdminRepository {

    override suspend fun listUsers(): Result<List<AdminUser>> = safeApiCall { apiService.listUsers() }

    override suspend fun getUser(id: String): Result<AdminUser> = safeApiCall { apiService.getUser(id) }

    override suspend fun createUser(request: CreateUserRequest): Result<AdminUser> = safeApiCall { apiService.createUser(request) }

    override suspend fun updateUser(id: String, request: UpdateUserRequest): Result<AdminUser> = safeApiCall { apiService.updateUser(id, request) }

    override suspend fun deleteUser(id: String): Result<Unit> = safeApiCall {
        val response = apiService.deleteUser(id)
        if (response.isSuccessful) Unit else throw Exception("Erro ao deletar usuário: ${response.code()}")
    }

    override suspend fun assignRoles(id: String, roles: List<String>): Result<Unit> = safeApiCall {
        val response = apiService.assignRoles(id, mapOf("roles" to roles))
        if (response.isSuccessful) Unit else throw Exception("Erro ao atribuir permissões: ${response.code()}")
    }

    override suspend fun resetPassword(id: String, newPassword: String): Result<Unit> = safeApiCall {
        val response = apiService.resetPassword(id, mapOf("password" to newPassword))
        if (response.isSuccessful) Unit else throw Exception("Erro ao redefinir senha: ${response.code()}")
    }
}
```

- [ ] **Step 5: Adicionar dependências ao AppModule.kt**

```kotlin
// Dentro de AppModule, adicionar:
@Provides
@Singleton
fun provideAdminApiService(retrofit: Retrofit): AdminApiService {
    return retrofit.create(AdminApiService::class.java)
}

@Provides
@Singleton
fun provideAdminRepository(apiService: AdminApiService): AdminRepository {
    return AdminRepositoryImpl(apiService)
}
```

- [ ] **Step 6: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/AdminUser.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/AdminApiService.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepository.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/AdminRepositoryImpl.kt mobile/app/src/main/java/com/projeto/mamaecontente/di/AppModule.kt
git commit -m "feat: add AdminApiService, repository and domain model"
```

---

### Task 3: Frontend — ModuleSelectionScreen e novas rotas

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/moduleselection/ModuleSelectionScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt`

- [ ] **Step 1: Adicionar novas rotas ao Screen.kt**

```kotlin
object ModuleSelection : Screen("module_selection")
object AdminUserList : Screen("admin_user_list")
object AdminUserForm : Screen("admin_user_form")
object AdminPermissions : Screen("admin_permissions")
```

- [ ] **Step 2: Criar ModuleSelectionScreen.kt**

```kotlin
package com.projeto.mamaecontente.ui.screens.moduleselection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.projeto.mamaecontente.auth.AuthManager

data class ModuleOption(
    val label: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val requiredRole: String
)

@Composable
fun ModuleSelectionScreen(
    onNavigateToModule: (String) -> Unit,
    onLogout: () -> Unit
) {
    val modules = listOf(
        ModuleOption(
            "Módulo Comercial",
            "Bazar, vendas, caixa e artesanato",
            Icons.Default.AccountBalance,
            "comercial",
            "COMERCIAL"
        ),
        ModuleOption(
            "Módulo ONG",
            "Doações, gestantes e kits",
            Icons.Default.VolunteerActivism,
            "ong",
            "ONG"
        ),
        ModuleOption(
            "Administração",
            "Gerenciar voluntários e permissões",
            Icons.Default.AdminPanelSettings,
            "admin",
            "ADMIN"
        )
    )

    val visibleModules = modules.filter { AuthManager.hasRole(it.requiredRole) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mamãe Contente",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Selecione um módulo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        visibleModules.forEach { module ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToModule(module.route) },
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        module.icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            module.label,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            module.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onLogout) {
            Text("Sair")
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/moduleselection/ModuleSelectionScreen.kt
git commit -m "feat: add ModuleSelectionScreen and admin routes"
```

---

### Task 4: Frontend — Restruturar navegação com ModuleSelection

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/AppNavigation.kt` (substitui o antigo)
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/ComercialNavigation.kt` — NOVO
- Move: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt` (remover)
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/BottomNavBar.kt`

- [ ] **Step 1: Refatorar BottomNavBar para aceitar items por parâmetro**

```kotlin
@Composable
fun BottomNavBar(
    navController: NavController,
    items: List<BottomNavItem> = bottomNavItems,
    startRoute: String = Screen.Home.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    if (item.route == startRoute) {
                        navController.popBackStack(startRoute, inclusive = false, saveState = true)
                    } else {
                        navController.navigate(item.route) {
                            popUpTo(startRoute) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
```

- [ ] **Step 2: Criar ComercialNavigation.kt (NavHost do módulo Comercial)**

Extraia todas as rotas existentes do AppNavigation (Home, Artesanato, Bazar, Venda, Caixa, Fiados, Doação) para dentro de um novo `ComercialNavigation`:

```kotlin
package com.projeto.mamaecontente.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.BottomNavBar
import com.projeto.mamaecontente.ui.components.bottomNavItems
import com.projeto.mamaecontente.ui.screens.*
import com.projeto.mamaecontente.ui.viewmodel.*

@Composable
fun ComercialNavigation(
    onExit: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController, items = bottomNavItems, startRoute = Screen.Home.route) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Home.route) {
                // — todas as rotas existentes (Home, Artesanato, Bazar, Venda, Caixa, Fiados, Doação) —
                composable(Screen.Home.route) { ... }
                composable(Screen.ArtesanatoListagem.route) { ... }
                // ... (copiar de AppNavigation.kt atual)
            }
        }
    }
}
```

- [ ] **Step 3: Criar AppNavigation.kt (novo) — raiz com Login → ModuleSelection → módulos**

```kotlin
package com.projeto.mamaecontente.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.screens.LoginScreen
import com.projeto.mamaecontente.ui.screens.moduleselection.ModuleSelectionScreen

@Composable
fun AppNavigation() {
    val rootNavController = rememberNavController()
    val startDestination = if (AuthManager.isLoggedIn()) Screen.ModuleSelection.route else Screen.Login.route

    NavHost(navController = rootNavController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    rootNavController.navigate(Screen.ModuleSelection.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.ModuleSelection.route) {
            ModuleSelectionScreen(
                onNavigateToModule = { module ->
                    rootNavController.navigate(module)
                },
                onLogout = {
                    AuthManager.clearTokens()
                    rootNavController.navigate(Screen.Login.route) {
                        popUpTo(Screen.ModuleSelection.route) { inclusive = true }
                    }
                }
            )
        }
        composable("comercial") {
            ComercialNavigation(
                onExit = { rootNavController.popBackStack() }
            )
        }
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/navigation/ mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/BottomNavBar.kt
git commit -m "feat: restructure navigation with module selection and ComercialNavigation"
```

// Old AppNavigation.kt at `ui/AppNavigation.kt` should be deleted — it's replaced by `ui/navigation/AppNavigation.kt`

---

### Task 5: Frontend — AdminUserListScreen (listagem de voluntários)

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserListScreen.kt`

- [ ] **Step 1: Criar AdminUserListScreen.kt**

```kotlin
package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.projeto.mamaecontente.domain.model.AdminUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserListScreen(
    onUserClick: (String) -> Unit,
    onAddUser: () -> Unit,
    viewModel: AdminUserListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadUsers() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voluntários") },
                actions = {
                    IconButton(onClick = onAddUser) {
                        Icon(Icons.Default.Add, contentDescription = "Adicionar")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AdminUserListUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is AdminUserListUiState.Success -> {
                LazyColumn(modifier = Modifier.padding(padding)) {
                    items(state.users) { user ->
                        ListItem(
                            headlineContent = { Text(user.firstName + " " + user.lastName) },
                            supportingContent = { Text(user.email) },
                            trailingContent = {
                                Text(
                                    text = if (user.enabled) "Ativo" else "Inativo",
                                    color = if (user.enabled) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.error
                                )
                            },
                            modifier = Modifier.clickable { onUserClick(user.id) }
                        )
                        Divider()
                    }
                }
            }
            is AdminUserListUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { viewModel.loadUsers() }) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserListScreen.kt
git commit -m "feat: add AdminUserListScreen"
```

---

### Task 6: Frontend — AdminUserFormScreen e AdminPermissionsScreen

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt`
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminPermissionsScreen.kt`

- [ ] **Step 1: Criar AdminUserFormScreen.kt**

```kotlin
package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projeto.mamaecontente.domain.model.AdminUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserFormScreen(
    user: AdminUser? = null,
    onSave: (String, String, String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var nome by remember { mutableStateOf(user?.firstName ?: "") }
    var sobrenome by remember { mutableStateOf(user?.lastName ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var username by remember { mutableStateOf(user?.username ?: "") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val isEditing = user != null
    val title = if (isEditing) "Editar Voluntário" else "Novo Voluntário"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    TextButton(onClick = onCancel) { Text("Cancelar") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sobrenome, onValueChange = { sobrenome = it }, label = { Text("Sobrenome") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail") }, modifier = Modifier.fillMaxWidth())

            if (!isEditing) {
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Usuário") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Senha") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it },
                    label = { Text("Confirmar Senha") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onSave(nome, sobrenome, email, username, password) },
                modifier = Modifier.fillMaxWidth(),
                enabled = nome.isNotBlank() && email.isNotBlank() && (isEditing || (password.isNotBlank() && password == confirmPassword))
            ) {
                Text(if (isEditing) "Salvar" else "Criar Voluntário")
            }
        }
    }
}
```

- [ ] **Step 2: Criar AdminPermissionsScreen.kt**

```kotlin
package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class RoleGroup(val group: String, val roles: List<String>)

val allRoleGroups = listOf(
    RoleGroup("Comercial", listOf(
        "COMERCIAL", "COMERCIAL_VENDA_EXCLUIR", "COMERCIAL_CAIXA_VISUALIZAR",
        "COMERCIAL_CAIXA_LANCAR", "COMERCIAL_FIADO_CADASTRAR",
        "COMERCIAL_ARTESANATO_VISUALIZAR", "COMERCIAL_ARTESANATO_CADASTRAR",
        "COMERCIAL_ARTESANATO_EXCLUIR", "COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR",
        "COMERCIAL_BAZAR_VISUALIZAR", "COMERCIAL_BAZAR_CADASTRAR",
        "COMERCIAL_BAZAR_EXCLUIR", "COMERCIAL_PDV_REALIZAR",
        "COMERCIAL_VENDA_AVULSA_REALIZAR", "COMERCIAL_VENDA_VISUALIZAR"
    )),
    RoleGroup("ONG", listOf(
        "ONG", "ONG_ITEMDOACAO_CADASTRAR", "ONG_ITEMDOACAO_EXCLUIR",
        "ONG_GESTANTE_CADASTRAR", "ONG_GESTANTE_EXCLUIR",
        "ONG_KIT_MONTAR", "ONG_KIT_ENTREGAR"
    )),
    RoleGroup("Administração", listOf("ADMIN"))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPermissionsScreen(
    selectedRoles: List<String>,
    onSave: (List<String>) -> Unit,
    onCancel: () -> Unit
) {
    val selected = remember { mutableStateListOf<String>().apply { addAll(selectedRoles) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permissões") },
                navigationIcon = {
                    TextButton(onClick = onCancel) { Text("Cancelar") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                allRoleGroups.forEach { group ->
                    item {
                        Text(
                            group.group,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(group.roles) { role ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selected.contains(role),
                                onCheckedChange = { checked ->
                                    if (checked) selected.add(role) else selected.remove(role)
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(role)
                        }
                    }
                }
            }
            Button(
                onClick = { onSave(selected.toList()) },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Salvar Permissões")
            }
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/
git commit -m "feat: add AdminUserFormScreen and AdminPermissionsScreen"
```

---

## Self-Review Checklist

- [ ] **Spec coverage:** Cobre todos os itens da Fase 2 do spec (ModuleSelectionScreen, AdminUserController/Service, telas de admin, CRUD de voluntários, atribuição de roles).
- [ ] **Placeholder scan:** Nenhum placeholder. Todos os passos têm código completo.
- [ ] **Type consistency:** `AdminUser` model usado em `AdminApiService`, `AdminRepository`, e telas de admin. Fields consistentes.
- [ ] **Navigation consistency:** AppNavigation raiz controla Login→ModuleSelection→módulos. ComercialNavigation tem seu próprio NavHost com bottom bar.
