package com.projeto.mamaecontente.util

import java.util.Locale

object FormatUtils {

    fun formatarMoeda(valor: Double): String {
        return "R$ ${String.format(Locale.US, "%.2f", valor)}".replace(".", ",")
    }
}
