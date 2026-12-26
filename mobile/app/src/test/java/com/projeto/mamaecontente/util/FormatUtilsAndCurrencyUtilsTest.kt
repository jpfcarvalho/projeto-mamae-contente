package com.projeto.mamaecontente.util

import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatUtilsAndCurrencyUtilsTest {

    @Test
    fun `formatarMoeda inclui separador de milhar e vírgula decimal pt-BR`() {
        assertEquals("R$ 0,00", FormatUtils.formatarMoeda(0.0))
        assertEquals("R$ 45,50", FormatUtils.formatarMoeda(45.5))
        assertEquals("R$ 1.250,00", FormatUtils.formatarMoeda(1250.0))
        assertEquals("R$ 1.250,00", CurrencyUtils.formatarMoeda(1250.0))
    }

    @Test
    fun `calcularTotal usa BigDecimal evitando erro de ponto flutuante`() {
        val itemA = ArtesanatoItem(1L, "A", "", 0.1, 10, "")
        val itemB = ArtesanatoItem(2L, "B", "", 0.2, 10, "")
        val carrinho = listOf(
            CartItem(itemA, 1, 0.1),
            CartItem(itemB, 1, 0.2)
        )

        assertEquals(0.3, CurrencyUtils.calcularTotal(carrinho), 0.0)
    }

    @Test
    fun `parseMoeda trata formato brasileiro e texto vazio`() {
        assertEquals(1250.75, CurrencyUtils.parseMoeda("R$ 1.250,75")!!, 0.001)
        assertEquals(45.0, CurrencyUtils.parseMoeda("45.0")!!, 0.001)
        assertNull(CurrencyUtils.parseMoeda("   "))
    }

    @Test
    fun `formatarDataISO formata LocalDateTime e retorna vazio para nulo`() {
        assertEquals("", FormatUtils.formatarDataISO(null))
        assertEquals("25/12/2026 15:30", FormatUtils.formatarDataISO("2026-12-25T15:30:00"))
    }

    @Test
    fun `formatarDataSimples e conversoes UTC de DatePicker mantem data exata sem off-by-one`() {
        val originalTz = java.util.TimeZone.getDefault()
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/Sao_Paulo"))
            assertEquals("", FormatUtils.formatarDataSimples(null))
            assertEquals("", FormatUtils.formatarDataSimples("   "))
            assertEquals("15/12/2026", FormatUtils.formatarDataSimples("2026-12-15"))
            assertEquals("29/02/2024", FormatUtils.formatarDataSimples("2024-02-29"))
            assertEquals("15/12/2026", FormatUtils.formatarDataSimples("2026-12-15T10:30:00"))
            assertEquals("data-invalida", FormatUtils.formatarDataSimples("data-invalida"))

            // 2026-12-15T00:00:00Z em epoch millis exato
            val expectedUtcMillis = 1797292800000L
            assertEquals(expectedUtcMillis, FormatUtils.isoDateToUtcMillis("2026-12-15"))
            assertEquals("2026-12-15", FormatUtils.millisToIsoDate(expectedUtcMillis))
            assertEquals("1970-01-01", FormatUtils.millisToIsoDate(0L))
            assertNull(FormatUtils.isoDateToUtcMillis("invalida"))
        } finally {
            java.util.TimeZone.setDefault(originalTz)
        }
    }
}
