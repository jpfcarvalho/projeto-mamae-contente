package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VendaRepositoryImpl @Inject constructor(
    private val apiService: VendaApiService
) : VendaRepository {

    override suspend fun getVendaById(vendaId: Long): Result<Venda> =
        safeApiCall { apiService.getVendaById(vendaId) }

    override suspend fun listarVendasBazar(): Result<List<Venda>> =
        safeApiCall { apiService.listarVendasBazar() }

    override suspend fun listarVendasAvulsas(): Result<List<Venda>> =
        safeApiCall { apiService.listarVendasAvulsas() }

    override suspend fun quitarVenda(
        vendaId: Long,
        status: StatusPagamento,
        formaPagamento: FormaPagamento?,
        valorPago: Double?
    ): Result<Venda> =
        safeApiCall { apiService.quitarVenda(vendaId, status, formaPagamento, valorPago) }

    override suspend fun deletarVenda(vendaId: Long): Result<Unit> =
        safeApiCall {
            val response = apiService.deletarVenda(vendaId)
            if (!response.isSuccessful) {
                throw Exception("Erro ao deletar venda (HTTP ${response.code()})")
            }
        }
}
