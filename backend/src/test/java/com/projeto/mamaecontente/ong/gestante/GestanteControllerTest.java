package com.projeto.mamaecontente.ong.gestante;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = GestanteController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                OAuth2ResourceServerAutoConfiguration.class
        })
class GestanteControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private GestanteService service;
    @MockitoBean private KeycloakRoleConverter keycloakRoleConverter;

    @Test
    @WithMockUser(roles = "ONG")
    void listarTodas_shouldReturn200() throws Exception {
        when(service.listarTodas(any(Pageable.class))).thenReturn(Page.empty());
        mockMvc.perform(get("/api/ong/gestantes"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void buscarPorId_shouldReturn200() throws Exception {
        GestanteDTO dto = new GestanteDTO(1L, "Maria", "Rua A", "119999", LocalDate.of(2026, 12, 25), null, null);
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
        GestanteDTO dto = new GestanteDTO(null, "Nova", "Rua B", "118888", LocalDate.of(2026, 11, 1), null, null);
        GestanteDTO saved = new GestanteDTO(1L, "Nova", "Rua B", "118888", LocalDate.of(2026, 11, 1), null, null);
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
        GestanteDTO dto = new GestanteDTO(null, "Editada", "Rua C", "117777", LocalDate.of(2026, 10, 15), null, null);
        GestanteDTO updated = new GestanteDTO(1L, "Editada", "Rua C", "117777", LocalDate.of(2026, 10, 15), null, null);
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
