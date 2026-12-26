package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.GestanteApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.Gestante
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GestanteRepositoryImpl @Inject constructor(
    private val apiService: GestanteApiService
) : GestanteRepository {

    override suspend fun listarTodas(): Result<List<Gestante>> =
        safeApiCall { fetchAllPages { page, size -> apiService.listarTodas(page, size) } }

    override suspend fun buscarPorId(id: Long): Result<Gestante> = safeApiCall { apiService.buscarPorId(id) }

    override suspend fun salvar(gestante: Gestante): Result<Gestante> = safeApiCall { apiService.criar(gestante) }

    override suspend fun atualizar(id: Long, gestante: Gestante): Result<Gestante> = safeApiCall { apiService.atualizar(id, gestante) }

    override suspend fun deletar(id: Long): Result<Unit> = safeApiCall {
        val response = apiService.deletar(id)
        if (response.isSuccessful) {
            Unit
        } else if (response.code() == 409) {
            throw Exception("Não é possível excluir esta gestante pois existem kits vinculados a ela.")
        } else {
            throw Exception("Erro ao excluir gestante (${response.code()}).")
        }
    }
}
