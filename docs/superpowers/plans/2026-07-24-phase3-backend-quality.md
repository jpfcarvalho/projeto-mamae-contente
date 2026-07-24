# Phase 3 — Backend Quality Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix in-memory pagination, N+1 queries, code duplication, validation gaps, error handling, and achieve >80% line AND branch test coverage.

**Architecture:** Services use Spring Data `Pageable` directly. Repositories gain batch query methods. Tests use `@WebMvcTest` for controllers, `@DataJpaTest` for repos, `@SpringBootTest` with Testcontainers for integration.

**Tech Stack:** Spring Boot 3, JPA, Flyway, Testcontainers, JUnit 5, Mockito

## Global Constraints

- All list endpoints must use `Pageable` (no `List<T>` returns)
- `PageImpl` must be removed from all controllers
- Test coverage target: >80% line AND branch
- Tests must verify business rules, not just mocks
- `@Transactional(readOnly = true)` on all read-only service methods

---

### Task 1: Fix ArtesanatoController pagination

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/ArtesanatoService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/ArtesanatoServiceImpl.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/ArtesanatoController.java`
- Test: `backend/src/test/java/com/projeto/mamaecontente/service/ArtesanatoServiceTest.java`
- Test: `backend/src/test/java/com/projeto/mamaecontente/controller/ArtesanatoControllerTest.java`

**Interfaces:**
- Consumes: `ArtesanatoRepository.findAll(Pageable)`
- Produces: `ArtesanatoService.listar(Pageable): Page<ArtesanatoDTO>`

- [ ] **Step 1: Update ArtesanatoService interface**

Change `listar()` from returning `List<ArtesanatoDTO>` to `Page<ArtesanatoDTO>`:
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

Page<ArtesanatoDTO> listar(Pageable pageable);
```

- [ ] **Step 2: Update ArtesanatoServiceImpl**

```java
@Override
@Transactional(readOnly = true)
public Page<ArtesanatoDTO> listar(Pageable pageable) {
    return artesanatoRepository.findAll(pageable)
            .map(artesanatoMapper::toDTO);
}
```

- [ ] **Step 3: Remove in-memory pagination from ArtesanatoController**

Remove `listar` method body and replace with:
```java
@GetMapping
@PreAuthorize("hasRole('COMERCIAL_ARTESANATO_VISUALIZAR')")
public Page<ArtesanatoDTO> listar(@PageableDefault(size = 20) Pageable pageable) {
    return artesanatoService.listar(pageable);
}
```
Remove unused imports: `List`, `PageImpl`, `Pageable` (no, keep Pageable).

- [ ] **Step 4: Run existing tests**

```bash
cd backend && .\mvnw.cmd test -pl . -Dtest=ArtesanatoServiceTest,ArtesanatoControllerTest
```
Fix any failures.

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/service/ArtesanatoService.java backend/src/main/java/com/projeto/mamaecontente/service/ArtesanatoServiceImpl.java backend/src/main/java/com/projeto/mamaecontente/controller/ArtesanatoController.java
git commit -m "fix: Artesanato pagination uses Spring Data Pageable"
```

---

### Task 2: Fix EventoBazarController pagination

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/EventoBazarService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/EventoBazarServiceImpl.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/EventoBazarController.java`
- Test: (new) `backend/src/test/java/com/projeto/mamaecontente/service/EventoBazarServiceTest.java`

Same pattern as Task 1.

- [ ] **Step 1: Update service interface and impl**

Change `listarTodos()` → `listarTodos(Pageable): Page<EventoBazarDTO>`.

- [ ] **Step 2: Update controller**

Remove `PageImpl` usage, delegate to service.

- [ ] **Step 3: Update `EventoBazarRepository`**

