package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.MamaeContenteApiService
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtesanatoRepositoryImpl @Inject constructor(
    private val apiService: MamaeContenteApiService
) : ArtesanatoRepository {

    override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> {
        return try {
            val response = apiService.getArtesanatos()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getArtesanatoById(id: Int): Result<ArtesanatoItem> {
        return try {
            val response = apiService.getArtesanatoById(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<Unit> {
        return try {
            val response = apiService.addArtesanato(artesanato)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao adicionar artesanato: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateArtesanato(id: Int, artesanato: ArtesanatoItem): Result<Unit> {
        return try {
            val response = apiService.updateArtesanato(id, artesanato)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao atualizar artesanato: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteArtesanato(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteArtesanato(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao deletar artesanato: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}