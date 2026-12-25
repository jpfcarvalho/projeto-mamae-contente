package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import retrofit2.http.*

interface EventoBazarApiService {

    @GET("api/eventos")
    suspend fun getEventos(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<EventoBazar>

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

    @POST("api/vendas/avulsas")
    suspend fun realizarVendaAvulsa(@Body venda: Venda): Venda

    @PATCH("api/eventos/{eventoId}/vendas/{vendaId}/pagamento")
    suspend fun updateStatusPagamento(
        @Path("eventoId") eventoId: Long,
        @Path("vendaId") vendaId: Long,
        @Query("status") status: StatusPagamento,
        @Query("formaPagamento") formaPagamento: FormaPagamento? = null,
        @Query("valorPago") valorPago: Double? = null
    ): Venda
}
