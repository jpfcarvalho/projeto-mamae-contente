package com.projeto.mamaecontente.util

import com.projeto.mamaecontente.domain.model.CartItem
import java.math.BigDecimal
import java.math.RoundingMode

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

    fun formatarMoeda(valor: Double): String = FormatUtils.formatarMoeda(valor)

    fun calcularTotal(carrinho: List<CartItem>): Double {
        val total = carrinho.fold(BigDecimal.ZERO) { acc, item ->
            val preco = BigDecimal.valueOf(item.precoPraticado)
            val qtd = BigDecimal.valueOf(item.quantidade.toLong())
            acc.add(preco.multiply(qtd))
        }
        return total.setScale(2, RoundingMode.HALF_UP).toDouble()
    }
}
