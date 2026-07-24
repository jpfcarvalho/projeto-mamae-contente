package com.projeto.mamaecontente.ong.kit;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record KitItemDTO(
        Long id,
        Long kitId,

        @NotNull(message = "O item de doação é obrigatório")
        Long itemDoacaoId,

        String itemDoacaoNome,

        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "A quantidade deve ser maior que zero")
        Integer quantidade
) {}
