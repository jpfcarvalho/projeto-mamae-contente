package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EventoBazarServiceTest {

    @Mock private EventoBazarRepository repository;
    @Mock private EventoBazarMapper mapper;
    @InjectMocks private EventoBazarServiceImpl service;

    @Test
    void buscarPorId_whenFound_shouldReturnDTO() {
        EventoBazar evento = EventoBazar.builder().id(1L).build();
        EventoBazarDTO dto = new EventoBazarDTO(1L, "Bazar", LocalDateTime.now(), null, "Local", StatusEventoBazar.AGENDADO);
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        when(mapper.toDTO(evento)).thenReturn(dto);
        EventoBazarDTO result = service.buscarPorId(1L);
        assertEquals("Bazar", result.nome());
    }

    @Test
    void buscarPorId_whenNotFound_shouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listarTodos_shouldReturnPage() {
        when(repository.findAll(any(PageRequest.class))).thenReturn(org.springframework.data.domain.Page.empty());
        Page<EventoBazarDTO> result = service.listarTodos(PageRequest.of(0, 20));
        assertTrue(result.isEmpty());
    }
}
