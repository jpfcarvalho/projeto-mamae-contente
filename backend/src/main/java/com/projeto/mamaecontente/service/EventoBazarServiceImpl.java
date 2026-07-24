package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class EventoBazarServiceImpl implements EventoBazarService {

    private final EventoBazarRepository repository;
    private final EventoBazarMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<EventoBazarDTO> listarTodos(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public EventoBazarDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));
    }

    @Override
    @Transactional
    public EventoBazarDTO salvar(EventoBazarDTO dto) {
        EventoBazar evento = mapper.toEntity(dto);
        return mapper.toDTO(repository.save(evento));
    }

    @Override
    @Transactional
    public EventoBazarDTO atualizarEvento(Long id, EventoBazarDTO dto) {
        EventoBazar evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));

        evento.setNome(dto.nome());
        evento.setLocal(dto.local());
        evento.setDataInicio(dto.dataInicio());
        if (dto.status() != null) {
            evento.setStatus(dto.status());
        }

        return mapper.toDTO(repository.save(evento));
    }

    @Override
    @Transactional
    public EventoBazarDTO atualizarStatus(Long id, StatusEventoBazar status) {
        EventoBazar evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + id));

        if (status == StatusEventoBazar.OCORRENDO) {
            evento.setDataFim(null);
        }

        evento.setStatus(status);
        if (status == StatusEventoBazar.FINALIZADO) {
            evento.setDataFim(LocalDateTime.now());
        }
        return mapper.toDTO(repository.save(evento));
    }
}
