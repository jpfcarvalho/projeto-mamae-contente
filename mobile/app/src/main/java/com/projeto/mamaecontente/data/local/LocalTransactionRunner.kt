package com.projeto.mamaecontente.data.local

import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton

interface LocalTransactionRunner {
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

@Singleton
class RoomLocalTransactionRunner @Inject constructor(
    private val database: AppDatabase
) : LocalTransactionRunner {
    override suspend fun <T> runInTransaction(block: suspend () -> T): T {
        return database.withTransaction { block() }
    }
}
