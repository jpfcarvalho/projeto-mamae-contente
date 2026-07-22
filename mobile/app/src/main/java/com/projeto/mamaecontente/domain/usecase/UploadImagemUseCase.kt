package com.projeto.mamaecontente.domain.usecase

import com.projeto.mamaecontente.data.repository.ImageUploadRepository
import okhttp3.MultipartBody
import javax.inject.Inject

class UploadImagemUseCase @Inject constructor(
    private val imageUploadRepository: ImageUploadRepository
) {
    suspend operator fun invoke(imagePart: MultipartBody.Part?): Result<String?> {
        if (imagePart == null) return Result.success(null)
        return imageUploadRepository.uploadImage(imagePart)
    }
}
