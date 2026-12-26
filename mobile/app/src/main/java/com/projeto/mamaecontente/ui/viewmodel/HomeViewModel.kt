package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.data.repository.OfflineVendaRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.network.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class PendingSummary(
    val syncableCount: Int = 0,
    val conflictCount: Int = 0
) {
    val totalCount: Int get() = syncableCount + conflictCount
}

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(
        val consolidado: CaixaConsolidado,
        val fiados: List<FiadoItem>,
        val estoqueBaixoCount: Int
    ) : HomeUiState()
    data class Error(val message: String, val isOffline: Boolean = false) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val artesanatoRepository: ArtesanatoRepository,
    private val bazarRepository: BazarRepository,
    private val offlineVendaRepository: OfflineVendaRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private var loadJob: Job? = null

    val pendingSummary: StateFlow<PendingSummary> = offlineVendaRepository
        .observePendingVendas()
        .map { list ->
            PendingSummary(
                syncableCount = list.count {
                    it.status == PendingVendaStatus.PENDENTE || it.status == PendingVendaStatus.SINCRONIZANDO
                },
                conflictCount = list.count { it.status == PendingVendaStatus.CONFLITO }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PendingSummary())

    init {
        viewModelScope.launch {
            networkMonitor.isOnline
                .drop(1)
                .collect { online ->
                    if (online) {
                        val hasPending = offlineVendaRepository.observePendingVendas().first()
                            .any { it.status == PendingVendaStatus.PENDENTE }
                        if (_uiState.value is HomeUiState.Error || hasPending) {
                            carregarDados(silent = _uiState.value is HomeUiState.Success)
                        }
                    }
                }
        }
    }

    fun carregarDados(silent: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (!silent || _uiState.value !is HomeUiState.Success) {
                _uiState.value = HomeUiState.Loading
            }

            val consolidadoResult = caixaRepository.getConsolidado()
            val fiadosResult = caixaRepository.getFiados()
            val artesanatoResult = artesanatoRepository.getArtesanatos()

            consolidadoResult.onSuccess { consolidado ->
                launch { bazarRepository.getEventos() }
                val pendentesAtuais = offlineVendaRepository.observePendingVendas().first()
                if (pendentesAtuais.any { it.status == PendingVendaStatus.PENDENTE }) {
                    offlineVendaRepository.triggerManualSync()
                }
                val fiados = fiadosResult.getOrDefault(emptyList())
                val estoqueBaixo = artesanatoResult.getOrDefault(emptyList())
                    .count { it.quantidade < 3 }
                _uiState.value = HomeUiState.Success(consolidado, fiados, estoqueBaixo)
            }.onFailure { error ->
                _uiState.value = HomeUiState.Error(
                    message = error.message ?: "Erro ao carregar dados",
                    isOffline = error is IOException
                )
            }
        }
    }
}
