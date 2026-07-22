package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import org.springframework.stereotype.Component;

@Component
public class EventoBazarMapper {

    public EventoBazarDTO toDTO(EventoBazar entity) {
        return new EventoBazarDTO(
                entity.getId(),
                entity.getNome(),
                entity.getDataInicio(),
                entity.getDataFim(),
                entity.getLocal(),
                entity.getStatus()
        );
    }

    public EventoBazar toEntity(EventoBazarDTO dto) {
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
