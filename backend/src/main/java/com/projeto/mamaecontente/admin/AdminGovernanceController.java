package com.projeto.mamaecontente.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminGovernanceController {

    private final AdminUserService adminUserService;

    public AdminGovernanceController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getDashboard() {
        return ResponseEntity.ok(adminUserService.getDashboard());
    }

    @GetMapping("/roles/presets")
    public ResponseEntity<List<RolePresetDTO>> listRolePresets() {
        return ResponseEntity.ok(adminUserService.listRolePresets());
    }
}