Since `JpaRepository` already has `findAll(Pageable)`, no change needed.

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/service/EventoBazarService.java backend/src/main/java/com/projeto/mamaecontente/service/EventoBazarServiceImpl.java backend/src/main/java/com/projeto/mamaecontente/controller/EventoBazarController.java
git commit -m "fix: EventoBazar pagination uses Spring Data Pageable"
```

---

### Task 3: Fix ItemDoacaoController pagination

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/ItemDoacaoService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/ItemDoacaoServiceImpl.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/ItemDoacaoController.java`

Same pattern as Task 1, but with `Specification`:
```java
@Override
@Transactional(readOnly = true)
public Page<ItemDoacaoDTO> listarTodos(String categoria, Tamanho tamanho, Pageable pageable) {
    return repository.findAll(ItemDoacaoSpecification.comFiltros(categoria, tamanho), pageable)
            .map(mapper::toDTO);
}
```

- [ ] **Step 1: Update service interface, impl, controller**
- [ ] **Step 2: Commit**

---

### Task 4: Fix N+1 in KitServiceImpl.toDTO()

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/ong/kit/KitServiceImpl.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/ong/kit/KitItemRepository.java`
- Test: `backend/src/test/java/com/projeto/mamaecontente/ong/kit/KitServiceImplTest.java`

- [ ] **Step 1: Add batch query to KitItemRepository**

```java
List<KitItem> findAllByKitIdIn(Collection<Long> kitIds);
```

- [ ] **Step 2: Refactor toDTO to use batch loading**

```java
private KitDTO toDTO(Kit kit) {
    List<KitItem> itens = kitItemRepository.findByKitId(kit.getId());
    return new KitDTO(...);
}
```
Change the public `listarTodos()` to:
```java
@Override
public List<KitDTO> listarTodos() {
    List<Kit> kits = kitRepository.findAll();
    Map<Long, List<KitItem>> itensPorKit = kitItemRepository.findAllByKitIdIn(
            kits.stream().map(Kit::getId).toList()
    ).stream().collect(Collectors.groupingBy(item -> item.getKit().getId()));
    return kits.stream().map(kit -> toDTO(kit, itensPorKit.getOrDefault(kit.getId(), List.of()))).toList();
}

private KitDTO toDTO(Kit kit, List<KitItem> itens) {
    return new KitDTO(
            kit.getId(), kit.getGestante().getId(), kit.getGestante().getNome(),
            kit.getNomeBebe(), kit.getDataNascimento(), kit.getStatus(),
            kit.getDataCriacao(), kit.getDataEntrega(),
            itens.stream().map(this::toItemDTO).toList()
    );
}
```
Keep the single-kit `toDTO(Kit)` overload for `buscarPorId()`.

- [ ] **Step 3: Run existing KitServiceImplTest**

```bash
cd backend && .\mvnw.cmd test -Dtest=KitServiceImplTest
```

- [ ] **Step 4: Commit**

---

### Task 5: Fix CaixaServiceImpl redundant queries

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/CaixaServiceImpl.java`
- Test: (new) `backend/src/test/java/com/projeto/mamaecontente/service/CaixaServiceTest.java`

- [ ] **Step 1: Replace 3 queries with single findAll + in-memory filtering**

In `consolidado()`:
```java
List<Venda> todasVendas = vendaRepository.findAll();
```
Then replace `vendaRepository.findByEventoIdIsNotNull()` with:
```java
todasVendas.stream().filter(v -> v.getEvento() != null).toList();
```
Replace `vendaRepository.findByEventoIdIsNull()` with:
```java
todasVendas.stream().filter(v -> v.getEvento() == null).toList();
```

- [ ] **Step 2: Commit**

---

