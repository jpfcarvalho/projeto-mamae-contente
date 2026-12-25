package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.*;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private EventoBazarRepository eventoRepository;
    @Mock private ArtesanatoRepository artesanatoRepository;
    @Mock private VendaMapper vendaMapper;
    @InjectMocks private VendaServiceImpl service;

    @Test
    void realizarVenda_whenEventoNotOcorrendo_shouldThrow() {
        EventoBazar evento = EventoBazar.builder().status(StatusEventoBazar.AGENDADO).build();
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 1L, null, List.of());
        assertThrows(RegraNegocioException.class, () -> service.realizarVenda(1L, dto));
    }

    @Test
    void realizarVenda_whenEventoNotFound_shouldThrow() {
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());
        VendaDTO dto = new VendaDTO(null, null, null, null, FormaPagamento.PIX, null, null, 99L, null, List.of());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.realizarVenda(99L, dto));
    }

    @Test
    void deletarVenda_whenNotFound_shouldThrow() {
        when(vendaRepository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletarVenda(99L));
    }

    @Test
    void deletarVenda_whenFound_shouldRestoreStock() {
        Artesanato artesanato = Artesanato.builder().id(5L).nome("Bolsa").quantidade(3).build();
        ItemVenda item = ItemVenda.builder().artesanato(artesanato).quantidadeVendida(2).build();
        Venda venda = Venda.builder().id(1L).itens(new java.util.ArrayList<>(List.of(item))).build();
        when(vendaRepository.existsById(1L)).thenReturn(true);
        when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));

        service.deletarVenda(1L);

        assertEquals(5, artesanato.getQuantidade());
        verify(artesanatoRepository).save(artesanato);
        verify(vendaRepository).deleteById(1L);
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
