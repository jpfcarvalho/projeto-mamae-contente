package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.DoacaoFinanceiraDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DoacaoFinanceiraServiceTest {

    @Mock private DoacaoFinanceiraRepository repository;
    @InjectMocks private DoacaoFinanceiraServiceImpl service;

    @Test
    void listarTodas_shouldReturnList() {
        when(repository.findAllByOrderByDataHoraDesc()).thenReturn(List.of());
        assertTrue(service.listarTodas().isEmpty());
    }

    @Test
    void criar_shouldReturnSaved() {
        DoacaoFinanceira entity = DoacaoFinanceira.builder()
                .id(1L).nomeDoador("João").valor(BigDecimal.valueOf(100))
                .build();
        when(repository.save(any())).thenReturn(entity);
        DoacaoFinanceiraDTO dto = new DoacaoFinanceiraDTO(null, BigDecimal.valueOf(100),
                FormaPagamento.PIX, LocalDateTime.now(), "João", null);
        DoacaoFinanceiraDTO result = service.criar(dto);
        assertEquals("João", result.nomeDoador());
        assertEquals(BigDecimal.valueOf(100), result.valor());
    }

    @Test
    void deletar_whenNotFound_shouldThrow() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
    }

    @Test
    void deletar_whenExists_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deletar(1L);
        verify(repository).deleteById(1L);
    }
}
