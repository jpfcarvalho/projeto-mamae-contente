package com.projeto.mamaecontente.admin;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class UserDTO {
    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private List<String> roles;
    private boolean online;
    private int activeSessionsCount;
    private LocalDateTime lastLoginAt;
    private LocalDateTime lastAccessAt;
    private String presetName;
    private List<UserSessionDTO> activeSessions = Collections.emptyList();

    public UserDTO() {}

    public UserDTO(String id, String username, String email, String firstName, String lastName, boolean enabled, List<String> roles) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.enabled = enabled;
        this.roles = roles;
        this.presetName = RolePresetCatalog.detectPresetName(roles);
    }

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
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public int getActiveSessionsCount() { return activeSessionsCount; }
    public void setActiveSessionsCount(int activeSessionsCount) { this.activeSessionsCount = activeSessionsCount; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public LocalDateTime getLastAccessAt() { return lastAccessAt; }
    public void setLastAccessAt(LocalDateTime lastAccessAt) { this.lastAccessAt = lastAccessAt; }
    public String getPresetName() { return presetName; }
    public void setPresetName(String presetName) { this.presetName = presetName; }
    public List<UserSessionDTO> getActiveSessions() { return activeSessions; }
    public void setActiveSessions(List<UserSessionDTO> activeSessions) { this.activeSessions = activeSessions; }
}
