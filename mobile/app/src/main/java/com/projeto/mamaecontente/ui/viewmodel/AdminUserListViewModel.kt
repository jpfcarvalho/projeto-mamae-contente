package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = AdminUserListUiState.Loading
            repository.listUsers()
                .onSuccess { users ->
                    _uiState.value = AdminUserListUiState.Success(users)
                }
                .onFailure { e ->
                    _uiState.value = AdminUserListUiState.Error(e.message ?: "Erro ao carregar usuários")
                }
        }
    }
}
