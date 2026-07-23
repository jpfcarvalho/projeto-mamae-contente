package com.projeto.mamaecontente.util

import com.projeto.mamaecontente.domain.model.CartItem
import java.util.Locale

object CurrencyUtils {

    fun parseMoeda(texto: String): Double? {
        val limpo = texto.replace("R$", "").trim()
        if (limpo.isBlank()) return null
        return if (limpo.contains(",")) {
            limpo.replace(".", "").replace(",", ".").toDoubleOrNull()
        } else {
            limpo.toDoubleOrNull()
        }
    }

    fun formatarMoeda(valor: Double): String {
        return "R$ ${String.format(Locale.US, "%.2f", valor)}".replace(".", ",")
    }

    fun calcularTotal(carrinho: List<CartItem>): Double {
        return carrinho.sumOf { it.precoPraticado * it.quantidade }
    }
}
