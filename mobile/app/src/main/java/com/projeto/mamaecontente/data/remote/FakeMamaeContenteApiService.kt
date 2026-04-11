package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.*
import kotlinx.coroutines.delay
import okhttp3.MultipartBody
import retrofit2.Response

class FakeMamaeContenteApiService : MamaeContenteApiService {

    private val mockArtesanatos = mutableListOf(
        ArtesanatoItem(1, "Tapete de Crochê", "Lindo tapete artesanal", 45.0, 5, ""),
        ArtesanatoItem(2, "Bolsa de Macramê", "Bolsa ecológica sustentável", 80.0, 2, "")
    )

    private val mockDoacoes = mutableListOf(
        ItemDoacao(1L, "Body RN Menino", "Roupas", Tamanho.RN, Genero.M, 15, ""),
        ItemDoacao(2L, "Fralda Descartável P", "Fraldas", null, Genero.U, 50, ""),
        ItemDoacao(3L, "Carrinho de Rolimã", "Brinquedos", null, Genero.U, 2, "")
    )

    private val mockEventos = mutableListOf(
        EventoBazar(1L, "Bazar de Natal", "2025-12-01T09:00:00", null, "Sede da ONG", StatusEventoBazar.AGENDADO),
        EventoBazar(2L, "Feira de Verão", "2026-01-15T10:00:00", null, "Praça Central", StatusEventoBazar.OCORRENDO)
    )

    private val mockVendas = mutableListOf<Venda>()

    override suspend fun getArtesanatos(): List<ArtesanatoItem> {
        delay(800)
        return mockArtesanatos.toList()
    }

    override suspend fun getArtesanatoById(id: Int): ArtesanatoItem {
        delay(500)
        return mockArtesanatos.find { it.id == id } ?: throw Exception("Artesanato não encontrado")
    }

    override suspend fun addArtesanato(artesanato: ArtesanatoItem): Response<Void> {
        delay(500)
        val novoId = (mockArtesanatos.maxOfOrNull { it.id ?: 0 } ?: 0) + 1
        mockArtesanatos.add(artesanato.copy(id = novoId))
        return Response.success(null)
    }

    override suspend fun updateArtesanato(id: Int, artesanato: ArtesanatoItem): Response<Void> {
        delay(500)
        val index = mockArtesanatos.indexOfFirst { it.id == id }
        if (index != -1) {
            mockArtesanatos[index] = artesanato.copy(id = id)
            return Response.success(null)
        }
        throw Exception("Artesanato não encontrado")
    }

    override suspend fun deleteArtesanato(id: Int): Response<Void> {
        delay(500)
        mockArtesanatos.removeAll { it.id == id }
        return Response.success(null)
    }

    override suspend fun getDoacoes(categoria: String?, tamanho: String?): List<ItemDoacao> {
        delay(800)
        var filtrados = mockDoacoes.toList()
        if (categoria != null) {
            filtrados = filtrados.filter { it.categoria.equals(categoria, ignoreCase = true) }
        }
        if (tamanho != null) {
            filtrados = filtrados.filter { it.tamanho?.name == tamanho }
        }
        return filtrados
    }

    override suspend fun getDoacaoById(id: Long): ItemDoacao {
        delay(500)
        return mockDoacoes.find { it.id == id } ?: throw Exception("Doação não encontrada")
    }

    override suspend fun addDoacao(doacao: ItemDoacao): ItemDoacao {
        delay(500)
        val novoId = (mockDoacoes.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1L
        val nova = doacao.copy(id = novoId)
        mockDoacoes.add(nova)
        return nova
    }

    override suspend fun updateDoacao(id: Long, doacao: ItemDoacao): ItemDoacao {
        delay(500)
        val index = mockDoacoes.indexOfFirst { it.id == id }
        if (index != -1) {
            val atualizada = doacao.copy(id = id)
            mockDoacoes[index] = atualizada
            return atualizada
        }
        throw Exception("Doação não encontrada")
    }

    override suspend fun deleteDoacao(id: Long): Response<Void> {
        delay(500)
        mockDoacoes.removeAll { it.id == id }
        return Response.success(null)
    }

    override suspend fun uploadImage(file: MultipartBody.Part): Map<String, String> {
        delay(1000)
        return mapOf("url" to "https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg")
    }

    // --- BAZAR MOCKS ---

    override suspend fun getEventos(): List<EventoBazar> {
        delay(800)
        return mockEventos.toList()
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
        return mockVendas.toList()
    }

    override suspend fun realizarVenda(eventoId: Long, venda: Venda): Venda {
        delay(1000)
        // No mock, baixamos o estoque dos itens
        venda.itens.forEach { itemVenda ->
            val indexArt = mockArtesanatos.indexOfFirst { it.id == itemVenda.artesanatoId.toInt() }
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
        return novaVenda
    }

    override suspend fun updateStatusPagamento(eventoId: Long, vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?): Venda {
        delay(500)
        val index = mockVendas.indexOfFirst { it.id == vendaId }
        if (index != -1) {
            var atualizada = mockVendas[index].copy(statusPagamento = status)
            if (formaPagamento != null) {
                atualizada = atualizada.copy(formaPagamento = formaPagamento)
            }
            mockVendas[index] = atualizada
            return atualizada
        }
        throw Exception("Venda não encontrada")
    }
}
