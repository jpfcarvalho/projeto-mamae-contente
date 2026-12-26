package com.projeto.mamaecontente.util

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatUtils {

    private val ptBrSymbols = DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"))
    private val ptBrDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun formatarMoeda(valor: Double): String {
        val normalized = if (valor == 0.0) 0.0 else valor
        val formatter = DecimalFormat("#,##0.00", ptBrSymbols).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        return "R$ ${formatter.format(normalized)}"
    }

    fun formatarDataSimples(dataISO: String?): String {
        if (dataISO.isNullOrBlank()) return ""
        return try {
            val localDate = LocalDate.parse(dataISO.trim().take(10))
            localDate.format(ptBrDateFormatter)
        } catch (e: Exception) {
            dataISO
        }
    }

    fun millisToIsoDate(utcMillis: Long): String {
        return Instant.ofEpochMilli(utcMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun isoDateToUtcMillis(dataISO: String?): Long? {
        if (dataISO.isNullOrBlank()) return null
        return try {
            LocalDate.parse(dataISO.trim().take(10))
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            null
        }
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
