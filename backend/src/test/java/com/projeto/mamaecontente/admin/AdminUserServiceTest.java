package com.projeto.mamaecontente.admin;

import com.projeto.mamaecontente.audit.AuditEntryDTO;
import com.projeto.mamaecontente.audit.AuditService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.EventRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.UserSessionRepresentation;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock private Keycloak keycloak;
    @Mock private RealmResource realmResource;
    @Mock private UsersResource usersResource;
    @Mock private UserResource userResource;
    @Mock private Response response;
    @Mock private AuditService auditService;

    private AdminUserService service;

    @BeforeEach
    void setUp() {
        service = spy(new AdminUserService("http://localhost", "test", "client", "secret", auditService));
        doReturn(keycloak).when(service).getKeycloak();
    }

    private void mockRealm() {
        lenient().when(keycloak.realm(anyString())).thenReturn(realmResource);
        lenient().when(realmResource.users()).thenReturn(usersResource);
    }

    @Test
    void listUsers_shouldReturnEnrichedOnlineAndLastLoginInfo() {
        mockRealm();
        UserRepresentation user = new UserRepresentation();
        user.setId("123");
        user.setUsername("maria");
        user.setFirstName("Maria");
        user.setLastName("Silva");
        user.setEnabled(true);
        when(usersResource.list()).thenReturn(List.of(user));
        when(usersResource.get("123")).thenReturn(userResource);

        RoleRepresentation pdvRole = new RoleRepresentation();
        pdvRole.setName("COMERCIAL_PDV_REALIZAR");
        var rolesResource = mock(RoleMappingResource.class);
        var roleScopeResource = mock(RoleScopeResource.class);
        when(userResource.roles()).thenReturn(rolesResource);
        when(rolesResource.realmLevel()).thenReturn(roleScopeResource);
        when(roleScopeResource.listAll()).thenReturn(List.of(pdvRole));

        UserSessionRepresentation session = new UserSessionRepresentation();
        session.setId("sess-1");
        session.setIpAddress("192.168.0.10");
        session.setStart(Instant.now().minusSeconds(600).toEpochMilli());
        session.setLastAccess(Instant.now().toEpochMilli());
        session.setClients(Map.of("c1", "mamae-contente-mobile"));
        when(userResource.getUserSessions()).thenReturn(List.of(session));

        EventRepresentation loginEvent = new EventRepresentation();
        loginEvent.setTime(Instant.now().minusSeconds(600).toEpochMilli());
        when(realmResource.getEvents(eq(List.of("LOGIN")), isNull(), eq("123"), isNull(), isNull(), isNull(), eq(0), eq(1)))
                .thenReturn(List.of(loginEvent));

        List<UserDTO> result = service.listUsers();
        assertThat(result).hasSize(1);
        UserDTO dto = result.get(0);
        assertThat(dto.getUsername()).isEqualTo("maria");
        assertThat(dto.isOnline()).isTrue();
        assertThat(dto.getActiveSessionsCount()).isEqualTo(1);
        assertThat(dto.getPresetName()).isEqualTo("Caixa / PDV");
        assertThat(dto.getLastLoginAt()).isNotNull();
        assertThat(dto.getLastAccessAt()).isNotNull();
    }

    @Test
    void createUser_whenLocationNull_shouldThrow() {
        mockRealm();
        when(usersResource.create(any())).thenReturn(response);
        when(response.getLocation()).thenReturn(null);

        assertThrows(RuntimeException.class, () ->
                service.createUser("newuser", "new@test.com", "New", "User", "pass123")
        );
    }

    @Test
    void createUser_shouldReturnUserDTOAndAudit() {
        mockRealm();
        when(usersResource.create(any())).thenReturn(response);
        when(response.getLocation()).thenReturn(URI.create("http://localhost/realms/test/users/abc-123"));
        when(usersResource.get("abc-123")).thenReturn(userResource);
        UserRepresentation created = new UserRepresentation();
        created.setId("abc-123");
        created.setUsername("newuser");
        created.setEmail("new@test.com");
        created.setEnabled(true);
        when(userResource.toRepresentation()).thenReturn(created);
        var rolesResource = mock(RoleMappingResource.class);
        var roleScopeResource = mock(RoleScopeResource.class);
        when(userResource.roles()).thenReturn(rolesResource);
        when(rolesResource.realmLevel()).thenReturn(roleScopeResource);
        when(roleScopeResource.listAll()).thenReturn(List.of());

        UserDTO result = service.createUser("newuser", "new@test.com", "New", "User", "pass123");
        assertEquals("newuser", result.getUsername());
        assertEquals("new@test.com", result.getEmail());
        verify(auditService).registrarEventoAdmin(eq("CRIOU_USUARIO"), eq("USUARIO"), eq("abc-123"), anyString(), anyString());
    }

    @Test
    void deleteUser_shouldRemoveAndAudit() {
        mockRealm();
        when(usersResource.get("123")).thenReturn(userResource);
        doNothing().when(userResource).remove();

        assertDoesNotThrow(() -> service.deleteUser("123"));
        verify(auditService).registrarEventoAdmin(eq("EXCLUIU_USUARIO"), eq("USUARIO"), eq("123"), anyString(), anyString());
    }

    @Test
    void assignRoles_shouldAddNewAndRemoveOldManagedRolesWhileKeepingKeycloakDefaults() {
        mockRealm();
        when(usersResource.get("u-1")).thenReturn(userResource);

        RoleRepresentation defaultRole = new RoleRepresentation();
        defaultRole.setName("default-roles-mamae-contente");
        RoleRepresentation oldOngRole = new RoleRepresentation();
        oldOngRole.setName("ONG");
        RoleRepresentation newComercialRole = new RoleRepresentation();
        newComercialRole.setName("COMERCIAL_PDV_REALIZAR");

        var rolesMapping = mock(RoleMappingResource.class);
        var roleScope = mock(RoleScopeResource.class);
        var realmRoles = mock(RolesResource.class);
        var pdvRoleResource = mock(RoleResource.class);

        when(userResource.roles()).thenReturn(rolesMapping);
        when(rolesMapping.realmLevel()).thenReturn(roleScope);
        when(roleScope.listAll()).thenReturn(List.of(defaultRole, oldOngRole));
        when(realmResource.roles()).thenReturn(realmRoles);
        when(realmRoles.get("COMERCIAL_PDV_REALIZAR")).thenReturn(pdvRoleResource);
        when(pdvRoleResource.toRepresentation()).thenReturn(newComercialRole);

        service.assignRoles("u-1", List.of("COMERCIAL_PDV_REALIZAR"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RoleRepresentation>> removedCaptor = ArgumentCaptor.forClass(List.class);
        verify(roleScope).remove(removedCaptor.capture());
        assertThat(removedCaptor.getValue()).extracting(RoleRepresentation::getName).containsExactly("ONG");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RoleRepresentation>> addedCaptor = ArgumentCaptor.forClass(List.class);
        verify(roleScope).add(addedCaptor.capture());
        assertThat(addedCaptor.getValue()).extracting(RoleRepresentation::getName).containsExactly("COMERCIAL_PDV_REALIZAR");

        verify(auditService).registrarEventoAdmin(eq("ALTEROU_PERFIL"), eq("PERFIL"), eq("u-1"), anyString(), anyString());
    }

    @Test
    void revokeSessions_shouldLogoutUserAndRecordAudit() {
        mockRealm();
        UserRepresentation rep = new UserRepresentation();
        rep.setId("u-9");
        rep.setFirstName("Carla");
        rep.setLastName("Mendes");
        when(usersResource.get("u-9")).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(rep);

        service.revokeSessions("u-9");

        verify(userResource).logout();
        verify(auditService).registrarEventoAdmin(
                eq("REVOGOU_SESSAO"), eq("SESSAO"), eq("u-9"),
                eq("Sessão Keycloak: Carla Mendes"), anyString());
    }

    @Test
    void getDashboardAndPresets_shouldAggregateMetricsAndInactive60Days() {
        mockRealm();
        UserRepresentation u1 = new UserRepresentation();
        u1.setId("1"); u1.setUsername("admin"); u1.setEnabled(true);
        UserRepresentation u2 = new UserRepresentation();
        u2.setId("2"); u2.setUsername("antiga"); u2.setEnabled(true);

        UserResource res1 = mock(UserResource.class);
        UserResource res2 = mock(UserResource.class);
        when(usersResource.list()).thenReturn(List.of(u1, u2));
        when(usersResource.get("1")).thenReturn(res1);
        when(usersResource.get("2")).thenReturn(res2);

        RoleRepresentation rAdmin = new RoleRepresentation(); rAdmin.setName("ADMIN");
        RoleRepresentation rOng = new RoleRepresentation(); rOng.setName("ONG");
        mockUserRoles(res1, List.of(rAdmin));
        mockUserRoles(res2, List.of(rOng));

        UserSessionRepresentation activeSess = new UserSessionRepresentation();
        activeSess.setId("s1"); activeSess.setStart(Instant.now().toEpochMilli()); activeSess.setLastAccess(Instant.now().toEpochMilli());
        when(res1.getUserSessions()).thenReturn(List.of(activeSess));
        when(res2.getUserSessions()).thenReturn(List.of());

        EventRepresentation oldLogin = new EventRepresentation();
        oldLogin.setTime(Instant.now().minus(75, ChronoUnit.DAYS).toEpochMilli());
        when(realmResource.getEvents(eq(List.of("LOGIN")), isNull(), eq("1"), isNull(), isNull(), isNull(), eq(0), eq(1)))
                .thenReturn(List.of());
        when(realmResource.getEvents(eq(List.of("LOGIN")), isNull(), eq("2"), isNull(), isNull(), isNull(), eq(0), eq(1)))
                .thenReturn(List.of(oldLogin));

        when(auditService.contarAcoesHoje()).thenReturn(14L);
        when(auditService.listarAuditoria("TODOS", null, null, 0, 5))
                .thenReturn(new PageImpl<>(List.of(
                        new AuditEntryDTO("ADM-1", "ADMIN", "REVOGOU", "SESSAO", "2", "Sessão", "ok", "admin", "Admin", LocalDateTime.now())
                )));

        AdminDashboardDTO dash = service.getDashboard();
        assertThat(dash.totalVoluntarias()).isEqualTo(2);
        assertThat(dash.voluntariasAtivas()).isEqualTo(2);
        assertThat(dash.onlineAgora()).isEqualTo(1);
        assertThat(dash.acoesHoje()).isEqualTo(14L);
        assertThat(dash.contasInativas60Dias()).isEqualTo(1);
        assertThat(dash.atividadeRecente()).hasSize(1);

        List<RolePresetDTO> presets = service.listRolePresets();
        assertThat(presets).hasSize(4);
        assertThat(presets.stream().filter(p -> p.code().equals("ADMINISTRADORA")).findFirst().orElseThrow().usuariosCount()).isEqualTo(1);
        assertThat(presets.stream().filter(p -> p.code().equals("VOLUNTARIA_ONG")).findFirst().orElseThrow().usuariosCount()).isEqualTo(1);
    }

    private void mockUserRoles(UserResource res, List<RoleRepresentation> roles) {
        var mapping = mock(RoleMappingResource.class);
        var scope = mock(RoleScopeResource.class);
        when(res.roles()).thenReturn(mapping);
        when(mapping.realmLevel()).thenReturn(scope);
        when(scope.listAll()).thenReturn(roles);
    }
}
