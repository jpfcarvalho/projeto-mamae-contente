package com.projeto.mamaecontente.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FiadoDTO(
    Long vendaId,
    String nomeCliente,
    BigDecimal valorOriginal,
    LocalDateTime data,
    String eventoNome
) {
}
