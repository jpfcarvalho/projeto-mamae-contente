package com.projeto.mamaecontente.util

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatUtils {

    private val ptBrSymbols = DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"))

    fun formatarMoeda(valor: Double): String {
        val normalized = if (valor == 0.0) 0.0 else valor
        val formatter = DecimalFormat("#,##0.00", ptBrSymbols).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        return "R$ ${formatter.format(normalized)}"
    }

    fun formatarDataISO(dataISO: String?): String {
        if (dataISO == null) return ""
        return try {
            val localDateTime = LocalDateTime.parse(dataISO)
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            localDateTime.format(formatter)
        } catch (e: Exception) {
            try {
                val instant = Instant.parse(dataISO)
                val localDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime()
                val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                localDateTime.format(formatter)
            } catch (e2: Exception) {
                dataISO
            }
        }
    }
}
