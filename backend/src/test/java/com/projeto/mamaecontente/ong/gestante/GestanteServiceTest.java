package com.projeto.mamaecontente.ong.gestante;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GestanteServiceTest {

    @Mock private GestanteRepository repository;
    @InjectMocks private GestanteServiceImpl service;

    @Test
    void listarTodas_shouldReturnPage() {
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(new Gestante())));
        Page<GestanteDTO> result = service.listarTodas(PageRequest.of(0, 10));
        assertEquals(1, result.getContent().size());
    }

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        Gestante g = Gestante.builder().id(1L).nome("Maria").build();
        when(repository.findById(1L)).thenReturn(Optional.of(g));
        GestanteDTO result = service.buscarPorId(1L);
        assertEquals("Maria", result.nome());
    }

    @Test
    void buscarPorId_whenNotFound_shouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void salvar_shouldReturnSavedDTO() {
        Gestante entity = Gestante.builder().nome("Maria").build();
        Gestante saved = Gestante.builder().id(1L).nome("Maria").build();
        when(repository.save(any())).thenReturn(saved);
        GestanteDTO dto = new GestanteDTO(null, "Maria", null, null, null, null, null);
        GestanteDTO result = service.salvar(dto);
        assertNotNull(result.id());
        assertEquals("Maria", result.nome());
    }

    @Test
    void deletar_whenExists_shouldDelete() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        assertDoesNotThrow(() -> service.deletar(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void deletar_whenNotFound_shouldThrow() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
    }
}
