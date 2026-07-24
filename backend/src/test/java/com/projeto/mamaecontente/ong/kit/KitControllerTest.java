package com.projeto.mamaecontente.ong.kit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.enums.StatusKit;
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
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = KitController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                OAuth2ResourceServerAutoConfiguration.class
        })
class KitControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private KitService service;
    @MockitoBean private KeycloakRoleConverter keycloakRoleConverter;

    @Test
    @WithMockUser(roles = "ONG")
    void listarTodos_shouldReturn200() throws Exception {
        when(service.listarTodos(any(Pageable.class))).thenReturn(Page.empty());
        mockMvc.perform(get("/api/ong/kits"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void criar_shouldReturn201() throws Exception {
        KitDTO dto = new KitDTO(1L, 1L, "Maria", null, null, StatusKit.MONTAGEM, LocalDateTime.now(), null, List.of());
        when(service.criar(1L)).thenReturn(dto);
        mockMvc.perform(post("/api/ong/kits?gestanteId=1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void adicionarItem_whenEstoqueInsuficiente_shouldReturn400() throws Exception {
        KitItemDTO itemDto = new KitItemDTO(null, null, 1L, null, 999);
        when(service.adicionarItem(eq(1L), any())).thenThrow(new RegraNegocioException("Estoque insuficiente"));
        mockMvc.perform(post("/api/ong/kits/1/itens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void deletar_shouldReturn204() throws Exception {
        doNothing().when(service).deletar(1L);
        mockMvc.perform(delete("/api/ong/kits/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ONG_KIT_ENTREGAR")
    void entregar_shouldReturn200() throws Exception {
        KitDTO dto = new KitDTO(1L, 1L, "Maria", null, null, StatusKit.ENTREGUE, LocalDateTime.now(), LocalDateTime.now(), List.of());
        when(service.entregar(1L)).thenReturn(dto);
        mockMvc.perform(post("/api/ong/kits/1/entregar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }
}
