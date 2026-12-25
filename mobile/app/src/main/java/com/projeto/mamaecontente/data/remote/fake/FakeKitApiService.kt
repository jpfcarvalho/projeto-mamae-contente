package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.KitApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.remote.toPageResponse
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItem
import com.projeto.mamaecontente.domain.model.KitItemRequest
import kotlinx.coroutines.delay

class FakeKitApiService : KitApiService {

    private val mockKits = mutableListOf(
        Kit(1L, 1L, "Maria Silva", null, null, "MONTAGEM", "2026-07-10T10:00:00", null, listOf(
            KitItem(1L, 1L, 100L, "Fralda RN", 5)
        )),
        Kit(2L, 2L, "Ana Oliveira", "Pedro", "2026-11-25", "ENTREGUE", "2026-07-05T08:00:00", "2026-07-06T14:00:00", listOf(
            KitItem(2L, 2L, 101L, "Body RN", 3)
        ))
    )

    override suspend fun listarTodos(page: Int, size: Int): PageResponse<Kit> {
        delay(500)
        return mockKits.toList().toPageResponse(page, size)
    }

    override suspend fun buscarPorId(id: Long): Kit {
        delay(300)
        return mockKits.find { it.id == id } ?: throw Exception("Kit não encontrado")
    }

    override suspend fun criar(gestanteId: Long): Kit {
        delay(500)
        val novoId = (mockKits.maxOfOrNull { it.id } ?: 0L) + 1L
        val novo = Kit(
            id = novoId, gestanteId = gestanteId, gestanteNome = "Gestante $gestanteId",
            status = "MONTAGEM"
        )
        mockKits.add(novo)
        return novo
    }

    override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Kit {
        delay(300)
        val kit = mockKits.find { it.id == kitId } ?: throw Exception("Kit não encontrado")
        val itemId = (kit.itens.maxOfOrNull { it.id } ?: 0L) + 1L
        val novoItem = KitItem(itemId, kitId, request.itemDoacaoId, "Item #${request.itemDoacaoId}", request.quantidade)
        val updated = kit.copy(itens = kit.itens + novoItem)
        val index = mockKits.indexOfFirst { it.id == kitId }
        mockKits[index] = updated
        return updated
    }

    override suspend fun removerItem(kitId: Long, kitItemId: Long): Kit {
        delay(300)
        val kit = mockKits.find { it.id == kitId } ?: throw Exception("Kit não encontrado")
        val updated = kit.copy(itens = kit.itens.filter { it.id != kitItemId })
        val index = mockKits.indexOfFirst { it.id == kitId }
        mockKits[index] = updated
        return updated
    }

    override suspend fun entregar(kitId: Long): Kit {
        delay(300)
        val kit = mockKits.find { it.id == kitId } ?: throw Exception("Kit não encontrado")
        val updated = kit.copy(status = "ENTREGUE")
        val index = mockKits.indexOfFirst { it.id == kitId }
        mockKits[index] = updated
        return updated
    }

    override suspend fun deletar(id: Long): retrofit2.Response<Void> {
        delay(500)
        mockKits.removeAll { it.id == id }
        return retrofit2.Response.success(null)
    }
}
