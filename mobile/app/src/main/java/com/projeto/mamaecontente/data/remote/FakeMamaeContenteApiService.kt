package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import kotlinx.coroutines.delay
import okhttp3.MultipartBody
import retrofit2.Response

class FakeMamaeContenteApiService : MamaeContenteApiService {

    override suspend fun uploadImage(file: MultipartBody.Part): Map<String, String> {
        delay(1000)
        return mapOf("url" to "https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg")
    }

    private val mockArtesanatos = mutableListOf(
        ArtesanatoItem(1, "Tapete de Crochê", "Lindo tapete artesanal", 45.0, 5, ""),
        ArtesanatoItem(2, "Bolsa de Macramê", "Bolsa ecológica sustentável", 80.0, 2, "")
    )

    private val mockDoacoes = mutableListOf(
        ItemDoacao(1L, "Body RN Menino", "Roupas", Tamanho.RN, Genero.M, 15, ""),
        ItemDoacao(2L, "Fralda Descartável P", "Fraldas", null, Genero.U, 50, ""),
        ItemDoacao(3L, "Carrinho de Rolimã", "Brinquedos", null, Genero.U, 2, "")
    )

    override suspend fun getArtesanatos(): List<ArtesanatoItem> {
        delay(800) // Simula delay de rede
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
}