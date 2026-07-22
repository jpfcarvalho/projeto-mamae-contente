package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem

interface CaixaRepository {
    suspend fun getConsolidado(): Result<CaixaConsolidado>
    suspend fun getFiados(): Result<List<FiadoItem>>
    suspend fun getExtrato(): Result<List<ExtratoItem>>
}
