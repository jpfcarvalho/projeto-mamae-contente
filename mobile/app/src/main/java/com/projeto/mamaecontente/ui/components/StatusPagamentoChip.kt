package com.projeto.mamaecontente.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projeto.mamaecontente.domain.model.StatusPagamento

@Composable
fun StatusPagamentoChip(status: StatusPagamento) {
    val color = when (status) {
        StatusPagamento.PAGO -> MaterialTheme.colorScheme.primary
        StatusPagamento.PENDENTE -> MaterialTheme.colorScheme.error
    }
    Surface(
        color = color.copy(alpha = 0.08f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
