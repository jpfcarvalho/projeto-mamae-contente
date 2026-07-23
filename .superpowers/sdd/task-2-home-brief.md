# Task 2: Create HomeViewModel

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/HomeViewModel.kt`

Create the file with this exact content:

```kotlin
package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.ArtesanatoRepository
import com.projeto.mamaecontente.data.repository.CaixaRepository
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.FiadoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(
        val consolidado: CaixaConsolidado,
        val fiados: List<FiadoItem>,
        val estoqueBaixoCount: Int
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val caixaRepository: CaixaRepository,
    private val artesanatoRepository: ArtesanatoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun carregarDados() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            val consolidadoResult = caixaRepository.getConsolidado()
            val fiadosResult = caixaRepository.getFiados()
            val artesanatoResult = artesanatoRepository.getArtesanatos()

            consolidadoResult.onSuccess { consolidado ->
                val fiados = fiadosResult.getOrDefault(emptyList())
                val estoqueBaixo = artesanatoResult.getOrDefault(emptyList())
                    .count { it.quantidade < 3 }
                _uiState.value = HomeUiState.Success(consolidado, fiados, estoqueBaixo)
            }.onFailure { error ->
                _uiState.value = HomeUiState.Error(error.message ?: "Erro ao carregar dados")
            }
        }
    }
}
```

Then: `cd mobile && ./gradlew :app:compileDevDebugKotlin` (from the project root)

Then commit.

Work from: D:\MaeContente\git\projeto-mamae-contente

## Report

Write to: D:\MaeContente\git\projeto-mamae-contente\.superpowers\sdd\task-2-home-report.md

Report back with ONLY: Status, Commit SHA, Build result, Concerns, Report path
