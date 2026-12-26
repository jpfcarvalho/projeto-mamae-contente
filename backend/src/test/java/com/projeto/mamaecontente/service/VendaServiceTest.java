package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.exception.ConflitoNegocioException;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.*;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private EventoBazarRepository eventoRepository;
    @Mock private ArtesanatoRepository artesanatoRepository;
    @Mock private VendaMapper vendaMapper;

    private VendaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new VendaServiceImpl(
                vendaRepository,
                eventoRepository,
                artesanatoRepository,
                vendaMapper,
                TransactionOperations.withoutTransaction()
        );
    }

    @Test
    void realizarVenda_whenEventoAgendado_shouldThrowRegraNegocio() {
        EventoBazar evento = EventoBazar.builder().id(1L).status(StatusEventoBazar.AGENDADO).build();
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 1L, null, List.of());
        assertThrows(RegraNegocioException.class, () -> service.realizarVenda(1L, dto));
    }

    @Test
    void realizarVenda_whenEventoFinalizadoComDataAnteriorOuIgualAoFechamento_shouldAccept() {
        LocalDateTime fechamento = LocalDateTime.of(2026, 12, 25, 18, 0);
        EventoBazar evento = EventoBazar.builder().id(1L).status(StatusEventoBazar.FINALIZADO).dataFim(fechamento).build();
        Artesanato bolsa = Artesanato.builder().id(5L).nome("Bolsa").quantidade(3).preco(BigDecimal.TEN).build();

        when(vendaRepository.findByClientRequestId("uuid-1")).thenReturn(Optional.empty());
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(artesanatoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(bolsa));
        when(vendaRepository.saveAndFlush(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));
        when(vendaMapper.toDTO(any(Venda.class))).thenReturn(
                new VendaDTO(10L, LocalDateTime.now(), BigDecimal.TEN, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, 1L, "Bazar", List.of(), "uuid-1", fechamento)
        );

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, "Maria", StatusPagamento.PAGO, 1L, null,
                List.of(new ItemVendaRequestDTO(5L, "Bolsa", 1, BigDecimal.TEN)),
                "uuid-1", fechamento
        );

        VendaDTO res = service.realizarVenda(1L, req);

        assertEquals(10L, res.id());
        assertEquals(2, bolsa.getQuantidade());
        verify(artesanatoRepository).findByIdForUpdate(5L);
        verify(vendaRepository).saveAndFlush(any(Venda.class));
    }

    @Test
    void realizarVenda_whenEventoFinalizadoComDataPosteriorOuNulaOuSemDataFim_shouldThrowConflito() {
        LocalDateTime fechamento = LocalDateTime.of(2026, 12, 25, 18, 0);
        EventoBazar eventoComFim = EventoBazar.builder().id(1L).status(StatusEventoBazar.FINALIZADO).dataFim(fechamento).build();
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoComFim));

        VendaDTO posterior = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, null, 1L, null, List.of(),
                "   ", LocalDateTime.of(2026, 12, 25, 18, 5)
        );
        assertThrows(ConflitoNegocioException.class, () -> service.realizarVenda(1L, posterior));
        verify(vendaRepository, never()).findByClientRequestId(any());

        VendaDTO semData = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 1L, null, List.of());
        assertThrows(ConflitoNegocioException.class, () -> service.realizarVenda(1L, semData));

        EventoBazar eventoSemFim = EventoBazar.builder().id(2L).status(StatusEventoBazar.FINALIZADO).dataFim(null).build();
        when(eventoRepository.findById(2L)).thenReturn(Optional.of(eventoSemFim));
        assertThrows(ConflitoNegocioException.class, () -> service.realizarVenda(2L, posterior));
    }

    @Test
    void realizarVenda_whenClientRequestIdAlreadyExistsMesmoEvento_shouldReturnExistingWithoutTouchingStock() {
        EventoBazar evento = EventoBazar.builder().id(1L).build();
        Venda existente = Venda.builder().id(42L).evento(evento).clientRequestId("uuid-dup").build();
        VendaDTO existenteDto = new VendaDTO(42L, LocalDateTime.now(), BigDecimal.TEN, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, 1L, "Bazar", List.of(), "uuid-dup", null);
        when(vendaRepository.findByClientRequestId("uuid-dup")).thenReturn(Optional.of(existente));
        when(vendaMapper.toDTO(existente)).thenReturn(existenteDto);

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, 1L, null,
                List.of(new ItemVendaRequestDTO(5L, "Bolsa", 1, BigDecimal.TEN)),
                " uuid-dup ", LocalDateTime.now()
        );

        VendaDTO res = service.realizarVenda(1L, req);

        assertEquals(42L, res.id());
        verifyNoInteractions(eventoRepository);
        verifyNoInteractions(artesanatoRepository);
        verify(vendaRepository, never()).saveAndFlush(any());
    }

    @Test
    void realizarVenda_whenClientRequestIdReusedAcrossDifferentEvento_shouldThrowConflito() {
        EventoBazar evento1 = EventoBazar.builder().id(1L).build();
        Venda existente = Venda.builder().id(42L).evento(evento1).clientRequestId("uuid-cross").build();
        when(vendaRepository.findByClientRequestId("uuid-cross")).thenReturn(Optional.of(existente));

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, 2L, null,
                List.of(new ItemVendaRequestDTO(5L, "Bolsa", 1, BigDecimal.TEN)),
                "uuid-cross", LocalDateTime.now()
        );

        assertThrows(ConflitoNegocioException.class, () -> service.realizarVenda(2L, req));
        assertThrows(ConflitoNegocioException.class, () -> service.realizarVendaAvulsa(req));
    }

    @Test
    void realizarVendaAvulsa_whenConcurrentDataIntegrityViolation_shouldRecoverIdempotently() {
        Artesanato bolsa = Artesanato.builder().id(5L).nome("Bolsa").quantidade(3).preco(BigDecimal.TEN).build();
        Venda existente = Venda.builder().id(88L).evento(null).clientRequestId("uuid-race").build();
        VendaDTO existenteDto = new VendaDTO(88L, LocalDateTime.now(), BigDecimal.TEN, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null, List.of(), "uuid-race", null);

        when(vendaRepository.findByClientRequestId("uuid-race"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existente));
        when(artesanatoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(bolsa));
        when(vendaRepository.saveAndFlush(any(Venda.class))).thenThrow(new DataIntegrityViolationException("ORA-00001"));
        when(vendaMapper.toDTO(existente)).thenReturn(existenteDto);

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null,
                List.of(new ItemVendaRequestDTO(5L, "Bolsa", 1, BigDecimal.TEN)),
                "uuid-race", LocalDateTime.now()
        );

        VendaDTO res = service.realizarVendaAvulsa(req);
        assertEquals(88L, res.id());
    }

    @Test
    void realizarVendaAvulsa_whenDuplicateItemsSameArtesanato_shouldAggregateAndLockOnce() {
        Artesanato bolsa = Artesanato.builder().id(5L).nome("Bolsa").quantidade(3).preco(BigDecimal.TEN).build();
        when(artesanatoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(bolsa));

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null,
                List.of(
                        new ItemVendaRequestDTO(5L, "Bolsa", 2, BigDecimal.TEN),
                        new ItemVendaRequestDTO(5L, "Bolsa", 2, BigDecimal.TEN)
                )
        );

        ConflitoNegocioException ex = assertThrows(ConflitoNegocioException.class, () -> service.realizarVendaAvulsa(req));
        assertTrue(ex.getMessage().contains("disponível: 3"));
        assertTrue(ex.getMessage().contains("solicitado: 4"));
        verify(artesanatoRepository, times(1)).findByIdForUpdate(5L);
    }

    @Test
    void realizarVendaAvulsa_whenArtesanatoQuantidadeIsNull_shouldThrowConflitoNotNpe() {
        Artesanato bolsa = Artesanato.builder().id(5L).nome("Bolsa").quantidade(null).preco(BigDecimal.TEN).build();
        when(artesanatoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(bolsa));

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null,
                List.of(new ItemVendaRequestDTO(5L, "Bolsa", 1, BigDecimal.TEN))
        );

        ConflitoNegocioException ex = assertThrows(ConflitoNegocioException.class, () -> service.realizarVendaAvulsa(req));
        assertTrue(ex.getMessage().contains("disponível: 0"));
    }

    @Test
    void realizarVendaAvulsa_shouldLockArtesanatosInAscendingIdOrderToAvoidDeadlock() {
        Artesanato a2 = Artesanato.builder().id(2L).nome("Item 2").quantidade(5).preco(BigDecimal.TEN).build();
        Artesanato a9 = Artesanato.builder().id(9L).nome("Item 9").quantidade(5).preco(BigDecimal.TEN).build();
        when(artesanatoRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(a2));
        when(artesanatoRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(a9));
        when(vendaRepository.saveAndFlush(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));
        when(vendaMapper.toDTO(any(Venda.class))).thenReturn(
                new VendaDTO(1L, LocalDateTime.now(), BigDecimal.valueOf(20), null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null, List.of())
        );

        VendaDTO req = new VendaDTO(
                null, null, null, null, FormaPagamento.PIX, null, StatusPagamento.PAGO, null, null,
                List.of(
                        new ItemVendaRequestDTO(9L, "Item 9", 1, BigDecimal.TEN),
                        new ItemVendaRequestDTO(2L, "Item 2", 1, BigDecimal.TEN)
                )
        );

        service.realizarVendaAvulsa(req);

        InOrder inOrder = inOrder(artesanatoRepository);
        inOrder.verify(artesanatoRepository).findByIdForUpdate(2L);
        inOrder.verify(artesanatoRepository).findByIdForUpdate(9L);
    }

    @Test
    void realizarVenda_whenEventoNotFound_shouldThrow() {
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 99L, null, List.of());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.realizarVenda(99L, dto));
    }

    @Test
    void deletarVenda_whenNotFound_shouldThrow() {
        when(vendaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletarVenda(99L));
    }

    @Test
    void deletarVenda_whenFound_shouldRestoreStockWithLock() {
        Artesanato artesanato = Artesanato.builder().id(5L).nome("Bolsa").quantidade(3).build();
        ItemVenda item = ItemVenda.builder().artesanato(artesanato).quantidadeVendida(2).build();
        Venda venda = Venda.builder().id(1L).itens(new java.util.ArrayList<>(List.of(item))).build();
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
        when(artesanatoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(artesanato));

        service.deletarVenda(1L);

        assertEquals(5, artesanato.getQuantidade());
        verify(artesanatoRepository).findByIdForUpdate(5L);
        verify(artesanatoRepository).save(artesanato);
        verify(vendaRepository).delete(venda);
    }

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        Venda venda = Venda.builder().id(1L).build();
        VendaDTO dto = new VendaDTO(1L, null, null, null, FormaPagamento.PIX, null, null, null, null, List.of());
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
        when(vendaMapper.toDTO(venda)).thenReturn(dto);
        VendaDTO result = service.buscarPorId(1L);
        assertEquals(1L, result.id());
    }
}
