package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.domain.model.*
import kotlinx.coroutines.delay
import retrofit2.Response

class FakeVendaApiService : VendaApiService {

    private val mockVendas = mutableListOf(
        Venda(
            id = 1L,
            dataHora = "2026-07-20T14:30:00",
            valorTotal = 100.0,
            valorPago = null,
            formaPagamento = FormaPagamento.PIX,
            nomeCliente = "Maria",
            statusPagamento = StatusPagamento.PENDENTE,
            eventoId = 1L,
            eventoNome = "Bazar Julho 2026",
            itens = listOf(
                ItemVendaRequest(artesanatoId = 1, nomeArtesanato = "Vaso Decorado", quantidade = 2, precoPraticado = 30.0),
                ItemVendaRequest(artesanatoId = 2, nomeArtesanato = "Quadro Pequeno", quantidade = 1, precoPraticado = 40.0)
            )
        ),
        Venda(
            id = 2L,
            dataHora = "2026-07-21T10:00:00",
            valorTotal = 75.0,
            valorPago = 75.0,
            formaPagamento = FormaPagamento.DINHEIRO,
            nomeCliente = "João",
            statusPagamento = StatusPagamento.PAGO,
            eventoId = 1L,
            eventoNome = "Bazar Julho 2026",
            itens = listOf(
                ItemVendaRequest(artesanatoId = 3, nomeArtesanato = "Porta Copos", quantidade = 5, precoPraticado = 15.0)
            )
        ),
        Venda(
            id = 3L,
            dataHora = "2026-07-22T16:00:00",
            valorTotal = 50.0,
            valorPago = null,
            formaPagamento = FormaPagamento.CREDITO,
            nomeCliente = "Ana",
            statusPagamento = StatusPagamento.PENDENTE,
            eventoId = null,
            eventoNome = null,
            itens = listOf(
                ItemVendaRequest(artesanatoId = 1, nomeArtesanato = "Vaso Decorado", quantidade = 1, precoPraticado = 50.0)
            )
        )
    )

    override suspend fun getVendaById(vendaId: Long): Venda {
        delay(500)
        return mockVendas.first { it.id == vendaId }
    }

    override suspend fun listarVendasBazar(): List<Venda> {
        delay(500)
        return mockVendas.filter { it.eventoId != null }
    }

    override suspend fun listarVendasAvulsas(): List<Venda> {
        delay(500)
        return mockVendas.filter { it.eventoId == null }
    }

    override suspend fun deletarVenda(vendaId: Long): Response<Unit> {
        delay(500)
        mockVendas.removeAll { it.id == vendaId }
        return Response.success(null)
    }

    override suspend fun quitarVenda(vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?, valorPago: Double?): Venda {
        delay(500)
        val index = mockVendas.indexOfFirst { it.id == vendaId }
        val mock = mockVendas[index]
        val updated = mock.copy(
            statusPagamento = status,
            formaPagamento = formaPagamento ?: mock.formaPagamento,
            valorPago = valorPago ?: mock.valorPago ?: mock.valorTotal
        )
        mockVendas[index] = updated
        return updated
    }
}
