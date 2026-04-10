package com.projeto.mamaecontente.dto;

import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EventoBazarDTO(
    Long id,
    @NotBlank(message = "O nome é obrigatório")
    String nome,
    @NotNull(message = "A data de início é obrigatória")
    LocalDateTime dataInicio,
    LocalDateTime dataFim,
    String local,
    StatusEventoBazar status
) {
}
