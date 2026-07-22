package com.projeto.mamaecontente.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExtratoDTO(
    LocalDateTime data,
    String tipo,
    String descricao,
    BigDecimal valor,
    String formaPagamento,
    String statusPagamento
) {
}
