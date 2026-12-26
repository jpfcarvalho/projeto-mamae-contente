package com.projeto.mamaecontente.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock private AuditQueryGateway enversGateway;
    @Mock private AdminAuditEventRepository adminEventRepository;

    private AuditService service;

    @BeforeEach
    void setUp() {
        service = new AuditService(enversGateway, adminEventRepository);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listarAuditoria_shouldMergeSortFilterAndPaginate() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 25, 14, 30);

        AuditEntryDTO vendaEntry = new AuditEntryDTO(
                "ENV-1-VENDA-142", "VENDAS", "CRIOU", "Venda", "142",
                "Venda #142", "Total: R$ 85,00 • PIX", "maria", "Maria Silva", now.minusMinutes(5));
        AuditEntryDTO ongEntry = new AuditEntryDTO(
                "ENV-2-ITEMDOACAO-3", "ONG", "EDITOU", "ItemDoacao", "3",
                "Item Doação: Fralda RN", "Quantidade: 18 > 15 (-3)", "ana", "Ana Paula", now.minusMinutes(20));

        AdminAuditEvent adminEvent = AdminAuditEvent.builder()
                .id(10L)
                .occurredAt(now)
                .actorUsername("joao.admin")
                .actorName("João Admin")
                .action("REVOGOU_SESSAO")
                .targetEntity("SESSAO")
                .targetId("user-9")
                .targetLabel("Sessão Keycloak: Carla Mendes")
                .details("Sessão encerrada manualmente")
                .build();

        when(enversGateway.findRecentEnversEntries(anyInt())).thenReturn(List.of(vendaEntry, ongEntry));
        when(adminEventRepository.findTop200ByOrderByOccurredAtDesc()).thenReturn(List.of(adminEvent));

        Page<AuditEntryDTO> all = service.listarAuditoria("TODOS", null, null, 0, 20);
        assertThat(all.getTotalElements()).isEqualTo(3);
        assertThat(all.getContent().get(0).id()).isEqualTo("ADM-10");
        assertThat(all.getContent().get(0).acao()).isEqualTo("REVOGOU");
        assertThat(all.getContent().get(1).id()).isEqualTo("ENV-1-VENDA-142");
        assertThat(all.getContent().get(2).id()).isEqualTo("ENV-2-ITEMDOACAO-3");

        Page<AuditEntryDTO> onlyOng = service.listarAuditoria("ONG", "EDITOU", "fralda", 0, 10);
        assertThat(onlyOng.getTotalElements()).isEqualTo(1);
        assertThat(onlyOng.getContent().get(0).entidadeId()).isEqualTo("3");

        Page<AuditEntryDTO> page2 = service.listarAuditoria(null, null, null, 1, 2);
        assertThat(page2.getContent()).hasSize(1);
        assertThat(page2.getTotalElements()).isEqualTo(3);
    }

    @Test
    void registrarEventoAdmin_shouldPersistCurrentActorAndEvent() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("joao.admin", "N/A", List.of()));
        when(adminEventRepository.save(any(AdminAuditEvent.class))).thenAnswer(inv -> {
            AdminAuditEvent ev = inv.getArgument(0);
            ev.setId(99L);
            return ev;
        });

        AdminAuditEvent saved = service.registrarEventoAdmin(
                "REVOGOU_SESSAO", "SESSAO", "u-1", "Maria Silva", "Encerramento manual");

        assertThat(saved.getId()).isEqualTo(99L);
        assertThat(saved.getActorUsername()).isEqualTo("joao.admin");
        assertThat(saved.getAction()).isEqualTo("REVOGOU_SESSAO");
        verify(adminEventRepository).save(any(AdminAuditEvent.class));
    }

    @Test
    void contarAcoesHoje_shouldSumEnversAndAdminEvents() {
        when(enversGateway.countEnversRevisionsSince(any(LocalDateTime.class))).thenReturn(19L);
        when(adminEventRepository.countByOccurredAtGreaterThanEqual(any(LocalDateTime.class))).thenReturn(9L);

        assertThat(service.contarAcoesHoje()).isEqualTo(28L);
    }
}
