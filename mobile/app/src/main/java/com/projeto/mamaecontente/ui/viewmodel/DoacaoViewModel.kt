package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ItemDoacaoRepository
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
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

sealed class DoacaoUiState {
    object Idle : DoacaoUiState()
    object Loading : DoacaoUiState()
    data class SuccessList(val doacoes: List<ItemDoacao>) : DoacaoUiState()
    data class Error(val message: String) : DoacaoUiState()
}

sealed class DoacaoEvent {
    object SuccessSave : DoacaoEvent()
    object SuccessDelete : DoacaoEvent()
    data class SuccessItem(val doacao: ItemDoacao) : DoacaoEvent()
    data class Error(val message: String) : DoacaoEvent()
}

@HiltViewModel
class DoacaoViewModel @Inject constructor(
    private val repository: ItemDoacaoRepository,
    private val uploadImagemUseCase: UploadImagemUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DoacaoUiState>(DoacaoUiState.Idle)
    val uiState: StateFlow<DoacaoUiState> = _uiState.asStateFlow()

    private val _doacoes = MutableStateFlow<List<ItemDoacao>>(emptyList())
    val doacoes: StateFlow<List<ItemDoacao>> = _doacoes.asStateFlow()

    private val _events = MutableSharedFlow<DoacaoEvent>()
    val events: SharedFlow<DoacaoEvent> = _events.asSharedFlow()

    fun resetState() {
        _uiState.value = DoacaoUiState.Idle
    }

    fun getDoacoes(categoria: String? = null, tamanho: Tamanho? = null) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading
            val result = repository.getDoacoes(categoria, tamanho?.name)
            result.onSuccess { list ->
                _doacoes.value = list
                _uiState.value = DoacaoUiState.SuccessList(list)
            }.onFailure { error ->
                _uiState.value = DoacaoUiState.Error(error.message ?: "Erro ao carregar doações")
            }
        }
    }

    fun getDoacaoById(id: Long) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading
            val result = repository.getDoacaoById(id)
            _uiState.value = DoacaoUiState.Idle
            result.onSuccess { doacao ->
                _events.emit(DoacaoEvent.SuccessItem(doacao))
            }.onFailure { error ->
                _events.emit(DoacaoEvent.Error(error.message ?: "Erro ao carregar doação"))
            }
        }
    }

    fun addDoacao(doacao: ItemDoacao, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading

            val urlResult = uploadImagemUseCase(imagePart)
            if (urlResult.isFailure) {
                _uiState.value = DoacaoUiState.Idle
                _events.emit(DoacaoEvent.Error("Erro no upload da imagem: ${urlResult.exceptionOrNull()?.message}"))
                return@launch
            }

            val finalItem = if (urlResult.getOrNull() != null) doacao.copy(urlImagem = urlResult.getOrNull()!!) else doacao

            val result = repository.addDoacao(finalItem)
            _uiState.value = DoacaoUiState.Idle
            result.onSuccess {
                _events.emit(DoacaoEvent.SuccessSave)
                getDoacoes()
            }.onFailure { error ->
                _events.emit(DoacaoEvent.Error(error.message ?: "Erro ao salvar doação"))
            }
        }
    }

    fun updateDoacao(id: Long, doacao: ItemDoacao, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading

            val urlResult = uploadImagemUseCase(imagePart)
            if (urlResult.isFailure) {
                _uiState.value = DoacaoUiState.Idle
                _events.emit(DoacaoEvent.Error("Erro no upload da imagem: ${urlResult.exceptionOrNull()?.message}"))
                return@launch
            }

            val finalItem = if (urlResult.getOrNull() != null) doacao.copy(urlImagem = urlResult.getOrNull()!!) else doacao

            val result = repository.updateDoacao(id, finalItem)
            _uiState.value = DoacaoUiState.Idle
            result.onSuccess {
                _events.emit(DoacaoEvent.SuccessSave)
                getDoacoes()
            }.onFailure { error ->
                _events.emit(DoacaoEvent.Error(error.message ?: "Erro ao atualizar doação"))
            }
        }
    }

    fun deleteDoacao(id: Long) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading
            val result = repository.deleteDoacao(id)
            _uiState.value = DoacaoUiState.Idle
            result.onSuccess {
                _events.emit(DoacaoEvent.SuccessDelete)
                getDoacoes()
            }.onFailure { error ->
                _events.emit(DoacaoEvent.Error(error.message ?: "Erro ao deletar doação"))
            }
        }
    }
}
