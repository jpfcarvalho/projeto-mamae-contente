package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.DoacaoApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.remote.toPageResponse
import com.projeto.mamaecontente.domain.model.Genero
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import kotlinx.coroutines.delay
import retrofit2.Response

class FakeDoacaoApiService : DoacaoApiService {

    private val mockDoacoes = mutableListOf(
        ItemDoacao(1L, "Body RN Menino", "Roupas", Tamanho.RN, Genero.M, 15, ""),
        ItemDoacao(2L, "Fralda Descartável P", "Fraldas", null, Genero.U, 50, ""),
        ItemDoacao(3L, "Carrinho de Rolimã", "Brinquedos", null, Genero.U, 2, "")
    )

    override suspend fun getDoacoes(categoria: String?, tamanho: String?, page: Int, size: Int): PageResponse<ItemDoacao> {
        delay(800)
        var filtrados = mockDoacoes.toList()
        if (categoria != null) {
            filtrados = filtrados.filter { it.categoria.equals(categoria, ignoreCase = true) }
        }
        if (tamanho != null) {
            filtrados = filtrados.filter { it.tamanho?.name == tamanho }
        }
        return filtrados.toPageResponse(page, size)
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
