package com.projeto.mamaecontente.util

inline fun <T> safeApiCall(action: () -> T): Result<T> {
    return try {
        Result.success(action())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
