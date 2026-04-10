package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.MamaeContenteApiService
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageUploadRepositoryImpl @Inject constructor(
    private val apiService: MamaeContenteApiService
) : ImageUploadRepository {

    override suspend fun uploadImage(file: MultipartBody.Part): Result<String> {
        return try {
            val response = apiService.uploadImage(file)
            val url = response["url"]
            if (url != null) {
                Result.success(url)
            } else {
                Result.failure(Exception("URL não retornada pelo servidor"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
