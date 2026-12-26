package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

sealed class AdminUserListUiState {
    object Idle : AdminUserListUiState()
    object Loading : AdminUserListUiState()
    data class Success(val users: List<AdminUser>) : AdminUserListUiState()
    data class Error(val message: String) : AdminUserListUiState()
}

@HiltViewModel
class AdminUserListViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminUserListUiState>(AdminUserListUiState.Idle)
    val uiState: StateFlow<AdminUserListUiState> = _uiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var loadJob: Job? = null

    fun loadUsers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = AdminUserListUiState.Loading
            repository.listUsers()
                .onSuccess { users ->
                    _uiState.value = AdminUserListUiState.Success(users)
                }
                .onFailure { e ->
                    _uiState.value = AdminUserListUiState.Error(formatAdminError(e))
                }
        }
    }

    fun revokeUserSessions(userId: String, displayName: String) {
        viewModelScope.launch {
            repository.revokeSessions(userId)
                .onSuccess {
                    _actionMessage.value = "Sessão de $displayName encerrada com sucesso."
                    loadUsers()
                }
                .onFailure { e ->
                    _actionMessage.value = formatAdminError(e)
                }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    internal fun formatAdminError(error: Throwable): String {
        if (error is HttpException) {
            return when (error.code()) {
                401 -> "Sua sessão expirou. Faça login novamente."
                403 -> "Você não possui permissão de administrador para listar voluntários."
                500, 502, 503, 504 ->
                    "Serviço de voluntários temporariamente indisponível no servidor. Tente novamente em instantes."
                else -> "Erro ao carregar voluntários (HTTP ${error.code()})."
            }
        }
        if (error is IOException) {
            return "Falha de conexão com o servidor. Verifique sua internet e tente novamente."
        }
        val raw = error.message?.trim().orEmpty()
        return when {
            raw.contains("HTTP 500", ignoreCase = true) ||
                raw.contains("HTTP 502", ignoreCase = true) ||
                raw.contains("HTTP 503", ignoreCase = true) ||
                raw.contains("HTTP 504", ignoreCase = true) ->
                "Serviço de voluntários temporariamente indisponível no servidor. Tente novamente em instantes."
            raw.contains("HTTP 403", ignoreCase = true) ->
                "Você não possui permissão de administrador para listar voluntários."
            raw.contains("HTTP 401", ignoreCase = true) ->
                "Sua sessão expirou. Faça login novamente."
            raw.isBlank() -> "Erro ao carregar voluntários."
            else -> raw
        }
    }
}
