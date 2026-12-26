package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.RolePreset
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminRolePresetsUiState(
    val isLoading: Boolean = true,
    val presets: List<RolePreset> = emptyList(),
    val selectedCode: String? = null,
    val error: String? = null
) {
    val selectedPreset: RolePreset?
        get() = presets.find { it.code == selectedCode } ?: presets.firstOrNull()
}

@HiltViewModel
class AdminRolePresetsViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRolePresetsUiState())
    val uiState: StateFlow<AdminRolePresetsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadPresets() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.listRolePresets()
                .onSuccess { list ->
                    val currentSel = _uiState.value.selectedCode
                    val resolvedSel = if (list.any { it.code == currentSel }) currentSel else list.firstOrNull()?.code
                    _uiState.value = AdminRolePresetsUiState(
                        isLoading = false,
                        presets = list,
                        selectedCode = resolvedSel,
                        error = null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message?.takeIf { it.isNotBlank() } ?: "Erro ao carregar perfis de acesso."
                    )
                }
        }
    }

    fun selectPreset(code: String) {
        _uiState.value = _uiState.value.copy(selectedCode = code)
    }
}
