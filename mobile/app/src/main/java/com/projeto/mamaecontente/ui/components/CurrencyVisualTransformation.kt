package com.projeto.mamaecontente.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.util.Locale

class CurrencyVisualTransformation(private val locale: Locale = Locale("pt", "BR")) : VisualTransformation {

    companion object {
        const val MAX_DIGITS = 12
    }

    private val currencyFormatter = NumberFormat.getCurrencyInstance(locale)

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        val digitsOnly = originalText.filter { it.isDigit() }.take(MAX_DIGITS)

        val amount = when {
            digitsOnly.isEmpty() -> 0.0
            else -> (digitsOnly.toLongOrNull() ?: 0L) / 100.0
        }

        val formattedText = currencyFormatter.format(amount)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clampedOffset = offset.coerceIn(0, digitsOnly.length)
                var digitCount = 0
                for (i in formattedText.indices) {
                    if (formattedText[i].isDigit()) {
                        if (digitCount == clampedOffset) return i
                        digitCount++
                    }
                }
                return formattedText.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                var digitCount = 0
                val safeEnd = offset.coerceIn(0, formattedText.length)
                for (i in 0 until safeEnd) {
                    if (formattedText[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, originalText.length)
            }
        }

        return TransformedText(
            AnnotatedString(formattedText),
            offsetMapping
        )
    }
}
