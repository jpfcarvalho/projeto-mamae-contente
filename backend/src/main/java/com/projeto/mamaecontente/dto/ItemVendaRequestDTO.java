package com.projeto.mamaecontente.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ItemVendaRequestDTO(
    @NotNull(message = "O ID do artesanato é obrigatório")
    Long artesanatoId,
    String nomeArtesanato,
    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade mínima é 1")
    Integer quantidade,
    @NotNull(message = "O preço praticado é obrigatório")
    BigDecimal precoPraticado
) {
}
