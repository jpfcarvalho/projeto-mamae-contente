package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.ImageUploadRepository
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

sealed class ArtesanatoUiState {
    object Idle : ArtesanatoUiState()
    object Loading : ArtesanatoUiState()
    data class SuccessList(val artesanatos: List<ArtesanatoItem>) : ArtesanatoUiState()
    data class SuccessItem(val artesanato: ArtesanatoItem) : ArtesanatoUiState()
    object SuccessSave : ArtesanatoUiState()
    object SuccessDelete : ArtesanatoUiState()
    data class Error(val message: String) : ArtesanatoUiState()
}

@HiltViewModel
class ArtesanatoViewModel @Inject constructor(
    private val repository: ArtesanatoRepository,
    private val imageUploadRepository: ImageUploadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtesanatoUiState>(ArtesanatoUiState.Idle)
    val uiState: StateFlow<ArtesanatoUiState> = _uiState.asStateFlow()

    private val _artesanatos = MutableStateFlow<List<ArtesanatoItem>>(emptyList())
    val artesanatos: StateFlow<List<ArtesanatoItem>> = _artesanatos.asStateFlow()

    fun resetState() {
        _uiState.value = ArtesanatoUiState.Idle
    }

    fun getArtesanatos() {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading
            val result = repository.getArtesanatos()
            result.onSuccess { list ->
                _artesanatos.value = list
                _uiState.value = ArtesanatoUiState.SuccessList(list)
            }.onFailure { error ->
                _uiState.value = ArtesanatoUiState.Error(error.message ?: "Erro ao carregar artesanatos")
            }
        }
    }

    fun getArtesanatoById(id: Int) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading
            val result = repository.getArtesanatoById(id)
            result.onSuccess { artesanato ->
                _uiState.value = ArtesanatoUiState.SuccessItem(artesanato)
            }.onFailure { error ->
                _uiState.value = ArtesanatoUiState.Error(error.message ?: "Erro ao carregar artesanato")
            }
        }
    }

    fun addArtesanato(artesanato: ArtesanatoItem, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading

            var finalItem = artesanato

            if (imagePart != null) {
                val uploadResult = imageUploadRepository.uploadImage(imagePart)
                if (uploadResult.isSuccess) {
                    finalItem = artesanato.copy(urlImagem = uploadResult.getOrThrow())
                } else {
                    _uiState.value = ArtesanatoUiState.Error("Erro no upload da imagem: ${uploadResult.exceptionOrNull()?.message}")
                    return@launch
                }
            }

            val result = repository.addArtesanato(finalItem)
            result.onSuccess {
                _uiState.value = ArtesanatoUiState.SuccessSave
                getArtesanatos() // Reload list
            }.onFailure { error ->
                _uiState.value = ArtesanatoUiState.Error(error.message ?: "Erro ao salvar artesanato")
            }
        }
    }

    fun updateArtesanato(id: Int, artesanato: ArtesanatoItem, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading

            var finalItem = artesanato

            if (imagePart != null) {
                val uploadResult = imageUploadRepository.uploadImage(imagePart)
                if (uploadResult.isSuccess) {
                    finalItem = artesanato.copy(urlImagem = uploadResult.getOrThrow())
                } else {
                    _uiState.value = ArtesanatoUiState.Error("Erro no upload da imagem: ${uploadResult.exceptionOrNull()?.message}")
                    return@launch
                }
            }

            val result = repository.updateArtesanato(id, finalItem)
            result.onSuccess {
                _uiState.value = ArtesanatoUiState.SuccessSave
                getArtesanatos() // Reload list
            }.onFailure { error ->
                _uiState.value = ArtesanatoUiState.Error(error.message ?: "Erro ao atualizar artesanato")
            }
        }
    }

    fun deleteArtesanato(id: Int) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading
            val result = repository.deleteArtesanato(id)
            result.onSuccess {
                _uiState.value = ArtesanatoUiState.SuccessDelete
                getArtesanatos() // Reload list
            }.onFailure { error ->
                _uiState.value = ArtesanatoUiState.Error(error.message ?: "Erro ao deletar artesanato")
            }
        }
    }
}