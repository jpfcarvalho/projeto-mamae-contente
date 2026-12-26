package com.projeto.mamaecontente.audit;

import com.projeto.mamaecontente.TestcontainersConfiguration;
import com.projeto.mamaecontente.model.Artesanato;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(EnversAuditQueryGateway.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AuditEnversIntegrationTest extends TestcontainersConfiguration {

    @Autowired private ArtesanatoRepository artesanatoRepository;
    @Autowired private EnversAuditQueryGateway enversGateway;
    @Autowired private TransactionTemplate txTemplate;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldValidateSchemaAndAuditCreateUpdateDeleteLifecycleInOracle() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("maria.silva", "N/A", List.of()));

        LocalDateTime before = LocalDateTime.now().minusSeconds(5);

        Long id = txTemplate.execute(status -> {
            Artesanato item = Artesanato.builder()
                    .nome("Manta Audit Test")
                    .descricao("Teste Envers Oracle")
                    .preco(new BigDecimal("50.00"))
                    .quantidade(5)
                    .build();
            return artesanatoRepository.save(item).getId();
        });
        assertThat(id).isNotNull();

        txTemplate.executeWithoutResult(status -> {
            Artesanato item = artesanatoRepository.findById(id).orElseThrow();
            item.setQuantidade(3);
            item.setPreco(new BigDecimal("65.00"));
            artesanatoRepository.save(item);
        });

        txTemplate.executeWithoutResult(status -> artesanatoRepository.deleteById(id));

        List<AuditEntryDTO> entries = enversGateway.findRecentEnversEntries(20).stream()
                .filter(e -> "Artesanato".equals(e.entidade()) && id.toString().equals(e.entidadeId()))
                .toList();

        assertThat(entries).hasSize(3);
        assertThat(entries.get(0).acao()).isEqualTo("EXCLUIU");
        assertThat(entries.get(0).titulo()).isEqualTo("Artesanato: Manta Audit Test");
        assertThat(entries.get(1).acao()).isEqualTo("EDITOU");
        assertThat(entries.get(1).resumoDiff()).contains("Estoque: 5 > 3").contains("Preço:");
        assertThat(entries.get(1).autorUsername()).isEqualTo("maria.silva");
        assertThat(entries.get(2).acao()).isEqualTo("CRIOU");

        assertThat(enversGateway.countEnversRevisionsSince(before)).isGreaterThanOrEqualTo(3L);
    }
}
