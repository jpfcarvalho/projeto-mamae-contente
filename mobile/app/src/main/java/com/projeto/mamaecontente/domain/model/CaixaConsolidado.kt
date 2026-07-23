package com.projeto.mamaecontente.domain.model

data class CaixaConsolidado(
    val totalGeral: Double = 0.0,
    val totalBazar: Double = 0.0,
    val totalVendaAvulsa: Double = 0.0,
    val totalDoacao: Double = 0.0,
    val totalPix: Double = 0.0,
    val totalDinheiro: Double = 0.0,
    val totalDebito: Double = 0.0,
    val totalCredito: Double = 0.0,
    val totalFiado: Double = 0.0,
    val quantidadeFiados: Int = 0
)
