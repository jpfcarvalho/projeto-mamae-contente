package com.projeto.mamaecontente.dto;

import java.math.BigDecimal;

public record CaixaConsolidadoDTO(
    BigDecimal totalGeral,
    BigDecimal totalBazar,
    BigDecimal totalVendaAvulsa,
    BigDecimal totalDoacao,
    BigDecimal totalPix,
    BigDecimal totalDinheiro,
    BigDecimal totalDebito,
    BigDecimal totalCredito,
    BigDecimal totalFiado,
    Long quantidadeFiados
) {
}
