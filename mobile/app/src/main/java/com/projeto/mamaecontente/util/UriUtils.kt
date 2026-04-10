package com.projeto.mamaecontente.util

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

object UriUtils {
    /**
     * Converte uma Uri em um MultipartBody.Part para upload.
     * Cria um arquivo temporário no cache para realizar a leitura.
     */
    fun uriToMultipart(context: Context, uri: Uri, paramName: String): MultipartBody.Part? {
        val contentResolver = context.contentResolver
        val file = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")

        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData(paramName, file.name, requestFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
