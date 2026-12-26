package com.projeto.mamaecontente.admin;

import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AdminGovernanceController.class, AdminUserController.class})
@Import({SecurityConfig.class, KeycloakRoleConverter.class})
class AdminGovernanceControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AdminUserService adminUserService;
    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getDashboard_asAdmin_shouldReturn200() throws Exception {
        when(adminUserService.getDashboard()).thenReturn(
                new AdminDashboardDTO(12, 11, 3, 28L, 2, List.of()));

        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVoluntarias").value(12))
                .andExpect(jsonPath("$.onlineAgora").value(3))
                .andExpect(jsonPath("$.acoesHoje").value(28))
                .andExpect(jsonPath("$.contasInativas60Dias").value(2));
    }

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void getDashboard_asComercial_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void getDashboard_asOng_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getDashboard_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listRolePresets_asAdmin_shouldReturn200() throws Exception {
        when(adminUserService.listRolePresets()).thenReturn(RolePresetCatalog.basePresets());

        mockMvc.perform(get("/api/admin/roles/presets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("ADMINISTRADORA"))
                .andExpect(jsonPath("$[2].code").value("CAIXA_PDV"));
    }

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void listRolePresets_asComercial_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/roles/presets"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void listRolePresets_asOng_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/roles/presets"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listRolePresets_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/admin/roles/presets"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void revokeSessions_asAdmin_shouldReturn204() throws Exception {
        mockMvc.perform(post("/api/admin/users/u-123/logout"))
                .andExpect(status().isNoContent());

        verify(adminUserService).revokeSessions("u-123");
    }

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void revokeSessions_asComercial_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/admin/users/u-123/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void revokeSessions_asOng_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/admin/users/u-123/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void revokeSessions_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/admin/users/u-123/logout"))
                .andExpect(status().isUnauthorized());
    }
}
