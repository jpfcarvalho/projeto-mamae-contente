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

    @PostMapping("/{id}/logout")
    public ResponseEntity<Void> revokeSessions(@PathVariable String id) {
        service.revokeSessions(id);
        return ResponseEntity.noContent().build();
    }

    record CreateUserRequest(String username, String email, String firstName, String lastName, String password) {}
    record UpdateUserRequest(String email, String firstName, String lastName, boolean enabled) {}
}
