package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.ItemDoacao

interface ItemDoacaoRepository {
    suspend fun getDoacoes(categoria: String? = null, tamanho: String? = null): Result<List<ItemDoacao>>
    suspend fun getDoacaoById(id: Long): Result<ItemDoacao>
    suspend fun addDoacao(doacao: ItemDoacao): Result<ItemDoacao>
    suspend fun updateDoacao(id: Long, doacao: ItemDoacao): Result<ItemDoacao>
    suspend fun deleteDoacao(id: Long): Result<Unit>
}
