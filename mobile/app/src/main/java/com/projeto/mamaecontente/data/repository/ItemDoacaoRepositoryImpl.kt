package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.DoacaoApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItemDoacaoRepositoryImpl @Inject constructor(
    private val apiService: DoacaoApiService
) : ItemDoacaoRepository {

    override suspend fun getDoacoes(categoria: String?, tamanho: String?): Result<List<ItemDoacao>> {
        return safeApiCall { fetchAllPages { page, size -> apiService.getDoacoes(categoria, tamanho, page, size) } }
    }

    override suspend fun getDoacaoById(id: Long): Result<ItemDoacao> {
        return safeApiCall { apiService.getDoacaoById(id) }
    }

    override suspend fun addDoacao(doacao: ItemDoacao): Result<ItemDoacao> {
        return safeApiCall { apiService.addDoacao(doacao) }
    }

    override suspend fun updateDoacao(id: Long, doacao: ItemDoacao): Result<ItemDoacao> {
        return safeApiCall { apiService.updateDoacao(id, doacao) }
    }

    override suspend fun deleteDoacao(id: Long): Result<Unit> {
        return safeApiCall {
            val response = apiService.deleteDoacao(id)
            if (response.isSuccessful) Unit
            else throw Exception("Erro ao deletar doação: ${response.code()}")
        }
    }
}