### Task 6: Fix VendaServiceImpl code duplication

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java`
- Test: (new) `backend/src/test/java/com/projeto/mamaecontente/service/VendaServiceTest.java`

- [ ] **Step 1: Extract private method**

```java
private BigDecimal processarItens(Venda venda, List<ItemVendaRequestDTO> itensDTO) {
    BigDecimal total = BigDecimal.ZERO;
    for (ItemVendaRequestDTO itemDTO : itensDTO) {
        Artesanato artesanato = artesanatoRepository.findById(itemDTO.artesanatoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + itemDTO.artesanatoId()));
        artesanato.baixarEstoque(itemDTO.quantidade());
        artesanatoRepository.save(artesanato);
        ItemVenda itemVenda = ItemVenda.builder()
                .venda(venda)
                .artesanato(artesanato)
                .quantidadeVendida(itemDTO.quantidade())
                .precoPraticado(itemDTO.precoPraticado())
                .build();
        venda.getItens().add(itemVenda);
        total = total.add(itemVenda.getPrecoPraticado().multiply(BigDecimal.valueOf(itemVenda.getQuantidadeVendida())));
    }
    return total;
}
```

- [ ] **Step 2: Replace both loops with call to processarItens()**

In `realizarVenda()`:
```java
venda.setValorTotal(processarItens(venda, vendaDTO.itens()));
```
In `realizarVendaAvulsa()`:
```java
venda.setValorTotal(processarItens(venda, vendaDTO.itens()));
```

- [ ] **Step 3: Commit**

---

### Task 7: Add missing @Valid annotation

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/ArtesanatoController.java`

- [ ] **Step 1: Add @Valid**

In `ArtesanatoController.java`, change line 42:
```java
public ArtesanatoDTO salvar(@RequestBody @Valid ArtesanatoDTO artesanatoDTO) {
```

- [ ] **Step 2: Commit**

---

### Task 8: Fix AdminUserService token refresh

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/admin/AdminUserService.java`

- [ ] **Step 1: Remove caching, create Keycloak on each call**

Change `getKeycloak()` from lazy singleton to fresh instance per call:
```java
private Keycloak getKeycloak() {
    return KeycloakBuilder.builder()
            .serverUrl(serverUrl)
            .realm(realm)
            .clientId(clientId)
            .clientSecret(clientSecret)
            .grantType(org.keycloak.OAuth2Constants.CLIENT_CREDENTIALS)
            .build();
}
```
Remove the `keycloak` field entirely.

- [ ] **Step 2: Commit**

---

### Task 9: Fix error message inconsistency

**Files:**
- Modify: All service impl files with inconsistent messages

- [ ] **Step 1: Standardize to `"X não encontrado com ID: " + id`**

Search for all `não encontrado` strings and align format:
- `ArtesanatoServiceImpl.java`: `"Artesanato não encontrado com ID: " + id` (already correct)
- `ItemDoacaoServiceImpl.java`: change `"com o ID: "` to `"com ID: "`
- `EventoBazarServiceImpl.java`: already correct
- `VendaServiceImpl.java`: already correct
- `GestanteServiceImpl.java`: check and fix
- `KitServiceImpl.java`: check and fix
- `AdminUserService.java`: check and fix

- [ ] **Step 2: Commit**

---

### Task 10: Add missing @Transactional(readOnly = true)

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/ong/kit/KitServiceImpl.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/ong/gestante/GestanteServiceImpl.java`
- Check all other services

- [ ] **Step 1: Add annotation to KitServiceImpl.listarTodos()**

```java
@Override
@Transactional(readOnly = true)
public List<KitDTO> listarTodos() {
```

- [ ] **Step 2: Add annotation to GestanteServiceImpl.listarTodas()**

```java
@Override
@Transactional(readOnly = true)
public List<GestanteDTO> listarTodas() {
```

- [ ] **Step 3: Check all other read-only service methods**

Scan all `@Service` classes → add `@Transactional(readOnly = true)` to any method that only reads (no save/delete).

- [ ] **Step 4: Commit**

---

### Task 11: Fix ImageController logging

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/ImageController.java`

- [ ] **Step 1: Add logger and log error**

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger log = LoggerFactory.getLogger(ImageController.class);
```

In the catch block:
```java
} catch (IOException e) {
    log.error("Erro ao fazer upload de imagem", e);
    return ResponseEntity.internalServerError().build();
}
```

