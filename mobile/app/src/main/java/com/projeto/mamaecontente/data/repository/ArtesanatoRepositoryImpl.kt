package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.ArtesanatoApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtesanatoRepositoryImpl @Inject constructor(
    private val apiService: ArtesanatoApiService
) : ArtesanatoRepository {

    override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> {
        return safeApiCall { fetchAllPages { page, size -> apiService.getArtesanatos(page, size) } }
    }

    override suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem> {
        return safeApiCall { apiService.getArtesanatoById(id) }
    }

    override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
        return safeApiCall { apiService.addArtesanato(artesanato) }
    }

    override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
        return safeApiCall { apiService.updateArtesanato(id, artesanato) }
    }

    override suspend fun deleteArtesanato(id: Long): Result<Unit> {
        return safeApiCall {
            val response = apiService.deleteArtesanato(id)
            if (response.isSuccessful) Unit
            else throw Exception("Erro ao deletar artesanato: ${response.code()}")
        }
    }
}
