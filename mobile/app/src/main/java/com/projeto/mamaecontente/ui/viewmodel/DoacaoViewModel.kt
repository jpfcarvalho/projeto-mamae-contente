package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ImageUploadRepository
import com.projeto.mamaecontente.data.repository.ItemDoacaoRepository
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.domain.model.Tamanho
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

sealed class DoacaoUiState {
    object Idle : DoacaoUiState()
    object Loading : DoacaoUiState()
    data class SuccessList(val doacoes: List<ItemDoacao>) : DoacaoUiState()
    data class SuccessItem(val doacao: ItemDoacao) : DoacaoUiState()
    object SuccessSave : DoacaoUiState()
    object SuccessDelete : DoacaoUiState()
    data class Error(val message: String) : DoacaoUiState()
}

@HiltViewModel
class DoacaoViewModel @Inject constructor(
    private val repository: ItemDoacaoRepository,
    private val imageUploadRepository: ImageUploadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DoacaoUiState>(DoacaoUiState.Idle)
    val uiState: StateFlow<DoacaoUiState> = _uiState.asStateFlow()

    private val _doacoes = MutableStateFlow<List<ItemDoacao>>(emptyList())
    val doacoes: StateFlow<List<ItemDoacao>> = _doacoes.asStateFlow()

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
            result.onSuccess { doacao ->
                _uiState.value = DoacaoUiState.SuccessItem(doacao)
            }.onFailure { error ->
                _uiState.value = DoacaoUiState.Error(error.message ?: "Erro ao carregar doação")
            }
        }
    }

    fun addDoacao(doacao: ItemDoacao, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading

            var finalItem = doacao

            if (imagePart != null) {
                val uploadResult = imageUploadRepository.uploadImage(imagePart)
                if (uploadResult.isSuccess) {
                    finalItem = doacao.copy(urlImagem = uploadResult.getOrThrow())
                } else {
                    _uiState.value = DoacaoUiState.Error("Erro no upload da imagem: ${uploadResult.exceptionOrNull()?.message}")
                    return@launch
                }
            }

            val result = repository.addDoacao(finalItem)
            result.onSuccess {
                _uiState.value = DoacaoUiState.SuccessSave
                getDoacoes() // Reload list
            }.onFailure { error ->
                _uiState.value = DoacaoUiState.Error(error.message ?: "Erro ao salvar doação")
            }
        }
    }

    fun updateDoacao(id: Long, doacao: ItemDoacao, imagePart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading

            var finalItem = doacao

            if (imagePart != null) {
                val uploadResult = imageUploadRepository.uploadImage(imagePart)
                if (uploadResult.isSuccess) {
                    finalItem = doacao.copy(urlImagem = uploadResult.getOrThrow())
                } else {
                    _uiState.value = DoacaoUiState.Error("Erro no upload da imagem: ${uploadResult.exceptionOrNull()?.message}")
                    return@launch
                }
            }

            val result = repository.updateDoacao(id, finalItem)
            result.onSuccess {
                _uiState.value = DoacaoUiState.SuccessSave
                getDoacoes() // Reload list
            }.onFailure { error ->
                _uiState.value = DoacaoUiState.Error(error.message ?: "Erro ao atualizar doação")
            }
        }
    }

    fun deleteDoacao(id: Long) {
        viewModelScope.launch {
            _uiState.value = DoacaoUiState.Loading
            val result = repository.deleteDoacao(id)
            result.onSuccess {
                _uiState.value = DoacaoUiState.SuccessDelete
                getDoacoes() // Reload list
            }.onFailure { error ->
                _uiState.value = DoacaoUiState.Error(error.message ?: "Erro ao deletar doação")
            }
        }
    }
}