- [ ] **Step 2: Commit**

---

### Task 12: Fix Testcontainers configuration (current 18 test errors)

**Files:**
- Read: `backend/src/test/java/com/projeto/mamaecontente/TestcontainersConfiguration.java`
- Read: `backend/src/test/java/com/projeto/mamaecontente/TestConfig.java`

- [ ] **Step 1: Diagnose failures**

```bash
cd backend && .\mvnw.cmd test 2>&1 | Select-String -Pattern "ERROR|NoClassDefFound|IllegalState" | Select-Object -First 20
```

- [ ] **Step 2: Fix based on error output**

Common issues:
- Oracle Testcontainers requires Docker running
- `ApplicationContext failure threshold` implies context load failures
- Consider switching repository tests to use `@DataJpaTest` with H2 in-memory instead of Testcontainers (faster, more reliable)

If switching to H2 for repo tests:
```java
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
```

- [ ] **Step 3: Run tests and confirm green**

```bash
cd backend && .\mvnw.cmd test
```
Expected: Tests run: N, Failures: 0, Errors: 0

- [ ] **Step 4: Commit**

---

### Task 13: Add tests for AdminUserService/Controller

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/admin/AdminUserServiceTest.java`
- Create: `backend/src/test/java/com/projeto/mamaecontente/admin/AdminUserControllerTest.java`
- Test: both new files

**All tests must be meaningful — verify business rules, edge cases, and security.**

- [ ] **Step 1: Write AdminUserServiceTest**

```java
package com.projeto.mamaecontente.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.UserRepresentation;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock private Keycloak keycloak;
    @Mock private RealmResource realmResource;
    @Mock private UsersResource usersResource;
    @Mock private UserResource userResource;
    @Mock private Response response;

    @InjectMocks
    private AdminUserService service;

    @Test
    void listUsers_shouldReturnList() {
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        UserRepresentation user = new UserRepresentation();
        user.setId("123");
        user.setUsername("test");
        when(usersResource.list()).thenReturn(List.of(user));
        // ... mock getUserRoles chain ...
        when(usersResource.get("123")).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(user);
        // mock roles
        var rolesResource = mock(org.keycloak.admin.client.resource.RoleMappingResource.class);
        var realmRoleMapping = mock(org.keycloak.admin.client.resource.RealmRoleMappingResource.class);
        when(userResource.roles()).thenReturn(rolesResource);
        when(rolesResource.realmLevel()).thenReturn(realmRoleMapping);
        when(realmRoleMapping.listAll()).thenReturn(List.of());

        List<UserDTO> result = service.listUsers();
        assertEquals(1, result.size());
        assertEquals("test", result.get(0).getUsername());
    }

    @Test
    void createUser_whenLocationNull_shouldThrow() {
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.create(any())).thenReturn(response);
        when(response.getLocation()).thenReturn(null);

        assertThrows(RuntimeException.class, () ->
            service.createUser("newuser", "new@test.com", "New", "User", "pass123")
        );
    }

    @Test
    void createUser_shouldReturnUserDTO() {
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.create(any())).thenReturn(response);
        when(response.getLocation()).thenReturn(URI.create("http://localhost/realms/test/users/abc-123"));
        when(usersResource.get("abc-123")).thenReturn(userResource);
        UserRepresentation created = new UserRepresentation();
        created.setId("abc-123");
        created.setUsername("newuser");
        created.setEmail("new@test.com");
        when(userResource.toRepresentation()).thenReturn(created);
        var rolesResource = mock(org.keycloak.admin.client.resource.RoleMappingResource.class);
        var realmRoleMapping = mock(org.keycloak.admin.client.resource.RealmRoleMappingResource.class);
        when(userResource.roles()).thenReturn(rolesResource);
        when(rolesResource.realmLevel()).thenReturn(realmRoleMapping);
        when(realmRoleMapping.listAll()).thenReturn(List.of());

        UserDTO result = service.createUser("newuser", "new@test.com", "New", "User", "pass123");
        assertEquals("newuser", result.getUsername());
        assertEquals("new@test.com", result.getEmail());
    }

    @Test
    void deleteUser_shouldNotThrow() {
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get("123")).thenReturn(userResource);
        doNothing().when(userResource).remove();

        assertDoesNotThrow(() -> service.deleteUser("123"));
    }
}
```

- [ ] **Step 2: Write AdminUserControllerTest**

```java
package com.projeto.mamaecontente.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminUserController.class)
class AdminUserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private AdminUserService service;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listUsers_shouldReturn200() throws Exception {
        UserDTO user = new UserDTO();
        user.setId("1");
        user.setUsername("admin");
        when(service.listUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("admin"));
    }

    @Test
    void listUsers_withoutAdmin_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_shouldReturn201() throws Exception {
        UserDTO created = new UserDTO();
        created.setId("2");
        created.setUsername("novo");
        when(service.createUser(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(created);

        String body = """
            {"username":"novo","email":"novo@test.com","firstName":"Novo","lastName":"User","password":"pass123"}
        """;

        mockMvc.perform(post("/api/admin/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("novo"));
    }
}
```

- [ ] **Step 3: Run tests**

```bash
cd backend && .\mvnw.cmd test -Dtest=AdminUserServiceTest,AdminUserControllerTest
```

- [ ] **Step 4: Commit**

---

### Task 14: Add tests for GestanteService

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/ong/gestante/GestanteServiceTest.java`

- [ ] **Step 1: Write GestanteServiceTest**

```java
package com.projeto.mamaecontente.ong.gestante;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GestanteServiceTest {

    @Mock private GestanteRepository repository;
    @InjectMocks private GestanteServiceImpl service;

    @Test
    void listarTodas_shouldReturnList() {
        when(repository.findAll()).thenReturn(List.of(new Gestante()));
        List<GestanteDTO> result = service.listarTodas();
        assertEquals(1, result.size());
    }

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        Gestante g = Gestante.builder().id(1L).nome("Maria").build();
        when(repository.findById(1L)).thenReturn(Optional.of(g));
        GestanteDTO result = service.buscarPorId(1L);
        assertEquals("Maria", result.nome());
    }

    @Test
    void buscarPorId_whenNotFound_shouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void salvar_shouldReturnSavedDTO() {
        GestanteDTO dto = new GestanteDTO(null, "Maria", "Rua A", "119999", "2026-12-25", null);
        Gestante entity = Gestante.builder().nome("Maria").build();
        Gestante saved = Gestante.builder().id(1L).nome("Maria").build();
        when(repository.save(any())).thenReturn(saved);
        GestanteDTO result = service.salvar(dto);
        assertNotNull(result.id());
        assertEquals("Maria", result.nome());
    }

    @Test
    void deletar_whenExists_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        assertDoesNotThrow(() -> service.deletar(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void deletar_whenNotFound_shouldThrow() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
    }
}
```

- [ ] **Step 2: Run test**

```bash
cd backend && .\mvnw.cmd test -Dtest=GestanteServiceTest
```
Expected: Tests run: 6, Failures: 0

- [ ] **Step 3: Commit**

```bash
git add backend/src/test/java/com/projeto/mamaecontente/ong/gestante/GestanteServiceTest.java
git commit -m "test: add GestanteServiceTest"
```

---

### Task 15: Add GestanteControllerTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/ong/gestante/GestanteControllerTest.java`

- [ ] **Step 1: Write GestanteControllerTest**

```java
package com.projeto.mamaecontente.ong.gestante;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GestanteController.class)
class GestanteControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private GestanteService service;

    @Test
    @WithMockUser(roles = "ONG")
    void listarTodas_shouldReturn200() throws Exception {
        when(service.listarTodas()).thenReturn(List.of());
        mockMvc.perform(get("/api/ong/gestantes"))
                .andExpect(status().isOk());
    }

    @Test
    void listarTodas_withoutRole_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/ong/gestantes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void buscarPorId_shouldReturn200() throws Exception {
        GestanteDTO dto = new GestanteDTO(1L, "Maria", "Rua A", "119999", "2026-12-25", null);
        when(service.buscarPorId(1L)).thenReturn(dto);
        mockMvc.perform(get("/api/ong/gestantes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria"));
    }

    @Test
    @WithMockUser(roles = "ONG")
    void buscarPorId_whenNotFound_shouldReturn404() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Gestante não encontrada"));
        mockMvc.perform(get("/api/ong/gestantes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ONG_GESTANTE_CADASTRAR")
    void criar_shouldReturn201() throws Exception {
        GestanteDTO dto = new GestanteDTO(null, "Nova", "Rua B", "118888", "2026-11-01", null);
        GestanteDTO saved = new GestanteDTO(1L, "Nova", "Rua B", "118888", "2026-11-01", null);
        when(service.salvar(any())).thenReturn(saved);
        mockMvc.perform(post("/api/ong/gestantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ONG_GESTANTE_CADASTRAR")
    void atualizar_shouldReturn200() throws Exception {
        GestanteDTO dto = new GestanteDTO(null, "Editada", "Rua C", "117777", "2026-10-15", null);
        GestanteDTO updated = new GestanteDTO(1L, "Editada", "Rua C", "117777", "2026-10-15", null);
        when(service.atualizar(eq(1L), any())).thenReturn(updated);
        mockMvc.perform(put("/api/ong/gestantes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Editada"));
    }

    @Test
    @WithMockUser(roles = "ONG_GESTANTE_EXCLUIR")
    void deletar_shouldReturn204() throws Exception {
        doNothing().when(service).deletar(1L);
        mockMvc.perform(delete("/api/ong/gestantes/1"))
                .andExpect(status().isNoContent());
    }
}
```

- [ ] **Step 2: Run test**

```bash
cd backend && .\mvnw.cmd test -Dtest=GestanteControllerTest
```

- [ ] **Step 3: Commit**

---

### Task 16: Add KitControllerTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/ong/kit/KitControllerTest.java`

- [ ] **Step 1: Write KitControllerTest**

```java
package com.projeto.mamaecontente.ong.kit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.enums.StatusKit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KitController.class)
class KitControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private KitService service;

    @Test
    @WithMockUser(roles = "ONG")
    void listarTodos_shouldReturn200() throws Exception {
        when(service.listarTodos()).thenReturn(List.of());
        mockMvc.perform(get("/api/ong/kits"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void criar_shouldReturn201() throws Exception {
        KitDTO dto = new KitDTO(1L, 1L, "Maria", null, null, StatusKit.MONTAGEM, LocalDateTime.now(), null, List.of());
        when(service.criar(1L)).thenReturn(dto);
        mockMvc.perform(post("/api/ong/kits?gestanteId=1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void adicionarItem_whenEstoqueInsuficiente_shouldReturn400() throws Exception {
        KitItemDTO itemDto = new KitItemDTO(null, null, 1L, null, 999);
        when(service.adicionarItem(eq(1L), any())).thenThrow(new RegraNegocioException("Estoque insuficiente"));
        mockMvc.perform(post("/api/ong/kits/1/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void deletar_shouldReturn204() throws Exception {
        doNothing().when(service).deletar(1L);
        mockMvc.perform(delete("/api/ong/kits/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_ENTREGAR")
    void entregar_shouldReturn200() throws Exception {
        KitDTO dto = new KitDTO(1L, 1L, "Maria", null, null, StatusKit.ENTREGUE, LocalDateTime.now(), LocalDateTime.now(), List.of());
        when(service.entregar(1L)).thenReturn(dto);
        mockMvc.perform(post("/api/ong/kits/1/entregar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }
}
```

- [ ] **Step 2: Run test**

```bash
cd backend && .\mvnw.cmd test -Dtest=KitControllerTest
```

- [ ] **Step 3: Commit**

```bash
git add backend/src/test/java/com/projeto/mamaecontente/ong/kit/KitControllerTest.java
git commit -m "test: add KitControllerTest"
```

---

### Task 17: Add CaixaServiceTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/service/CaixaServiceTest.java`

- [ ] **Step 1: Write CaixaServiceTest**

```java
package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.CaixaConsolidadoDTO;
import com.projeto.mamaecontente.dto.FiadoDTO;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.*;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaixaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private DoacaoFinanceiraRepository doacaoRepository;
    @InjectMocks private CaixaServiceImpl service;

    @Test
    void consolidado_shouldCalculateTotals() {
        Venda vendaPaga = Venda.builder()
                .valorTotal(BigDecimal.valueOf(100))
                .valorPago(BigDecimal.valueOf(100))
                .statusPagamento(StatusPagamento.PAGO)
                .formaPagamento(FormaPagamento.PIX)
                .evento(EventoBazar.builder().id(1L).build())
                .build();
        Venda vendaPendente = Venda.builder()
                .valorTotal(BigDecimal.valueOf(50))
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        DoacaoFinanceira doacao = DoacaoFinanceira.builder()
                .valor(BigDecimal.valueOf(200))
                .build();

        when(vendaRepository.findAll()).thenReturn(List.of(vendaPaga, vendaPendente));
        when(vendaRepository.findByStatusPagamentoOrderByDataHoraDesc(StatusPagamento.PENDENTE))
                .thenReturn(List.of(vendaPendente));
        when(doacaoRepository.findAll()).thenReturn(List.of(doacao));

        CaixaConsolidadoDTO result = service.consolidado();

        assertEquals(BigDecimal.valueOf(100), result.totalVendas());
        assertEquals(BigDecimal.valueOf(200), result.totalDoacao());
        assertEquals(BigDecimal.valueOf(300), result.totalGeral());
        assertEquals(BigDecimal.valueOf(50), result.totalFiado());
        assertEquals(1, result.quantidadeFiados());
    }

    @Test
    void fiados_shouldReturnOnlyPending() {
        Venda fiado = Venda.builder()
                .id(1L).nomeCliente("João").valorTotal(BigDecimal.valueOf(50))
                .dataHora(LocalDateTime.now())
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        when(vendaRepository.findByStatusPagamentoOrderByDataHoraDesc(StatusPagamento.PENDENTE))
                .thenReturn(List.of(fiado));

        List<FiadoDTO> result = service.fiados();
        assertEquals(1, result.size());
        assertEquals("João", result.get(0).nomeCliente());
    }
}
```

- [ ] **Step 2: Run**

```bash
cd backend && .\mvnw.cmd test -Dtest=CaixaServiceTest
```

- [ ] **Step 3: Commit**

---

### Task 18: Add DoacaoFinanceiraServiceTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/service/DoacaoFinanceiraServiceTest.java`

- [ ] **Step 1: Write DoacaoFinanceiraServiceTest**

```java
package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.DoacaoFinanceiraDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DoacaoFinanceiraServiceTest {

    @Mock private DoacaoFinanceiraRepository repository;
    @InjectMocks private DoacaoFinanceiraServiceImpl service;

    @Test
    void listarTodas_shouldReturnList() {
        when(repository.findAllByOrderByDataHoraDesc()).thenReturn(List.of());
        assertTrue(service.listarTodas().isEmpty());
    }

    @Test
    void criar_shouldReturnSaved() {
        DoacaoFinanceiraDTO dto = new DoacaoFinanceiraDTO(null, "João", BigDecimal.valueOf(100),
                FormaPagamento.PIX, LocalDateTime.now(), null, null);
        DoacaoFinanceira entity = DoacaoFinanceira.builder()
                .id(1L).nomeDoador("João").valor(BigDecimal.valueOf(100))
                .build();
        when(repository.save(any())).thenReturn(entity);
        DoacaoFinanceiraDTO result = service.criar(dto);
        assertEquals("João", result.nomeDoador());
        assertEquals(BigDecimal.valueOf(100), result.valor());
    }

    @Test
    void deletar_whenNotFound_shouldThrow() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
    }

    @Test
    void deletar_whenExists_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deletar(1L);
        verify(repository).deleteById(1L);
    }
}
```

- [ ] **Step 2: Run and commit**

---

### Task 19: Add VendaServiceTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/service/VendaServiceTest.java`

- [ ] **Step 1: Write VendaServiceTest**

```java
package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.*;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private EventoBazarRepository eventoRepository;
    @Mock private ArtesanatoRepository artesanatoRepository;
    @Mock private VendaMapper vendaMapper;
    @InjectMocks private VendaServiceImpl service;

    @Test
    void realizarVenda_whenEventoNotOcorrendo_shouldThrow() {
        EventoBazar evento = EventoBazar.builder().status(StatusEventoBazar.AGENDADO).build();
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 1L, null, List.of());
        assertThrows(RegraNegocioException.class, () -> service.realizarVenda(1L, dto));
    }

    @Test
    void realizarVenda_whenEventoNotFound_shouldThrow() {
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 99L, null, List.of());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.realizarVenda(99L, dto));
    }

    @Test
    void deletarVenda_whenNotFound_shouldThrow() {
        when(vendaRepository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletarVenda(99L));
    }

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        Venda venda = Venda.builder().id(1L).build();
        VendaDTO dto = new VendaDTO(1L, null, null, null, FormaPagamento.PIX, null, null, null, null, List.of());
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
        when(vendaMapper.toDTO(venda)).thenReturn(dto);
        VendaDTO result = service.buscarPorId(1L);
        assertEquals(1L, result.id());
    }
}
```

- [ ] **Step 2: Run and commit**

---

### Task 20: Add EventoBazarServiceTest

**Files:**
- Create: `backend/src/test/java/com/projeto/mamaecontente/service/EventoBazarServiceTest.java`

- [ ] **Step 1: Write EventoBazarServiceTest**

```java
package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EventoBazarServiceTest {

    @Mock private EventoBazarRepository repository;
    @Mock private EventoBazarMapper mapper;
    @InjectMocks private EventoBazarServiceImpl service;

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        EventoBazar evento = EventoBazar.builder().id(1L).build();
        EventoBazarDTO dto = new EventoBazarDTO(1L, "Bazar", "Local", null, StatusEventoBazar.AGENDADO, null);
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        when(mapper.toDTO(evento)).thenReturn(dto);
        EventoBazarDTO result = service.buscarPorId(1L);
        assertEquals("Bazar", result.nome());
    }

    @Test
    void buscarPorId_whenNotFound_shouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listarTodos_shouldReturnPage() {
        when(repository.findAll(any(PageRequest.class))).thenReturn(org.springframework.data.domain.Page.empty());
        Page<EventoBazarDTO> result = service.listarTodos(PageRequest.of(0, 20));
        assertTrue(result.isEmpty());
    }
}
```

- [ ] **Step 2: Run and commit**

---

### Task 21: Run full test suite and verify >80% coverage

**Files:** N/A (testing)

- [ ] **Step 1: Run full test suite**

```bash
cd backend && .\mvnw.cmd test
```
Expected: Tests run: N, Failures: 0, Errors: 0

- [ ] **Step 2: Check coverage**

If JaCoCo is configured:
```bash
cd backend && .\mvnw.cmd jacoco:report
```
Check report at `backend/target/site/jacoco/index.html`. Verify >80% line AND branch coverage.

- [ ] **Step 3: Add any missing tests to reach coverage target**

If any uncovered branches are found, add targeted tests.

- [ ] **Step 4: Commit**

```bash
git add backend/src/test/
git commit -m "test: achieve >80% line and branch coverage"
```
