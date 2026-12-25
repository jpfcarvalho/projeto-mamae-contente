package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.remote.toPageResponse
import com.projeto.mamaecontente.domain.model.*
import kotlinx.coroutines.delay

class FakeEventoBazarApiService : EventoBazarApiService {

    private val mockArtesanatos = mutableListOf(
        ArtesanatoItem(1L, "Tapete de Crochê", "Lindo tapete artesanal", 45.0, 5, ""),
        ArtesanatoItem(2L, "Bolsa de Macramê", "Bolsa ecológica sustentável", 80.0, 2, "")
    )

    private val mockEventos = mutableListOf(
        EventoBazar(1L, "Bazar de Natal", "2025-12-01T09:00:00", null, "Sede da ONG", StatusEventoBazar.AGENDADO),
        EventoBazar(2L, "Feira de Verão", "2026-01-15T10:00:00", null, "Praça Central", StatusEventoBazar.OCORRENDO)
    )

    private val mockVendasPorEvento = mutableMapOf<Long, MutableList<Venda>>()
    private val mockVendas = mutableListOf<Venda>()

    override suspend fun getEventos(page: Int, size: Int): PageResponse<EventoBazar> {
        delay(800)
        return mockEventos.toList().toPageResponse(page, size)
    }

    override suspend fun getEventoById(id: Long): EventoBazar {
        delay(500)
        return mockEventos.find { it.id == id } ?: throw Exception("Evento não encontrado")
    }

    override suspend fun createEvento(evento: EventoBazar): EventoBazar {
        delay(500)
        val novoId = (mockEventos.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1L
        val novo = evento.copy(id = novoId)
        mockEventos.add(novo)
        return novo
    }

    override suspend fun updateEvento(id: Long, evento: EventoBazar): EventoBazar {
        delay(500)
        val index = mockEventos.indexOfFirst { it.id == id }
        if (index != -1) {
            mockEventos[index] = evento.copy(id = id)
            return mockEventos[index]
        }
        throw Exception("Evento não encontrado")
    }

    override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): EventoBazar {
        delay(500)
        val index = mockEventos.indexOfFirst { it.id == id }
        if (index != -1) {
            val atualizado = mockEventos[index].copy(status = status)
            if (status == StatusEventoBazar.FINALIZADO) {
                mockEventos[index] = atualizado.copy(dataFim = "2026-04-08T18:00:00")
            } else {
                mockEventos[index] = atualizado.copy(dataFim = null)
            }
            return mockEventos[index]
        }
        throw Exception("Evento não encontrado")
    }

    override suspend fun getVendasEvento(eventoId: Long): List<Venda> {
        delay(500)
        return mockVendasPorEvento[eventoId]?.toList() ?: emptyList()
    }

    override suspend fun realizarVenda(eventoId: Long, venda: Venda): Venda {
        delay(1000)
        venda.itens.forEach { itemVenda ->
            val indexArt = mockArtesanatos.indexOfFirst { it.id == itemVenda.artesanatoId }
            if (indexArt != -1) {
                val art = mockArtesanatos[indexArt]
                mockArtesanatos[indexArt] = art.copy(quantidade = art.quantidade - itemVenda.quantidade)
            }
        }

        val total = venda.itens.sumOf { it.precoPraticado * it.quantidade }
        val novaVenda = venda.copy(
            id = (mockVendas.size + 1).toLong(),
            dataHora = "2026-04-08T15:00:00",
            valorTotal = total
        )
        mockVendas.add(novaVenda)
        mockVendasPorEvento.getOrPut(eventoId) { mutableListOf() }.add(novaVenda)
        return novaVenda
    }

    override suspend fun realizarVendaAvulsa(venda: Venda): Venda {
        delay(1000)
        venda.itens.forEach { itemVenda ->
            val indexArt = mockArtesanatos.indexOfFirst { it.id == itemVenda.artesanatoId }
            if (indexArt != -1) {
                val art = mockArtesanatos[indexArt]
                mockArtesanatos[indexArt] = art.copy(quantidade = art.quantidade - itemVenda.quantidade)
            }
        }
        val total = venda.itens.sumOf { it.precoPraticado * it.quantidade }
        val novaVenda = venda.copy(
            id = (mockVendas.size + 1).toLong(),
            dataHora = "2026-07-22T12:00:00",
            valorTotal = total
        )
        mockVendas.add(novaVenda)
        return novaVenda
    }

    override suspend fun updateStatusPagamento(
        eventoId: Long,
        vendaId: Long,
        status: StatusPagamento,
        formaPagamento: FormaPagamento?,
        valorPago: Double?
    ): Venda {
        delay(500)
        val listaEvento = mockVendasPorEvento[eventoId]
            ?: throw Exception("Venda não encontrada no evento $eventoId")
        val idxEvento = listaEvento.indexOfFirst { it.id == vendaId }
        if (idxEvento != -1) {
            var atualizada = listaEvento[idxEvento].copy(statusPagamento = status)
            if (formaPagamento != null) {
                atualizada = atualizada.copy(formaPagamento = formaPagamento)
            }
            if (valorPago != null) {
                atualizada = atualizada.copy(valorPago = valorPago)
            } else if (status == StatusPagamento.PAGO) {
                atualizada = atualizada.copy(valorPago = atualizada.valorTotal)
            }
            listaEvento[idxEvento] = atualizada
            val indexGlobal = mockVendas.indexOfFirst { it.id == vendaId }
            if (indexGlobal != -1) mockVendas[indexGlobal] = atualizada
            return atualizada
        }
        throw Exception("Venda não encontrada")
    }
}
