package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.DoacaoFinanceiraApiService
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.FormaPagamento
import kotlinx.coroutines.delay
import retrofit2.Response

class FakeDoacaoFinanceiraApiService : DoacaoFinanceiraApiService {

    private val mockDoacoes = mutableListOf(
        DoacaoFinanceira(1L, 100.0, FormaPagamento.PIX, "2026-07-21T14:00:00", "João Silva"),
        DoacaoFinanceira(2L, 50.0, FormaPagamento.DINHEIRO, "2026-07-20T10:00:00", "Maria Souza")
    )

    override suspend fun criar(dto: DoacaoFinanceira): DoacaoFinanceira {
        delay(500)
        val novoId = (mockDoacoes.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1L
        val nova = dto.copy(id = novoId, dataHora = "2026-07-22T12:00:00")
        mockDoacoes.add(nova)
        return nova
    }

    override suspend fun listar(): List<DoacaoFinanceira> {
        delay(300)
        return mockDoacoes.toList()
    }

    override suspend fun deletar(id: Long): Response<Unit> {
        delay(300)
        mockDoacoes.removeAll { it.id == id }
        return Response.success(null)
    }
}
