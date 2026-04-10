package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class EventoBazarService {

    private final EventoBazarRepository repository;

    @Transactional(readOnly = true)
    public List<EventoBazarDTO> listarTodos() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventoBazarDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));
    }

    @Transactional
    public EventoBazarDTO salvar(EventoBazarDTO dto) {
        EventoBazar evento = toEntity(dto);
        return toDTO(repository.save(evento));
    }

    @Transactional
    public EventoBazarDTO atualizarEvento(Long id, EventoBazarDTO dto) {
        EventoBazar evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));
        
        evento.setNome(dto.nome());
        evento.setLocal(dto.local());
        evento.setDataInicio(dto.dataInicio());
        // Status e DataFim são gerenciados pelo atualizarStatus, mas se vier no DTO podemos atualizar
        if (dto.status() != null) {
            evento.setStatus(dto.status());
        }
        
        return toDTO(repository.save(evento));
    }

    @Transactional
    public EventoBazarDTO atualizarStatus(Long id, StatusEventoBazar status) {
        EventoBazar evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));
        
        // Se estiver voltando para OCORRENDO, limpa a data fim
        if (status == StatusEventoBazar.OCORRENDO) {
            evento.setDataFim(null);
        }
        
        evento.setStatus(status);
        if (status == StatusEventoBazar.FINALIZADO) {
            evento.setDataFim(java.time.LocalDateTime.now());
        }
        return toDTO(repository.save(evento));
    }

    private EventoBazarDTO toDTO(EventoBazar entity) {
        return new EventoBazarDTO(
                entity.getId(),
                entity.getNome(),
                entity.getDataInicio(),
                entity.getDataFim(),
                entity.getLocal(),
                entity.getStatus()
        );
    }

    private EventoBazar toEntity(EventoBazarDTO dto) {
        return EventoBazar.builder()
                .id(dto.id())
                .nome(dto.nome())
                .dataInicio(dto.dataInicio())
                .dataFim(dto.dataFim())
                .local(dto.local())
                .status(dto.status() != null ? dto.status() : StatusEventoBazar.AGENDADO)
                .build();
    }
}
