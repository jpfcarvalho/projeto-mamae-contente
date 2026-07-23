package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface VendaApiService {
    @GET("api/vendas/{id}")
    suspend fun getVendaById(@Path("id") vendaId: Long): Venda

    @PATCH("api/vendas/{vendaId}/pagamento")
    suspend fun quitarVenda(
        @Path("vendaId") vendaId: Long,
        @Query("status") status: StatusPagamento,
        @Query("formaPagamento") formaPagamento: FormaPagamento? = null,
        @Query("valorPago") valorPago: Double? = null
    ): Venda

    @GET("api/vendas/bazar")
    suspend fun listarVendasBazar(): List<Venda>

    @GET("api/vendas/avulsas")
    suspend fun listarVendasAvulsas(): List<Venda>

    @DELETE("api/vendas/{vendaId}")
    suspend fun deletarVenda(@Path("vendaId") vendaId: Long): Response<Unit>
}
