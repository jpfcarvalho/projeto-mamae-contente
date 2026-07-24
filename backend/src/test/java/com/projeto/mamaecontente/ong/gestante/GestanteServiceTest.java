package com.projeto.mamaecontente.ong.gestante;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
    void listarTodas_shouldReturnList() {
        when(repository.findAll()).thenReturn(List.of(new Gestante()));
        List<GestanteDTO> result = service.listarTodas();
        assertEquals(1, result.size());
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
