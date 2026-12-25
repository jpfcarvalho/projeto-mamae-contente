package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.ArtesanatoApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.remote.toPageResponse
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import kotlinx.coroutines.delay
import retrofit2.Response

class FakeArtesanatoApiService : ArtesanatoApiService {

    private val mockArtesanatos = mutableListOf(
        ArtesanatoItem(1L, "Tapete de Crochê", "Lindo tapete artesanal", 45.0, 5, ""),
        ArtesanatoItem(2L, "Bolsa de Macramê", "Bolsa ecológica sustentável", 80.0, 2, "")
    )

    override suspend fun getArtesanatos(page: Int, size: Int): PageResponse<ArtesanatoItem> {
        delay(800)
        return mockArtesanatos.toList().toPageResponse(page, size)
    }

    override suspend fun getArtesanatoById(id: Long): ArtesanatoItem {
        delay(500)
        return mockArtesanatos.find { it.id == id } ?: throw Exception("Artesanato não encontrado")
    }

    override suspend fun addArtesanato(artesanato: ArtesanatoItem): ArtesanatoItem {
        delay(500)
        val novoId = (mockArtesanatos.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1L
        val novo = artesanato.copy(id = novoId)
        mockArtesanatos.add(novo)
        return novo
    }

    override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): ArtesanatoItem {
        delay(500)
        val index = mockArtesanatos.indexOfFirst { it.id == id }
        if (index != -1) {
            mockArtesanatos[index] = artesanato.copy(id = id)
            return mockArtesanatos[index]
        }
        throw Exception("Artesanato não encontrado")
    }

    override suspend fun deleteArtesanato(id: Long): Response<Void> {
        delay(500)
        mockArtesanatos.removeAll { it.id == id }
        return Response.success(null)
    }
}
