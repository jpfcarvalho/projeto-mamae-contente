package com.projeto.mamaecontente.admin;

import com.projeto.mamaecontente.audit.AuditEntryDTO;
import com.projeto.mamaecontente.audit.AuditService;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.EventRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.UserSessionRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class AdminUserService {

    private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);
    private static final ZoneId APP_ZONE = ZoneId.of("America/Sao_Paulo");

    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final AuditService auditService;

    @Autowired
    public AdminUserService(
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret,
            AuditService auditService) {
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.auditService = auditService;
    }

    public AdminUserService(String serverUrl, String realm, String clientId, String clientSecret) {
        this(serverUrl, realm, clientId, clientSecret, null);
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
        try (Keycloak keycloak = getKeycloak()) {
            List<UserRepresentation> users = keycloak.realm(realmName()).users().list();
            return users.stream().map(u -> toDTO(keycloak, u)).toList();
        }
    }

    public UserDTO createUser(String username, String email, String firstName, String lastName, String password) {
        try (Keycloak keycloak = getKeycloak()) {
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

            String userId;
            try (Response response = keycloak.realm(realmName()).users().create(user)) {
                if (response.getLocation() == null || response.getLocation().getPath() == null) {
                    throw new RuntimeException("Falha ao criar usuário: response sem location (status=" + response.getStatus() + ")");
                }
                userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            }
            UserDTO created = fetchUser(keycloak, userId);
            recordAudit("CRIOU_USUARIO", "USUARIO", userId, formatUserLabel(created),
                    "Voluntário criado (" + created.getUsername() + ")");
            return created;
        }
    }

    public UserDTO getUser(String userId) {
        try (Keycloak keycloak = getKeycloak()) {
            return fetchUser(keycloak, userId);
        }
    }

    private UserDTO fetchUser(Keycloak keycloak, String userId) {
        UserRepresentation user = keycloak.realm(realmName()).users().get(userId).toRepresentation();
        return toDTO(keycloak, user);
    }

    public UserDTO updateUser(String userId, String email, String firstName, String lastName, boolean enabled) {
        try (Keycloak keycloak = getKeycloak()) {
            UserRepresentation user = keycloak.realm(realmName()).users().get(userId).toRepresentation();
            if (email != null) user.setEmail(email);
            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            user.setEnabled(enabled);
            keycloak.realm(realmName()).users().get(userId).update(user);
            UserDTO updated = fetchUser(keycloak, userId);
            recordAudit("EDITOU_USUARIO", "USUARIO", userId, formatUserLabel(updated),
                    "Conta " + (enabled ? "ativa" : "desativada"));
            return updated;
        }
    }

    public void deleteUser(String userId) {
        try (Keycloak keycloak = getKeycloak()) {
            String label = resolveUserLabelSafe(keycloak, userId);
            keycloak.realm(realmName()).users().get(userId).remove();
            recordAudit("EXCLUIU_USUARIO", "USUARIO", userId, label, "Conta removida do Keycloak");
        }
    }

    public void assignRoles(String userId, List<String> roles) {
        try (Keycloak keycloak = getKeycloak()) {
            Set<String> targetSet = roles == null
                    ? Collections.emptySet()
                    : roles.stream()
                            .filter(r -> r != null && !r.isBlank())
                            .collect(java.util.stream.Collectors.toSet());

            List<RoleRepresentation> currentRoles = keycloak.realm(realmName()).users()
                    .get(userId).roles().realmLevel().listAll();
            Set<String> currentNames = currentRoles.stream()
                    .map(RoleRepresentation::getName)
                    .collect(java.util.stream.Collectors.toSet());

            List<RoleRepresentation> toAdd = targetSet.stream()
                    .filter(roleName -> !currentNames.contains(roleName))
                    .map(roleName -> keycloak.realm(realmName()).roles().get(roleName).toRepresentation())
                    .toList();

            List<RoleRepresentation> toRemove = currentRoles.stream()
                    .filter(r -> RolePresetCatalog.MANAGED_ROLES.contains(r.getName()))
                    .filter(r -> !targetSet.contains(r.getName()))
                    .toList();

            // Adiciona antes de remover para evitar deixar o usuário sem acesso em caso de erro no add
            if (!toAdd.isEmpty()) {
                keycloak.realm(realmName()).users().get(userId).roles().realmLevel().add(toAdd);
            }
            if (!toRemove.isEmpty()) {
                keycloak.realm(realmName()).users().get(userId).roles().realmLevel().remove(toRemove);
            }

            String presetName = RolePresetCatalog.detectPresetName(List.copyOf(targetSet));
            String label = resolveUserLabelSafe(keycloak, userId);
            recordAudit("ALTEROU_PERFIL", "PERFIL", userId, label,
                    "Perfil atualizado para " + presetName + " (" + targetSet.size() + " permissões)");
        }
    }

    public List<String> getUserRoles(String userId) {
        try (Keycloak keycloak = getKeycloak()) {
            return fetchUserRoles(keycloak, userId);
        }
    }

    public void resetPassword(String userId, String newPassword) {
        try (Keycloak keycloak = getKeycloak()) {
            CredentialRepresentation cred = new CredentialRepresentation();
            cred.setType(CredentialRepresentation.PASSWORD);
            cred.setValue(newPassword);
            cred.setTemporary(false);
            keycloak.realm(realmName()).users().get(userId).resetPassword(cred);
            String label = resolveUserLabelSafe(keycloak, userId);
            recordAudit("RESETOU_SENHA", "USUARIO", userId, label, "Senha redefinida pelo administrador");
        }
    }

    public void revokeSessions(String userId) {
        try (Keycloak keycloak = getKeycloak()) {
            String label = resolveUserLabelSafe(keycloak, userId);
            keycloak.realm(realmName()).users().get(userId).logout();
            recordAudit("REVOGOU_SESSAO", "SESSAO", userId, "Sessão Keycloak: " + label,
                    "Sessão encerrada manualmente pelo painel administrativo");
        }
    }

    public List<RolePresetDTO> listRolePresets() {
        List<UserDTO> users = listUsers();
        Map<String, Integer> counts = new HashMap<>();
        for (UserDTO u : users) {
            String preset = u.getPresetName() != null ? u.getPresetName() : RolePresetCatalog.detectPresetName(u.getRoles());
            counts.merge(preset, 1, Integer::sum);
        }
        return RolePresetCatalog.basePresets().stream()
                .map(p -> new RolePresetDTO(
                        p.code(), p.nome(), p.descricao(), p.roles(),
                        p.permissoesAmigaveis(), p.permissoesBloqueadas(),
                        counts.getOrDefault(p.nome(), 0)
                ))
                .toList();
    }

    public AdminDashboardDTO getDashboard() {
        List<UserDTO> users = listUsers();
        int total = users.size();
        int active = (int) users.stream().filter(UserDTO::isEnabled).count();
        int online = (int) users.stream().filter(UserDTO::isOnline).count();

        LocalDateTime threshold60Days = LocalDateTime.now(APP_ZONE).minusDays(60);
        int inactive60Days = (int) users.stream()
                .filter(UserDTO::isEnabled)
                .filter(u -> !u.isOnline())
                .filter(u -> u.getLastLoginAt() != null && u.getLastLoginAt().isBefore(threshold60Days))
                .count();

        long acoesHoje = auditService != null ? auditService.contarAcoesHoje() : 0L;
        List<AuditEntryDTO> recent = auditService != null
                ? auditService.listarAuditoria("TODOS", null, null, 0, 5).getContent()
                : Collections.emptyList();

        return new AdminDashboardDTO(total, active, online, acoesHoje, inactive60Days, recent);
    }

    private UserDTO toDTO(Keycloak keycloak, UserRepresentation user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEnabled(Boolean.TRUE.equals(user.isEnabled()));

        List<String> roles = fetchUserRoles(keycloak, user.getId());
        dto.setRoles(roles);
        dto.setPresetName(RolePresetCatalog.detectPresetName(roles));

        List<UserSessionDTO> sessions = fetchActiveSessions(keycloak, user.getId());
        dto.setActiveSessions(sessions);
        dto.setActiveSessionsCount(sessions.size());
        dto.setOnline(!sessions.isEmpty());

        LocalDateTime lastAccess = sessions.stream()
                .map(UserSessionDTO::lastAccessAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        dto.setLastAccessAt(lastAccess);

        LocalDateTime lastLogin = fetchLastLogin(keycloak, user.getId());
        if (lastLogin == null) {
            lastLogin = sessions.stream()
                    .map(UserSessionDTO::startedAt)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null);
        }
        dto.setLastLoginAt(lastLogin);
        return dto;
    }

    private List<String> fetchUserRoles(Keycloak keycloak, String userId) {
        try {
            return keycloak.realm(realmName()).users().get(userId).roles().realmLevel().listAll()
                    .stream().map(RoleRepresentation::getName).toList();
        } catch (Exception e) {
            log.warn("Falha ao buscar roles do usuário {}: {}", userId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<UserSessionDTO> fetchActiveSessions(Keycloak keycloak, String userId) {
        try {
            List<UserSessionRepresentation> raw = keycloak.realm(realmName()).users().get(userId).getUserSessions();
            if (raw == null || raw.isEmpty()) {
                return Collections.emptyList();
            }
            return raw.stream().map(s -> new UserSessionDTO(
                    s.getId(),
                    s.getIpAddress(),
                    toLocalDateTime(s.getStart()),
                    toLocalDateTime(s.getLastAccess()),
                    s.getClients() != null ? List.copyOf(s.getClients().values()) : Collections.emptyList()
            )).toList();
        } catch (Exception e) {
            log.warn("Falha ao buscar sessões ativas do usuário {}: {}", userId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private LocalDateTime fetchLastLogin(Keycloak keycloak, String userId) {
        try {
            List<EventRepresentation> events = keycloak.realm(realmName())
                    .getEvents(List.of("LOGIN"), null, userId, null, null, null, 0, 1);
            if (events == null || events.isEmpty()) {
                return null;
            }
            return toLocalDateTime(events.get(0).getTime());
        } catch (Exception e) {
            log.warn("Eventos de LOGIN indisponíveis para usuário {} (verifique role view-events e eventsEnabled no Keycloak): {}",
                    userId, e.getMessage());
            return null;
        }
    }

    private LocalDateTime toLocalDateTime(long epochMillis) {
        if (epochMillis <= 0L) return null;
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), APP_ZONE);
    }

    private String resolveUserLabelSafe(Keycloak keycloak, String userId) {
        try {
            UserRepresentation rep = keycloak.realm(realmName()).users().get(userId).toRepresentation();
            if (rep != null) {
                String full = ((rep.getFirstName() != null ? rep.getFirstName() : "") + " "
                        + (rep.getLastName() != null ? rep.getLastName() : "")).trim();
                if (!full.isEmpty()) return full;
                if (rep.getUsername() != null && !rep.getUsername().isBlank()) return rep.getUsername();
            }
        } catch (Exception ignored) {
            // fallback to userId
        }
        return userId;
    }

    private String formatUserLabel(UserDTO user) {
        String full = ((user.getFirstName() != null ? user.getFirstName() : "") + " "
                + (user.getLastName() != null ? user.getLastName() : "")).trim();
        return !full.isEmpty() ? full : user.getUsername();
    }

    private void recordAudit(String action, String targetEntity, String targetId, String targetLabel, String details) {
        if (auditService == null) return;
        try {
            auditService.registrarEventoAdmin(action, targetEntity, targetId, targetLabel, details);
        } catch (Exception e) {
            log.warn("Falha ao registrar evento de auditoria {}: {}", action, e.getMessage());
        }
    }
}
