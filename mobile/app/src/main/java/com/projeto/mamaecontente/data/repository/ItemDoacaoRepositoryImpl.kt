package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.MamaeContenteApiService
import com.projeto.mamaecontente.domain.model.ItemDoacao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItemDoacaoRepositoryImpl @Inject constructor(
    private val apiService: MamaeContenteApiService
) : ItemDoacaoRepository {

    override suspend fun getDoacoes(categoria: String?, tamanho: String?): Result<List<ItemDoacao>> {
        return try {
            val response = apiService.getDoacoes(categoria, tamanho)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDoacaoById(id: Long): Result<ItemDoacao> {
        return try {
            val response = apiService.getDoacaoById(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addDoacao(doacao: ItemDoacao): Result<ItemDoacao> {
        return try {
            val response = apiService.addDoacao(doacao)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateDoacao(id: Long, doacao: ItemDoacao): Result<ItemDoacao> {
        return try {
            val response = apiService.updateDoacao(id, doacao)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDoacao(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteDoacao(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao deletar doação: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
