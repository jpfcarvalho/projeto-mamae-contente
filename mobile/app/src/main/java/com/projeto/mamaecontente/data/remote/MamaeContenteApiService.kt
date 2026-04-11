package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface MamaeContenteApiService {

    @Multipart
    @POST("api/upload")
    suspend fun uploadImage(@Part file: MultipartBody.Part): Map<String, String>

    @GET("api/artesanatos")
    suspend fun getArtesanatos(): List<ArtesanatoItem>

    @GET("api/artesanatos/{id}")
    suspend fun getArtesanatoById(@Path("id") id: Int): ArtesanatoItem

    @POST("api/artesanatos")
    suspend fun addArtesanato(@Body artesanato: ArtesanatoItem): Response<Void>

    @PUT("api/artesanatos/{id}")
    suspend fun updateArtesanato(@Path("id") id: Int, @Body artesanato: ArtesanatoItem): Response<Void>

    @DELETE("api/artesanatos/{id}")
    suspend fun deleteArtesanato(@Path("id") id: Int): Response<Void>

    // --- DOAÇÕES ---

    @GET("api/doacoes")
    suspend fun getDoacoes(
        @Query("categoria") categoria: String? = null,
        @Query("tamanho") tamanho: String? = null
    ): List<ItemDoacao>

    @GET("api/doacoes/{id}")
    suspend fun getDoacaoById(@Path("id") id: Long): ItemDoacao

    @POST("api/doacoes")
    suspend fun addDoacao(@Body doacao: ItemDoacao): ItemDoacao

    @PUT("api/doacoes/{id}")
    suspend fun updateDoacao(@Path("id") id: Long, @Body doacao: ItemDoacao): ItemDoacao

    @DELETE("api/doacoes/{id}")
    suspend fun deleteDoacao(@Path("id") id: Long): Response<Void>

    // --- BAZAR (EVENTOS E VENDAS) ---

    @GET("api/eventos")
    suspend fun getEventos(): List<EventoBazar>

    @GET("api/eventos/{id}")
    suspend fun getEventoById(@Path("id") id: Long): EventoBazar

    @POST("api/eventos")
    suspend fun createEvento(@Body evento: EventoBazar): EventoBazar

    @PUT("api/eventos/{id}")
    suspend fun updateEvento(@Path("id") id: Long, @Body evento: EventoBazar): EventoBazar

    @PATCH("api/eventos/{id}/status")
    suspend fun updateStatusEvento(
        @Path("id") id: Long,
        @Query("status") status: StatusEventoBazar
    ): EventoBazar

    @GET("api/eventos/{eventoId}/vendas")
    suspend fun getVendasEvento(@Path("eventoId") eventoId: Long): List<Venda>

    @POST("api/eventos/{eventoId}/vendas")
    suspend fun realizarVenda(
        @Path("eventoId") eventoId: Long,
        @Body venda: Venda
    ): Venda

    @PATCH("api/eventos/{eventoId}/vendas/{vendaId}/pagamento")
    suspend fun updateStatusPagamento(
        @Path("eventoId") eventoId: Long,
        @Path("vendaId") vendaId: Long,
        @Query("status") status: StatusPagamento,
        @Query("formaPagamento") formaPagamento: FormaPagamento? = null
    ): Venda
}
