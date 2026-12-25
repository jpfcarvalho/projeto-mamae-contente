package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.GestanteApiService
import com.projeto.mamaecontente.data.remote.PageResponse
import com.projeto.mamaecontente.data.remote.toPageResponse
import com.projeto.mamaecontente.domain.model.Gestante
import kotlinx.coroutines.delay

class FakeGestanteApiService : GestanteApiService {

    private val mockGestantes = mutableListOf(
        Gestante(1L, "Maria Silva", "Rua A, 123", "(11) 99999-0001", "2026-12-15", "2026-07-01", "Primigesta"),
        Gestante(2L, "Ana Oliveira", "Rua B, 456", "(11) 99999-0002", "2026-11-20", "2026-07-01", null)
    )

    override suspend fun listarTodas(page: Int, size: Int): PageResponse<Gestante> {
        delay(500)
        return mockGestantes.toList().toPageResponse(page, size)
    }

    override suspend fun buscarPorId(id: Long): Gestante {
        delay(300)
        return mockGestantes.find { it.id == id } ?: throw Exception("Gestante não encontrada")
    }

    override suspend fun criar(gestante: Gestante): Gestante {
        delay(500)
        val novoId = (mockGestantes.maxOfOrNull { it.id } ?: 0L) + 1L
        val nova = gestante.copy(id = novoId)
        mockGestantes.add(nova)
        return nova
    }

    override suspend fun atualizar(id: Long, gestante: Gestante): Gestante {
        delay(500)
        val index = mockGestantes.indexOfFirst { it.id == id }
        if (index != -1) {
            mockGestantes[index] = gestante.copy(id = id)
            return mockGestantes[index]
        }
        throw Exception("Gestante não encontrada")
    }

    override suspend fun deletar(id: Long): retrofit2.Response<Void> {
        delay(500)
        mockGestantes.removeAll { it.id == id }
        return retrofit2.Response.success(null)
    }
}
