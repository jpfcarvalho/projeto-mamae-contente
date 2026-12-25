package com.projeto.mamaecontente.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.dto.ArtesanatoDTO;
import com.projeto.mamaecontente.service.ArtesanatoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ArtesanatoController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                OAuth2ResourceServerAutoConfiguration.class
        })
public class ArtesanatoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArtesanatoService artesanatoService;

    @MockitoBean
    private KeycloakRoleConverter keycloakRoleConverter;

    @Autowired
    private ObjectMapper objectMapper;

    private ArtesanatoDTO artesanatoDTO;

    @BeforeEach
    void setUp() {
        artesanatoDTO = new ArtesanatoDTO(1L, "Produto 1", "Descricao 1",
                BigDecimal.TEN, 5, "");
    }

    @Test
    void shouldReturnListOfArtesanatoDTO() throws Exception {
        Page<ArtesanatoDTO> page = new PageImpl<>(Collections.singletonList(artesanatoDTO));
        when(artesanatoService.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/artesanatos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Produto 1"));
    }

    @Test
    void shouldReturnArtesanatoDTO() throws Exception {
        when(artesanatoService.buscarPorId(1L)).thenReturn(artesanatoDTO);

        mockMvc.perform(get("/api/artesanatos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Produto 1"));
    }

    @Test
    void shouldSaveReturnArtesanatoDTO() throws Exception {
        when(artesanatoService.salvar(any(ArtesanatoDTO.class))).thenReturn(artesanatoDTO);

        mockMvc.perform(post("/api/artesanatos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(artesanatoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Produto 1"));
    }

    @Test
    void shouldUpdateReturnArtesanatoDTO() throws Exception {
        when(artesanatoService.atualizar(any(Long.class), any(ArtesanatoDTO.class))).thenReturn(artesanatoDTO);

        mockMvc.perform(put("/api/artesanatos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(artesanatoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Produto 1"));
    }

    @Test
    void shouldReturnUnprocessableEntityWhenUpdatingInvalidArtesanato() throws Exception {
        ArtesanatoDTO invalidDto = new ArtesanatoDTO(1L, "", "Descricao 1",
                new BigDecimal("-5.00"), -1, "");

        mockMvc.perform(put("/api/artesanatos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.errors.preco").exists())
                .andExpect(jsonPath("$.errors.quantidade").exists());
    }

    @Test
    void shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/artesanatos/1"))
                .andExpect(status().isNoContent());
    }
}
