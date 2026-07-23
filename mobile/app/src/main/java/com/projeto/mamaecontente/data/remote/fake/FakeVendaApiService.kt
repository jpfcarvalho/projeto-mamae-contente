package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.domain.model.*
import kotlinx.coroutines.delay

class FakeVendaApiService : VendaApiService {
    override suspend fun getVendaById(vendaId: Long): Venda {
        delay(500)
        return Venda(
            id = vendaId,
            dataHora = "2026-07-20T14:30:00",
            valorTotal = 100.0,
            formaPagamento = FormaPagamento.PIX,
            nomeCliente = "Maria",
            statusPagamento = StatusPagamento.PENDENTE,
            itens = listOf(
                ItemVendaRequest(artesanatoId = 1, quantidade = 2, precoPraticado = 30.0),
                ItemVendaRequest(artesanatoId = 2, quantidade = 1, precoPraticado = 40.0)
            )
        )
    }

    override suspend fun listarVendasBazar(): List<Venda> {
        delay(500)
        return emptyList()
    }

    override suspend fun listarVendasAvulsas(): List<Venda> {
        delay(500)
        return emptyList()
    }

    override suspend fun deletarVenda(vendaId: Long) {
        delay(500)
    }

    override suspend fun quitarVenda(vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?, valorPago: Double?): Venda {
        delay(500)
        return Venda(
            id = vendaId,
            dataHora = "2026-07-20T14:30:00",
            valorTotal = 100.0,
            formaPagamento = formaPagamento ?: FormaPagamento.PIX,
            nomeCliente = "Maria",
            statusPagamento = status,
            itens = listOf(
                ItemVendaRequest(artesanatoId = 1, quantidade = 2, precoPraticado = 30.0),
                ItemVendaRequest(artesanatoId = 2, quantidade = 1, precoPraticado = 40.0)
            )
        )
    }
}
