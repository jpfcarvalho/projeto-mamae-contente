package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.CaixaConsolidadoDTO;
import com.projeto.mamaecontente.dto.FiadoDTO;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.*;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaixaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private DoacaoFinanceiraRepository doacaoRepository;
    @InjectMocks private CaixaServiceImpl service;

    @Test
    void consolidado_shouldCalculateTotals() {
        Venda vendaPaga = Venda.builder()
                .valorTotal(BigDecimal.valueOf(100))
                .valorPago(BigDecimal.valueOf(100))
                .statusPagamento(StatusPagamento.PAGO)
                .formaPagamento(FormaPagamento.PIX)
                .evento(EventoBazar.builder().id(1L).build())
                .build();
        Venda vendaPendente = Venda.builder()
                .valorTotal(BigDecimal.valueOf(50))
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        DoacaoFinanceira doacao = DoacaoFinanceira.builder()
                .valor(BigDecimal.valueOf(200))
                .build();

        when(vendaRepository.findAll()).thenReturn(List.of(vendaPaga, vendaPendente));
        when(doacaoRepository.findAll()).thenReturn(List.of(doacao));

        CaixaConsolidadoDTO result = service.consolidado();

        assertEquals(BigDecimal.valueOf(100), result.totalBazar());
        assertEquals(BigDecimal.valueOf(0), result.totalVendaAvulsa());
        assertEquals(BigDecimal.valueOf(200), result.totalDoacao());
        assertEquals(BigDecimal.valueOf(300), result.totalGeral());
        assertEquals(BigDecimal.valueOf(50), result.totalFiado());
        assertEquals(1, result.quantidadeFiados());
    }

    @Test
    void consolidado_porFormaPagamento_shouldIgnorePending() {
        Venda pagaPix = Venda.builder()
                .valorTotal(BigDecimal.valueOf(100))
                .valorPago(BigDecimal.valueOf(100))
                .statusPagamento(StatusPagamento.PAGO)
                .formaPagamento(FormaPagamento.PIX)
                .build();
        Venda pendentePix = Venda.builder()
                .valorTotal(BigDecimal.valueOf(80))
                .statusPagamento(StatusPagamento.PENDENTE)
                .formaPagamento(FormaPagamento.PIX)
                .build();

        when(vendaRepository.findAll()).thenReturn(List.of(pagaPix, pendentePix));
        when(doacaoRepository.findAll()).thenReturn(List.of());

        CaixaConsolidadoDTO result = service.consolidado();

        assertEquals(BigDecimal.valueOf(100), result.totalPix());
        assertEquals(BigDecimal.valueOf(100), result.totalGeral());
    }

    @Test
    void fiados_shouldReturnOnlyPending() {
        Venda fiado = Venda.builder()
                .id(1L).nomeCliente("João").valorTotal(BigDecimal.valueOf(50))
                .dataHora(LocalDateTime.now())
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        when(vendaRepository.findByStatusPagamentoOrderByDataHoraDesc(StatusPagamento.PENDENTE)).thenReturn(List.of(fiado));

        List<FiadoDTO> result = service.fiados();
        assertEquals(1, result.size());
        assertEquals("João", result.get(0).nomeCliente());
    }
}
