package com.projeto.mamaecontente.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ArtesanatoCacheDao {

    @Query("SELECT * FROM artesanato_cache ORDER BY nome ASC")
    suspend fun getAll(): List<ArtesanatoCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ArtesanatoCacheEntity>)

    @Query("DELETE FROM artesanato_cache")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<ArtesanatoCacheEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }

    @Query("UPDATE artesanato_cache SET quantidade = MAX(0, quantidade - :qtd) WHERE id = :id")
    suspend fun decrementarEstoque(id: Long, qtd: Int)

    @Query("UPDATE artesanato_cache SET quantidade = quantidade + :qtd WHERE id = :id")
    suspend fun incrementarEstoque(id: Long, qtd: Int)
}
