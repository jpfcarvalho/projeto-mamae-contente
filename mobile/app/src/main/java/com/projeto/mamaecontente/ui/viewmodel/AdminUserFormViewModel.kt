package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AdminUserFormUiState {
    object Idle : AdminUserFormUiState()
    object Loading : AdminUserFormUiState()
    data class Loaded(val user: AdminUser, val nome: String, val sobrenome: String, val email: String) : AdminUserFormUiState()
    object Saving : AdminUserFormUiState()
    data class Error(val message: String) : AdminUserFormUiState()
}

@HiltViewModel
class AdminUserFormViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminUserFormUiState>(AdminUserFormUiState.Idle)
    val uiState: StateFlow<AdminUserFormUiState> = _uiState.asStateFlow()

    private val _presets = MutableStateFlow<List<RolePreset>>(emptyList())
    val presets: StateFlow<List<RolePreset>> = _presets.asStateFlow()

    private var currentUserId: String? = null

    init {
        loadPresets()
    }

    private fun loadPresets() {
        viewModelScope.launch {
            repository.listRolePresets().onSuccess { list ->
                _presets.value = list
            }
        }
    }

    fun loadUser(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            _uiState.value = AdminUserFormUiState.Loading
            repository.getUser(userId)
                .onSuccess { user ->
                    _uiState.value = AdminUserFormUiState.Loaded(
                        user = user,
                        nome = user.firstName.orEmpty(),
                        sobrenome = user.lastName.orEmpty(),
                        email = user.email.orEmpty()
                    )
                }
                .onFailure { e ->
                    _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao carregar usuário")
                }
        }
    }

    fun saveUser(
        nome: String,
        sobrenome: String,
        email: String,
        username: String,
        password: String,
        presetRoles: List<String> = emptyList(),
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = AdminUserFormUiState.Saving
            val userId = currentUserId
            if (userId != null) {
                repository.updateUser(userId, UpdateUserRequest(email, nome, sobrenome, true))
                    .onSuccess { onSuccess() }
                    .onFailure { e -> _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao salvar") }
            } else {
                repository.createUser(CreateUserRequest(username, email, nome, sobrenome, password))
                    .onSuccess { created ->
                        if (presetRoles.isNotEmpty()) {
                            repository.assignRoles(created.id, presetRoles)
                        }
                        onSuccess()
                    }
                    .onFailure { e -> _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao criar") }
            }
        }
    }

    fun deleteUser(onSuccess: () -> Unit) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = AdminUserFormUiState.Saving
            repository.deleteUser(userId)
                .onSuccess { onSuccess() }
                .onFailure { e -> _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao excluir") }
        }
    }

    fun resetPassword(newPassword: String, onSuccess: () -> Unit) {
        val userId = currentUserId ?: return
        val previousState = _uiState.value
        viewModelScope.launch {
            _uiState.value = AdminUserFormUiState.Saving
            repository.resetPassword(userId, newPassword)
                .onSuccess {
                    _uiState.value = if (previousState is AdminUserFormUiState.Loaded) {
                        previousState
                    } else {
                        AdminUserFormUiState.Idle
                    }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao redefinir senha")
                }
        }
    }
}
