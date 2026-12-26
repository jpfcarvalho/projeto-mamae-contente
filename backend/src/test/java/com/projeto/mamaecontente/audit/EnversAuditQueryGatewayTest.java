package com.projeto.mamaecontente.audit;

import com.projeto.mamaecontente.model.Artesanato;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.Venda;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.model.enums.StatusKit;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.ong.gestante.Gestante;
import com.projeto.mamaecontente.ong.kit.Kit;
import org.hibernate.envers.RevisionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class EnversAuditQueryGatewayTest {

    @Test
    void mapRevisionType_shouldTranslateToPtBrActions() {
        assertThat(EnversAuditQueryGateway.mapRevisionType(RevisionType.ADD)).isEqualTo("CRIOU");
        assertThat(EnversAuditQueryGateway.mapRevisionType(RevisionType.MOD)).isEqualTo("EDITOU");
        assertThat(EnversAuditQueryGateway.mapRevisionType(RevisionType.DEL)).isEqualTo("EXCLUIU");
        assertThat(EnversAuditQueryGateway.mapRevisionType(null)).isEqualTo("EDITOU");
    }

    @Test
    void buildSummary_shouldFormatArtesanatoBeforeAfterDiff() {
        Artesanato anterior = Artesanato.builder()
                .id(10L).nome("Manta Tricô").preco(new BigDecimal("50.00")).quantidade(5).build();
        Artesanato atual = Artesanato.builder()
                .id(10L).nome("Manta Tricô").preco(new BigDecimal("65.00")).quantidade(4).build();

        String diff = EnversAuditQueryGateway.buildSummary(atual, anterior, RevisionType.MOD);

        assertThat(diff).contains("Estoque: 5 > 4");
        assertThat(diff).contains("Preço:");
        assertThat(EnversAuditQueryGateway.buildTitle(atual, "10")).isEqualTo("Artesanato: Manta Tricô");
    }

    @Test
    void buildSummary_shouldFormatItemDoacaoQuantityDelta() {
        ItemDoacao anterior = ItemDoacao.builder()
                .id(3L).nome("Fralda RN").categoria("Fraldas").quantidadeEstoque(18).build();
        ItemDoacao atual = ItemDoacao.builder()
                .id(3L).nome("Fralda RN").categoria("Fraldas").quantidadeEstoque(15).build();

        String diff = EnversAuditQueryGateway.buildSummary(atual, anterior, RevisionType.MOD);

        assertThat(diff).isEqualTo("Quantidade: 18 > 15 (-3)");
        assertThat(EnversAuditQueryGateway.buildTitle(atual, "3")).isEqualTo("Item Doação: Fralda RN");
    }

    @Test
    void buildSummary_shouldFormatVendaStatusChangeAndCreation() {
        Venda anterior = Venda.builder()
                .id(142L).valorTotal(new BigDecimal("85.00")).formaPagamento(FormaPagamento.PIX)
                .statusPagamento(StatusPagamento.PENDENTE).nomeCliente("Dona Joana").build();
        Venda atual = Venda.builder()
                .id(142L).valorTotal(new BigDecimal("85.00")).formaPagamento(FormaPagamento.PIX)
                .statusPagamento(StatusPagamento.PAGO).nomeCliente("Dona Joana").build();

        assertThat(EnversAuditQueryGateway.buildSummary(atual, anterior, RevisionType.MOD))
                .contains("Status: PENDENTE > PAGO");
        assertThat(EnversAuditQueryGateway.buildSummary(atual, null, RevisionType.ADD))
                .contains("PIX").contains("PAGO").contains("Dona Joana");
        assertThat(EnversAuditQueryGateway.extractId(atual)).isEqualTo("142");
    }

    @Test
    void buildSummary_shouldFormatBazarDoacaoGestanteAndKit() {
        EventoBazar bazarAnt = EventoBazar.builder().id(1L).nome("Bazar Natal").status(StatusEventoBazar.OCORRENDO).build();
        EventoBazar bazarAtual = EventoBazar.builder().id(1L).nome("Bazar Natal").status(StatusEventoBazar.FINALIZADO).build();
        assertThat(EnversAuditQueryGateway.buildSummary(bazarAtual, bazarAnt, RevisionType.MOD))
                .isEqualTo("Status: OCORRENDO > FINALIZADO");

        DoacaoFinanceira doacao = DoacaoFinanceira.builder()
                .id(7L).valor(new BigDecimal("200.00")).formaPagamento(FormaPagamento.PIX).nomeDoador("Ana").build();
        assertThat(EnversAuditQueryGateway.buildTitle(doacao, "7")).isEqualTo("Doação Fin. #7 (Ana)");
        assertThat(EnversAuditQueryGateway.buildSummary(doacao, null, RevisionType.ADD)).contains("PIX");

        Gestante gestante = Gestante.builder()
                .id(9L).nome("Camila").dataPrevistaParto(LocalDate.of(2027, 3, 28)).contato("11999990000").build();
        assertThat(EnversAuditQueryGateway.buildSummary(gestante, null, RevisionType.ADD))
                .contains("2027-03-28").contains("11999990000");

        Kit kitAnt = Kit.builder().id(12L).nomeBebe("Lucas").status(StatusKit.MONTAGEM).build();
        Kit kitAtual = Kit.builder().id(12L).nomeBebe("Lucas").status(StatusKit.ENTREGUE).build();
        assertThat(EnversAuditQueryGateway.buildTitle(kitAtual, "12")).isEqualTo("Kit #12 (Lucas)");
        assertThat(EnversAuditQueryGateway.buildSummary(kitAtual, kitAnt, RevisionType.MOD))
                .isEqualTo("Status: MONTAGEM > ENTREGUE");
    }
}
