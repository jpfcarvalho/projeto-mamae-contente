package com.projeto.mamaecontente.admin;

import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

@Service
public class AdminUserService {

    private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);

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

    protected Keycloak getKeycloak() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .grantType(org.keycloak.OAuth2Constants.CLIENT_CREDENTIALS)
                .build();
    }

    private String realmName() {
        return realm;
    }

    public List<UserDTO> listUsers() {
        Keycloak keycloak = getKeycloak();
        List<UserRepresentation> users = keycloak.realm(realmName()).users().list();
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

        Response response = keycloak.realm(realmName()).users().create(user);
        if (response.getLocation() == null || response.getLocation().getPath() == null) {
            throw new RuntimeException("Falha ao criar usuário: response sem location");
        }
        String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
        return getUser(userId);
    }

    public UserDTO getUser(String userId) {
        Keycloak keycloak = getKeycloak();
        UserRepresentation user = keycloak.realm(realmName()).users().get(userId).toRepresentation();
        return toDTO(user);
    }

    public UserDTO updateUser(String userId, String email, String firstName, String lastName, boolean enabled) {
        Keycloak keycloak = getKeycloak();
        UserRepresentation user = keycloak.realm(realmName()).users().get(userId).toRepresentation();
        if (email != null) user.setEmail(email);
        if (firstName != null) user.setFirstName(firstName);
        if (lastName != null) user.setLastName(lastName);
        user.setEnabled(enabled);
        keycloak.realm(realmName()).users().get(userId).update(user);
        return getUser(userId);
    }

    public void deleteUser(String userId) {
        Keycloak keycloak = getKeycloak();
        keycloak.realm(realmName()).users().get(userId).remove();
    }

    public void assignRoles(String userId, List<String> roles) {
        Keycloak keycloak = getKeycloak();
        List<RoleRepresentation> realmRoles = roles.stream()
                .map(role -> keycloak.realm(realmName()).roles().get(role).toRepresentation())
                .toList();
        keycloak.realm(realmName()).users().get(userId).roles().realmLevel().add(realmRoles);
    }

    public List<String> getUserRoles(String userId) {
        Keycloak keycloak = getKeycloak();
        return keycloak.realm(realmName()).users().get(userId).roles().realmLevel().listAll()
                .stream().map(RoleRepresentation::getName).toList();
    }

    public void resetPassword(String userId, String newPassword) {
        Keycloak keycloak = getKeycloak();
        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setType(CredentialRepresentation.PASSWORD);
        cred.setValue(newPassword);
        cred.setTemporary(false);
        keycloak.realm(realmName()).users().get(userId).resetPassword(cred);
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
            log.warn("Falha ao buscar roles do usuário {}: {}", user.getId(), e.getMessage(), e);
            dto.setRoles(Collections.emptyList());
        }
        return dto;
    }
}
