package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import com.projeto.mamaecontente.config.SecurityConfig;
import com.projeto.mamaecontente.service.ArtesanatoService;
import com.projeto.mamaecontente.service.CaixaService;
import com.projeto.mamaecontente.service.DoacaoFinanceiraService;
import com.projeto.mamaecontente.service.EventoBazarService;
import com.projeto.mamaecontente.service.ItemDoacaoService;
import com.projeto.mamaecontente.service.StorageService;
import com.projeto.mamaecontente.service.VendaService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ArtesanatoController.class,
        EventoBazarController.class,
        VendaController.class,
        VendaAvulsaController.class,
        VendaQueryController.class,
        CaixaController.class,
        DoacaoFinanceiraController.class,
        ItemDoacaoController.class,
        ImageController.class
}, excludeAutoConfiguration = {
        SecurityAutoConfiguration.class,
        OAuth2ResourceServerAutoConfiguration.class
})
@Import({SecurityConfig.class, KeycloakRoleConverter.class})
class ComercialRbacSecurityTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        JwtDecoder jwtDecoder() {
            return Mockito.mock(JwtDecoder.class);
        }
    }

    private static final String VENDA_JSON =
            "{\"formaPagamento\":\"PIX\",\"itens\":[{\"artesanatoId\":1,\"quantidade\":1,\"precoPraticado\":10}]}";
    private static final String DOACAO_FINANCEIRA_JSON =
            "{\"valor\":100,\"formaPagamento\":\"PIX\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArtesanatoService artesanatoService;
    @MockitoBean
    private EventoBazarService eventoBazarService;
    @MockitoBean
    private VendaService vendaService;
    @MockitoBean
    private CaixaService caixaService;
    @MockitoBean
    private DoacaoFinanceiraService doacaoFinanceiraService;
    @MockitoBean
    private ItemDoacaoService itemDoacaoService;
    @MockitoBean
    private StorageService storageService;

    // ---------- Artesanato ----------

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void listarArtesanatos_semVisualizar_deveNegar() throws Exception {
        mockMvc.perform(get("/api/artesanatos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_ARTESANATO_VISUALIZAR")
    void listarArtesanatos_comVisualizar_devePermitir() throws Exception {
        when(artesanatoService.listar(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        mockMvc.perform(get("/api/artesanatos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_ARTESANATO_VISUALIZAR")
    void deletarArtesanato_semExcluir_deveNegar() throws Exception {
        mockMvc.perform(delete("/api/artesanatos/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_ARTESANATO_EXCLUIR")
    void deletarArtesanato_comExcluir_devePermitir() throws Exception {
        mockMvc.perform(delete("/api/artesanatos/1"))
                .andExpect(status().isNoContent());
    }

    // ---------- EventoBazar ----------

    @Test
    @WithMockUser(roles = "ONG")
    void listarEventos_semVisualizarBazar_deveNegar() throws Exception {
        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_BAZAR_VISUALIZAR")
    void listarEventos_comVisualizarBazar_devePermitir() throws Exception {
        when(eventoBazarService.listarTodos(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_BAZAR_VISUALIZAR")
    void atualizarStatusEvento_semCadastrar_deveNegar() throws Exception {
        mockMvc.perform(patch("/api/eventos/1/status").param("status", "FINALIZADO"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_BAZAR_CADASTRAR")
    void atualizarStatusEvento_comCadastrar_devePermitir() throws Exception {
        mockMvc.perform(patch("/api/eventos/1/status").param("status", "FINALIZADO"))
                .andExpect(status().isOk());
    }

    // ---------- Vendas ----------

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void listarVendasPorEvento_semVisualizar_deveNegar() throws Exception {
        mockMvc.perform(get("/api/eventos/1/vendas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_VENDA_VISUALIZAR")
    void listarVendasPorEvento_comVisualizar_devePermitir() throws Exception {
        when(vendaService.listarVendasPorEvento(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/eventos/1/vendas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_VENDA_VISUALIZAR")
    void realizarVendaPdv_semRealizar_deveNegar() throws Exception {
        mockMvc.perform(post("/api/eventos/1/vendas")
                        .contentType(MediaType.APPLICATION_JSON).content(VENDA_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_PDV_REALIZAR")
    void realizarVendaPdv_comRealizar_devePermitir() throws Exception {
        mockMvc.perform(post("/api/eventos/1/vendas")
                        .contentType(MediaType.APPLICATION_JSON).content(VENDA_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_PDV_REALIZAR")
    void realizarVendaAvulsa_semRealizarAvulsa_deveNegar() throws Exception {
        mockMvc.perform(post("/api/vendas/avulsas")
                        .contentType(MediaType.APPLICATION_JSON).content(VENDA_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_VENDA_AVULSA_REALIZAR")
    void realizarVendaAvulsa_comRealizarAvulsa_devePermitir() throws Exception {
        mockMvc.perform(post("/api/vendas/avulsas")
                        .contentType(MediaType.APPLICATION_JSON).content(VENDA_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_PDV_REALIZAR")
    void deletarVenda_semExcluir_deveNegar() throws Exception {
        mockMvc.perform(delete("/api/vendas/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_VENDA_EXCLUIR")
    void deletarVenda_comExcluir_devePermitir() throws Exception {
        mockMvc.perform(delete("/api/vendas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void atualizarPagamento_semPapelComercial_deveNegar() throws Exception {
        mockMvc.perform(patch("/api/vendas/1/pagamento").param("status", "PAGO"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_FIADO_CADASTRAR")
    void atualizarPagamento_comFiadoCadastrar_devePermitir() throws Exception {
        mockMvc.perform(patch("/api/vendas/1/pagamento").param("status", "PAGO"))
                .andExpect(status().isOk());
    }

    // ---------- Caixa / DoacaoFinanceira ----------

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void consolidadoCaixa_semVisualizar_deveNegar() throws Exception {
        mockMvc.perform(get("/api/caixa/consolidado"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_CAIXA_VISUALIZAR")
    void consolidadoCaixa_comVisualizar_devePermitir() throws Exception {
        mockMvc.perform(get("/api/caixa/consolidado"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_CAIXA_VISUALIZAR")
    void criarDoacaoFinanceira_semLancar_deveNegar() throws Exception {
        mockMvc.perform(post("/api/doacoes-financeiras")
                        .contentType(MediaType.APPLICATION_JSON).content(DOACAO_FINANCEIRA_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_CAIXA_LANCAR")
    void criarDoacaoFinanceira_comLancar_devePermitir() throws Exception {
        mockMvc.perform(post("/api/doacoes-financeiras")
                        .contentType(MediaType.APPLICATION_JSON).content(DOACAO_FINANCEIRA_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_CAIXA_LANCAR")
    void deletarDoacaoFinanceira_semExcluir_deveNegar() throws Exception {
        mockMvc.perform(delete("/api/doacoes-financeiras/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR")
    void deletarDoacaoFinanceira_comExcluir_devePermitir() throws Exception {
        mockMvc.perform(delete("/api/doacoes-financeiras/1"))
                .andExpect(status().isNoContent());
    }

    // ---------- ItemDoacao (ONG) ----------

    @Test
    @WithMockUser(roles = "COMERCIAL")
    void listarItemDoacao_semOng_deveNegar() throws Exception {
        mockMvc.perform(get("/api/doacoes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void listarItemDoacao_comOng_devePermitir() throws Exception {
        when(itemDoacaoService.listarTodos(eq(null), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        mockMvc.perform(get("/api/doacoes"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ONG")
    void deletarItemDoacao_semExcluir_deveNegar() throws Exception {
        mockMvc.perform(delete("/api/doacoes/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ONG_ITEMDOACAO_EXCLUIR")
    void deletarItemDoacao_comExcluir_devePermitir() throws Exception {
        mockMvc.perform(delete("/api/doacoes/1"))
                .andExpect(status().isNoContent());
    }

    // ---------- Upload ----------

    @Test
    @WithMockUser(roles = "ONG_KIT_MONTAR")
    void upload_semCadastrarArtesanatoOuItem_deveNegar() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", "x".getBytes());
        mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COMERCIAL_ARTESANATO_CADASTRAR")
    void upload_comCadastrarArtesanato_devePermitir() throws Exception {
        when(storageService.upload(any())).thenReturn("http://img/test.png");
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", "x".getBytes());
        mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isOk());
    }
}
