package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import retrofit2.Response
import retrofit2.http.*

interface ArtesanatoApiService {

    @GET("api/artesanatos")
    suspend fun getArtesanatos(): List<ArtesanatoItem>

    @GET("api/artesanatos/{id}")
    suspend fun getArtesanatoById(@Path("id") id: Long): ArtesanatoItem

    @POST("api/artesanatos")
    suspend fun addArtesanato(@Body artesanato: ArtesanatoItem): Response<Void>

    @PUT("api/artesanatos/{id}")
    suspend fun updateArtesanato(@Path("id") id: Long, @Body artesanato: ArtesanatoItem): Response<Void>

    @DELETE("api/artesanatos/{id}")
    suspend fun deleteArtesanato(@Path("id") id: Long): Response<Void>
}
