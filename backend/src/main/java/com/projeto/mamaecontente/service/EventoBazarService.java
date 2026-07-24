package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventoBazarService {

    Page<EventoBazarDTO> listarTodos(Pageable pageable);

    EventoBazarDTO buscarPorId(Long id);

    EventoBazarDTO salvar(EventoBazarDTO dto);

    EventoBazarDTO atualizarEvento(Long id, EventoBazarDTO dto);

    EventoBazarDTO atualizarStatus(Long id, StatusEventoBazar status);
}
