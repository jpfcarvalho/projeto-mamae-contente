package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.UploadApiService
import com.projeto.mamaecontente.util.safeApiCall
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageUploadRepositoryImpl @Inject constructor(
    private val apiService: UploadApiService
) : ImageUploadRepository {

    override suspend fun uploadImage(file: MultipartBody.Part): Result<String> {
        return safeApiCall {
            val response = apiService.uploadImage(file)
            response["url"] ?: throw Exception("URL não retornada pelo servidor")
        }
    }
}
