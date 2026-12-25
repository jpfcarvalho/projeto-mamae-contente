package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda

interface VendaRepository {
    suspend fun getVendaById(vendaId: Long): Result<Venda>
    suspend fun listarVendasBazar(): Result<List<Venda>>
    suspend fun listarVendasAvulsas(): Result<List<Venda>>
    suspend fun quitarVenda(
        vendaId: Long,
        status: StatusPagamento,
        formaPagamento: FormaPagamento? = null,
        valorPago: Double? = null
    ): Result<Venda>
    suspend fun deletarVenda(vendaId: Long): Result<Unit>
}
