package com.projeto.mamaecontente.audit;

import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuditController.class)
@Import({SecurityConfig.class, KeycloakRoleConverter.class})
class AuditControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AuditService auditService;
    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarAuditoria_asAdmin_shouldReturn200WithPage() throws Exception {
        AuditEntryDTO entry = new AuditEntryDTO(
                "ENV-1-VENDA-142", "VENDAS", "CRIOU", "Venda", "142",
                "Venda #142", "Total: R$ 85,00 • PIX", "maria", "Maria Silva",
                LocalDateTime.of(2026, 12, 25, 14, 22));

        when(auditService.listarAuditoria("VENDAS", null, null, 0, 20))
                .thenReturn(new PageImpl<>(List.of(entry), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/admin/audit").param("modulo", "VENDAS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("ENV-1-VENDA-142"))
                .andExpect(jsonPath("$.content[0].acao").value("CRIOU"))
                .andExpect(jsonPath("$.content[0].autorNome").value("Maria Silva"));
    }

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void listarAuditoria_asComercial_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void listarAuditoria_asOng_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarAuditoria_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isUnauthorized());
    }
}
