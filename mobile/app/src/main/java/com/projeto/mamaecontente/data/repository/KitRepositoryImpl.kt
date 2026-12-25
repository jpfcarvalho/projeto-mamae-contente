package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.KitApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KitRepositoryImpl @Inject constructor(
    private val apiService: KitApiService
) : KitRepository {

    override suspend fun listarTodos(): Result<List<Kit>> =
        safeApiCall { fetchAllPages { page, size -> apiService.listarTodos(page, size) } }

    override suspend fun buscarPorId(id: Long): Result<Kit> = safeApiCall { apiService.buscarPorId(id) }

    override suspend fun criar(gestanteId: Long): Result<Kit> = safeApiCall { apiService.criar(gestanteId) }

    override suspend fun adicionarItem(kitId: Long, request: KitItemRequest): Result<Kit> = safeApiCall { apiService.adicionarItem(kitId, request) }

    override suspend fun removerItem(kitId: Long, kitItemId: Long): Result<Kit> = safeApiCall { apiService.removerItem(kitId, kitItemId) }

    override suspend fun entregar(kitId: Long): Result<Kit> = safeApiCall { apiService.entregar(kitId) }

    override suspend fun deletar(id: Long): Result<Unit> = safeApiCall {
        val response = apiService.deletar(id)
        if (response.isSuccessful) Unit else throw Exception("Erro ao deletar kit: ${response.code()}")
    }
}
