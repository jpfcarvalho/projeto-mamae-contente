package com.projeto.mamaecontente.util

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatUtils {

    fun formatarMoeda(valor: Double): String {
        return "R$ ${String.format(Locale.US, "%.2f", valor)}".replace(".", ",")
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
