package com.projeto.mamaecontente.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.enums.Genero;
import com.projeto.mamaecontente.model.enums.Tamanho;
import com.projeto.mamaecontente.service.ItemDoacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ItemDoacaoController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                OAuth2ResourceServerAutoConfiguration.class
        })
public class ItemDoacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemDoacaoService itemDoacaoService;

    @MockitoBean
    private KeycloakRoleConverter keycloakRoleConverter;

    @Autowired
    private ObjectMapper objectMapper;

    private ItemDoacaoDTO itemDoacaoDTO;

    @BeforeEach
    void setUp() {
        itemDoacaoDTO = new ItemDoacaoDTO(1L, "Body RN", "Roupas",
                Tamanho.RN, Genero.U, 10, "url_foto");
    }

    @Test
    void shouldReturnListOfItemDoacaoDTO() throws Exception {
        Page<ItemDoacaoDTO> page = new PageImpl<>(Collections.singletonList(itemDoacaoDTO));
        when(itemDoacaoService.listarTodos(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/doacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Body RN"));
    }

    @Test
    void shouldReturnItemDoacaoDTO() throws Exception {
        when(itemDoacaoService.buscarPorId(1L)).thenReturn(itemDoacaoDTO);

        mockMvc.perform(get("/api/doacoes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Body RN"));
    }

    @Test
    void shouldSaveReturnItemDoacaoDTO() throws Exception {
        when(itemDoacaoService.salvar(any(ItemDoacaoDTO.class))).thenReturn(itemDoacaoDTO);

        mockMvc.perform(post("/api/doacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemDoacaoDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Body RN"));
    }

    @Test
    void shouldUpdateReturnItemDoacaoDTO() throws Exception {
        when(itemDoacaoService.atualizar(any(Long.class), any(ItemDoacaoDTO.class))).thenReturn(itemDoacaoDTO);

        mockMvc.perform(put("/api/doacoes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemDoacaoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Body RN"));
    }

    @Test
    void shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/doacoes/1"))
                .andExpect(status().isNoContent());
    }
}
