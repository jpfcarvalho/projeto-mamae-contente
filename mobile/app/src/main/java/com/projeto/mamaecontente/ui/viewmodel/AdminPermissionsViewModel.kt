package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AdminPermissionsUiState {
    object Idle : AdminPermissionsUiState()
    object Loading : AdminPermissionsUiState()
    data class Loaded(val selectedRoles: List<String>) : AdminPermissionsUiState()
    object Saving : AdminPermissionsUiState()
    data class Error(val message: String) : AdminPermissionsUiState()
}

@HiltViewModel
class AdminPermissionsViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminPermissionsUiState>(AdminPermissionsUiState.Idle)
    val uiState: StateFlow<AdminPermissionsUiState> = _uiState.asStateFlow()

    private var currentUserId: String? = null

    fun loadRoles(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            _uiState.value = AdminPermissionsUiState.Loading
            repository.getUser(userId)
                .onSuccess { user ->
                    _uiState.value = AdminPermissionsUiState.Loaded(user.roles)
                }
                .onFailure { e ->
                    _uiState.value = AdminPermissionsUiState.Error(e.message ?: "Erro ao carregar permissões")
                }
        }
    }

    fun saveRoles(selectedRoles: List<String>, onSuccess: () -> Unit) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = AdminPermissionsUiState.Saving
            repository.assignRoles(userId, selectedRoles)
                .onSuccess { onSuccess() }
                .onFailure { e ->
                    _uiState.value = AdminPermissionsUiState.Error(e.message ?: "Erro ao salvar permissões")
                }
        }
    }
}
