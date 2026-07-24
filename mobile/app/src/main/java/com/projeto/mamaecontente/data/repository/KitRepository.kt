package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest

interface KitRepository {
    suspend fun listarTodos(): Result<List<Kit>>
    suspend fun buscarPorId(id: Long): Result<Kit>
    suspend fun criar(gestanteId: Long): Result<Kit>
    suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit>
    suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit>
    suspend fun entregar(kitId: Long): Result<Kit>
    suspend fun deletar(id: Long): Result<Unit>
}
