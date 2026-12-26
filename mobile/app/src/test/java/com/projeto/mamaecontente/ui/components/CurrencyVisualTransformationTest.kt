package com.projeto.mamaecontente.ui.components

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CurrencyVisualTransformationTest {

    private val transformation = CurrencyVisualTransformation(Locale("pt", "BR"))

    @Test
    fun `entrada vazia formata como zero reais`() {
        val result = transformation.filter(AnnotatedString(""))
        assertTrue(result.text.text.contains("0,00"))
        assertEquals(0, result.offsetMapping.transformedToOriginal(0))
    }

    @Test
    fun `digitos comuns formatam corretamente em reais`() {
        val result = transformation.filter(AnnotatedString("12345"))
        assertTrue(result.text.text.contains("123,45"))
        val endOffset = result.offsetMapping.originalToTransformed(5)
        assertTrue(endOffset <= result.text.text.length)
        assertEquals(5, result.offsetMapping.transformedToOriginal(result.text.text.length))
    }

    @Test
    fun `entrada com mais de 19 digitos nao lanca NumberFormatException e respeita MAX_DIGITS`() {
        val hugeInput = "9".repeat(25)
        val result = transformation.filter(AnnotatedString(hugeInput))

        // 12 digitos de '9' -> 9.999.999.999,99
        assertTrue(result.text.text.contains("9.999.999.999,99"))
        assertTrue(result.offsetMapping.originalToTransformed(25) <= result.text.text.length)
        assertEquals(
            CurrencyVisualTransformation.MAX_DIGITS,
            result.offsetMapping.transformedToOriginal(result.text.text.length)
        )
    }

    @Test
    fun `offsets negativos sao limitados a zero com seguranca`() {
        val result = transformation.filter(AnnotatedString("12345"))
        assertTrue(result.offsetMapping.originalToTransformed(-5) >= 0)
        assertEquals(0, result.offsetMapping.transformedToOriginal(-5))
    }

    @Test
    fun `caracteres nao numericos sao ignorados com seguranca`() {
        val result = transformation.filter(AnnotatedString("abc50de"))
        assertTrue(result.text.text.contains("0,50"))
        assertTrue(result.offsetMapping.transformedToOriginal(result.text.text.length) <= "abc50de".length)
    }
}
