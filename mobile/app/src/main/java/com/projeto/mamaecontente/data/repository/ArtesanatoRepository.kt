package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.ArtesanatoItem

interface ArtesanatoRepository {
    suspend fun getArtesanatos(): Result<List<ArtesanatoItem>>
    suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem>
    suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem>
    suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem>
    suspend fun deleteArtesanato(id: Long): Result<Unit>
}