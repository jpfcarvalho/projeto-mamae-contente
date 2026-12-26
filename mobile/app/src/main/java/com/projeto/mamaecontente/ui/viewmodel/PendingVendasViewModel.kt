package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.repository.OfflineVendaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PendingVendasViewModel @Inject constructor(
    private val offlineVendaRepository: OfflineVendaRepository
) : ViewModel() {

    val pendingVendas: StateFlow<List<PendingVendaEntity>> = offlineVendaRepository
        .observePendingVendas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun sincronizarAgora() {
        viewModelScope.launch {
            offlineVendaRepository.syncNow()
        }
    }

    fun reenviarConflito(clientRequestId: String) {
        viewModelScope.launch {
            offlineVendaRepository.retryConflict(clientRequestId)
        }
    }

    fun descartar(clientRequestId: String) {
        viewModelScope.launch {
            offlineVendaRepository.discardPending(clientRequestId)
        }
    }
}
