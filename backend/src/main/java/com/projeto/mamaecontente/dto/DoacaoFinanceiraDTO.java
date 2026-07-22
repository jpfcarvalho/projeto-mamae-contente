package com.projeto.mamaecontente.dto;

import com.projeto.mamaecontente.model.enums.FormaPagamento;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DoacaoFinanceiraDTO(
    Long id,
    @NotNull(message = "O valor é obrigatório")
    BigDecimal valor,
    @NotNull(message = "A forma de pagamento é obrigatória")
    FormaPagamento formaPagamento,
    LocalDateTime dataHora,
    String nomeDoador,
    Long eventoId
) {
}
