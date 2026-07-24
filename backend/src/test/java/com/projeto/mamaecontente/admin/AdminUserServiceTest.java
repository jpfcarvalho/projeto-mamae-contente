package com.projeto.mamaecontente.admin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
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

    private AdminUserService service;

    @BeforeEach
    void setUp() {
        service = spy(new AdminUserService("http://localhost", "test", "client", "secret"));
        doReturn(keycloak).when(service).getKeycloak();
    }

    private void mockRealm() {
        lenient().when(keycloak.realm(anyString())).thenReturn(realmResource);
        lenient().when(realmResource.users()).thenReturn(usersResource);
    }

    @Test
    void listUsers_shouldReturnList() {
        mockRealm();
        UserRepresentation user = new UserRepresentation();
        user.setId("123");
        user.setUsername("test");
        user.setEnabled(true);
        when(usersResource.list()).thenReturn(List.of(user));
        var rolesResource = mock(RoleMappingResource.class);
        var roleScopeResource = mock(RoleScopeResource.class);
        when(userResource.roles()).thenReturn(rolesResource);
        when(rolesResource.realmLevel()).thenReturn(roleScopeResource);
        when(roleScopeResource.listAll()).thenReturn(List.of());
        when(usersResource.get("123")).thenReturn(userResource);

        List<UserDTO> result = service.listUsers();
        assertEquals(1, result.size());
        assertEquals("test", result.get(0).getUsername());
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
    void createUser_shouldReturnUserDTO() {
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
    }

    @Test
    void deleteUser_shouldNotThrow() {
        mockRealm();
        when(usersResource.get("123")).thenReturn(userResource);
        doNothing().when(userResource).remove();

        assertDoesNotThrow(() -> service.deleteUser("123"));
    }
}
