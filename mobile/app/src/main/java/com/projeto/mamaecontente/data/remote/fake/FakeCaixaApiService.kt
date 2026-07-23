package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.CaixaApiService
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import kotlinx.coroutines.delay

class FakeCaixaApiService : CaixaApiService {

    override suspend fun getConsolidado(): CaixaConsolidado {
        delay(500)
        return CaixaConsolidado(
            totalGeral = 1250.0,
            totalBazar = 850.0,
            totalVendaAvulsa = 200.0,
            totalDoacao = 200.0,
            totalPix = 600.0,
            totalDinheiro = 350.0,
            totalDebito = 200.0,
            totalCredito = 100.0,
            totalFiado = 150.0,
            quantidadeFiados = 2
        )
    }

    override suspend fun getFiados(): List<FiadoItem> {
        delay(500)
        return listOf(
            FiadoItem(vendaId = 1, nomeCliente = "Maria", valorOriginal = 100.0, data = "2026-07-20T14:30:00", eventoNome = "Bazar de Natal"),
            FiadoItem(vendaId = 2, nomeCliente = "João", valorOriginal = 50.0, data = "2026-07-21T10:00:00", eventoNome = "Bazar de Natal")
        )
    }

    override suspend fun getExtrato(): List<ExtratoItem> {
        delay(500)
        return listOf(
            ExtratoItem("2026-07-21T15:00:00", "VENDA_BAZAR", "Venda Maria - Bazar de Natal", 100.0, "PIX", "PAGO"),
            ExtratoItem("2026-07-21T14:00:00", "DOACAO", "Doação - João", 200.0, "DINHEIRO", "PAGO"),
            ExtratoItem("2026-07-20T10:00:00", "VENDA_AVULSA", "Venda avulsa", 200.0, "CREDITO", "PAGO")
        )
    }
}
