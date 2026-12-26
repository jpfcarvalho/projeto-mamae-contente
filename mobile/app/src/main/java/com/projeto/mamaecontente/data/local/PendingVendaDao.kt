package com.projeto.mamaecontente.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingVendaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: PendingVendaEntity)

    @Query("SELECT * FROM pending_vendas ORDER BY criadaEm ASC")
    fun observeAll(): Flow<List<PendingVendaEntity>>

    @Query("SELECT COUNT(*) FROM pending_vendas")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM pending_vendas WHERE clientRequestId = :clientRequestId LIMIT 1")
    suspend fun getById(clientRequestId: String): PendingVendaEntity?

    @Query("SELECT * FROM pending_vendas WHERE status IN ('PENDENTE', 'SINCRONIZANDO') ORDER BY criadaEm ASC")
    suspend fun getSyncable(): List<PendingVendaEntity>

    @Query("UPDATE pending_vendas SET status = :status, tentativas = :tentativas, ultimoErro = :ultimoErro WHERE clientRequestId = :clientRequestId")
    suspend fun updateStatus(clientRequestId: String, status: String, tentativas: Int, ultimoErro: String?)

    @Query("DELETE FROM pending_vendas WHERE clientRequestId = :clientRequestId")
    suspend fun deleteById(clientRequestId: String)
}
