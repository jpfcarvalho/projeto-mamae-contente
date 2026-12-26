package com.projeto.mamaecontente.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface EventoBazarCacheDao {

    @Query("SELECT * FROM evento_bazar_cache ORDER BY dataInicio DESC")
    suspend fun getAll(): List<EventoBazarCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EventoBazarCacheEntity>)

    @Query("DELETE FROM evento_bazar_cache")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<EventoBazarCacheEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}
