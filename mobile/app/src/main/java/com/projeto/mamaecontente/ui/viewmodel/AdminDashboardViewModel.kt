package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AdminDashboard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AdminDashboardUiState {
    object Loading : AdminDashboardUiState()
    data class Success(val dashboard: AdminDashboard) : AdminDashboardUiState()
    data class Error(val message: String) : AdminDashboardUiState()
}

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminDashboardUiState>(AdminDashboardUiState.Loading)
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadDashboard() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = AdminDashboardUiState.Loading
            repository.getDashboard()
                .onSuccess { _uiState.value = AdminDashboardUiState.Success(it) }
                .onFailure { e ->
                    _uiState.value = AdminDashboardUiState.Error(
                        e.message?.takeIf { it.isNotBlank() } ?: "Erro ao carregar painel administrativo."
                    )
                }
        }
    }
}
