package com.projeto.mamaecontente.util

import kotlinx.coroutines.CancellationException

inline fun <T> safeApiCall(action: () -> T): Result<T> {
    return try {
        Result.success(action())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
