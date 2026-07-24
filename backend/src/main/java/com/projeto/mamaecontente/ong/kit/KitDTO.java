package com.projeto.mamaecontente.ong.kit;

import com.projeto.mamaecontente.model.enums.StatusKit;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record KitDTO(
        Long id,

        @NotNull(message = "A gestante é obrigatória")
        Long gestanteId,

        String gestanteNome,
        String nomeBebe,
        LocalDate dataNascimento,
        StatusKit status,
        LocalDateTime dataCriacao,
        LocalDateTime dataEntrega,
        List<KitItemDTO> itens
) {}
