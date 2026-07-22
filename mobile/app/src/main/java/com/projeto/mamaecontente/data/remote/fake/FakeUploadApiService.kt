package com.projeto.mamaecontente.data.remote.fake

import com.projeto.mamaecontente.data.remote.UploadApiService
import kotlinx.coroutines.delay
import okhttp3.MultipartBody

class FakeUploadApiService : UploadApiService {

    override suspend fun uploadImage(file: MultipartBody.Part): Map<String, String> {
        delay(1000)
        return mapOf("url" to "https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg")
    }
}
