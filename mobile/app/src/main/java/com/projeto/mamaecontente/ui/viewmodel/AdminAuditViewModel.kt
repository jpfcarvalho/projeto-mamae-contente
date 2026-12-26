package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.AdminRepository
import com.projeto.mamaecontente.domain.model.AuditEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminAuditUiState(
    val isLoading: Boolean = true,
    val selectedModulo: String = "TODOS",
    val searchQuery: String = "",
    val entries: List<AuditEntry> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AdminAuditViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminAuditUiState())
    val uiState: StateFlow<AdminAuditUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadAudit(debounceMs: Long = 0L) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) {
                delay(debounceMs)
            }
            val current = _uiState.value
            if (current.entries.isEmpty()) {
                _uiState.value = current.copy(isLoading = true, error = null)
            }
            repository.listAudit(
                modulo = current.selectedModulo,
                busca = current.searchQuery.trim().ifBlank { null },
                page = 0,
                size = 50
            ).onSuccess { page ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    entries = page.content,
                    error = null
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message?.takeIf { it.isNotBlank() } ?: "Erro ao carregar histórico de auditoria."
                )
            }
        }
    }

    fun selectModulo(modulo: String) {
        if (_uiState.value.selectedModulo == modulo) return
        _uiState.value = _uiState.value.copy(selectedModulo = modulo, entries = emptyList())
        loadAudit(debounceMs = 0L)
    }

    fun updateSearch(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadAudit(debounceMs = 300L)
    }
}
