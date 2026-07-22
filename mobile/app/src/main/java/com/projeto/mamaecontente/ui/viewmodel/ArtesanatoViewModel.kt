package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.usecase.UploadImagemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

sealed class ArtesanatoUiState {
    object Idle : ArtesanatoUiState()
    object Loading : ArtesanatoUiState()
    data class SuccessList(val artesanatos: List<ArtesanatoItem>) : ArtesanatoUiState()
    data class SuccessItem(val artesanato: ArtesanatoItem) : ArtesanatoUiState()
    data class Error(val message: String) : ArtesanatoUiState()
}

sealed class ArtesanatoEvent {
    object SuccessSave : ArtesanatoEvent()
    object SuccessDelete : ArtesanatoEvent()
    data class SuccessItem(val artesanato: ArtesanatoItem) : ArtesanatoEvent()
    data class Error(val message: String) : ArtesanatoEvent()
}

@HiltViewModel
class ArtesanatoViewModel @Inject constructor(
    private val repository: ArtesanatoRepository,
    private val uploadImagemUseCase: UploadImagemUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtesanatoUiState>(ArtesanatoUiState.Idle)
    val uiState: StateFlow<ArtesanatoUiState> = _uiState.asStateFlow()

    private val _artesanatos = MutableStateFlow<List<ArtesanatoItem>>(emptyList())
    val artesanatos: StateFlow<List<ArtesanatoItem>> = _artesanatos.asStateFlow()

    private val _events = MutableSharedFlow<ArtesanatoEvent>()
    val events: SharedFlow<ArtesanatoEvent> = _events.asSharedFlow()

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

    fun getArtesanatoById(id: Long) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading
            val result = repository.getArtesanatoById(id)
            _uiState.value = ArtesanatoUiState.Idle
            result.onSuccess { artesanato ->
                _events.emit(ArtesanatoEvent.SuccessItem(artesanato))
            }.onFailure { error ->
                _events.emit(ArtesanatoEvent.Error(error.message ?: "Erro ao carregar artesanato"))
            }
        }
    }

    fun addArtesanato(artesanato: ArtesanatoItem, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading

            val urlResult = uploadImagemUseCase(imagePart)
            if (urlResult.isFailure) {
                _uiState.value = ArtesanatoUiState.Idle
                _events.emit(ArtesanatoEvent.Error("Erro no upload da imagem: ${urlResult.exceptionOrNull()?.message}"))
                return@launch
            }

            val url = urlResult.getOrNull()
            val finalItem = if (url != null) artesanato.copy(urlImagem = url) else artesanato

            val result = repository.addArtesanato(finalItem)
            _uiState.value = ArtesanatoUiState.Idle
            result.onSuccess {
                _events.emit(ArtesanatoEvent.SuccessSave)
                getArtesanatos()
            }.onFailure { error ->
                _events.emit(ArtesanatoEvent.Error(error.message ?: "Erro ao salvar artesanato"))
            }
        }
    }

    fun updateArtesanato(id: Long, artesanato: ArtesanatoItem, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading

            val urlResult = uploadImagemUseCase(imagePart)
            if (urlResult.isFailure) {
                _uiState.value = ArtesanatoUiState.Idle
                _events.emit(ArtesanatoEvent.Error("Erro no upload da imagem: ${urlResult.exceptionOrNull()?.message}"))
                return@launch
            }

            val url = urlResult.getOrNull()
            val finalItem = if (url != null) artesanato.copy(urlImagem = url) else artesanato

            val result = repository.updateArtesanato(id, finalItem)
            _uiState.value = ArtesanatoUiState.Idle
            result.onSuccess {
                _events.emit(ArtesanatoEvent.SuccessSave)
                getArtesanatos()
            }.onFailure { error ->
                _events.emit(ArtesanatoEvent.Error(error.message ?: "Erro ao atualizar artesanato"))
            }
        }
    }

    fun deleteArtesanato(id: Long) {
        viewModelScope.launch {
            _uiState.value = ArtesanatoUiState.Loading
            val result = repository.deleteArtesanato(id)
            _uiState.value = ArtesanatoUiState.Idle
            result.onSuccess {
                _events.emit(ArtesanatoEvent.SuccessDelete)
                getArtesanatos()
            }.onFailure { error ->
                _events.emit(ArtesanatoEvent.Error(error.message ?: "Erro ao deletar artesanato"))
            }
        }
    }
}
