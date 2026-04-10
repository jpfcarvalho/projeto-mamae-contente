package com.projeto.mamaecontente.data.repository

import okhttp3.MultipartBody

interface ImageUploadRepository {
    /**
     * Faz o upload de uma imagem para o servidor.
     * @param file O arquivo formatado como MultipartBody.Part
     * @return Result com a URL da imagem se houver sucesso
     */
    suspend fun uploadImage(file: MultipartBody.Part): Result<String>
}
