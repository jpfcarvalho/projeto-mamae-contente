# Caixa Vendas Listas e Deleção — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add clickable list screens from Caixa dashboard cards (Bazar, Avulsas, Doações) with detail view and deletion, plus delete on Fiado list.

**Architecture:** Backend adds 4 new endpoints (GET bazar/avulsas, DELETE venda/doacao). Mobile creates a generic `VendaListaScreen` for bazar/avulsa, a new `DoacaoFinanceiraListScreen`, updates `FiadoListScreen` with delete, and makes dashboard cards navigable.

**Tech Stack:** Spring Boot 3 (Java 17), Jetpack Compose (Kotlin), Hilt, Navigation Compose

---

### Task 1: Backend — Add eventoId/eventoNome to VendaDTO and VendaMapper

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/dto/VendaDTO.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaMapper.java`

**Interfaces:**
- Consumes: existing `Venda` entity (has `evento.getId()` and `evento.getNome()`)
- Produces: `VendaDTO` with new fields `Long eventoId`, `String eventoNome`

- [ ] **Step 1: Add fields to VendaDTO record**

Edit `VendaDTO.java`:
```java
public record VendaDTO(
    Long id,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    BigDecimal valorPago,
    @NotNull(message = "A forma de pagamento é obrigatória")
    FormaPagamento formaPagamento,
    String nomeCliente,
    StatusPagamento statusPagamento,
    @NotEmpty(message = "A venda deve conter pelo menos um item")
    List<ItemVendaRequestDTO> itens,
    Long eventoId,
    String eventoNome
) {
}
```

- [ ] **Step 2: Update VendaMapper.toDTO() to populate new fields**

Edit `VendaMapper.java`:
```java
public VendaDTO toDTO(Venda entity) {
    List<ItemVendaRequestDTO> itensDTO = entity.getItens().stream()
            .map(i -> new ItemVendaRequestDTO(i.getArtesanato().getId(), i.getArtesanato().getNome(), i.getQuantidadeVendida(), i.getPrecoPraticado()))
            .collect(Collectors.toList());

    return new VendaDTO(
            entity.getId(),
            entity.getDataHora(),
            entity.getValorTotal(),
            entity.getValorPago(),
            entity.getFormaPagamento(),
            entity.getNomeCliente(),
            entity.getStatusPagamento(),
            itensDTO,
            entity.getEvento() != null ? entity.getEvento().getId() : null,
            entity.getEvento() != null ? entity.getEvento().getNome() : null
    );
}
```

- [ ] **Step 3: Build to verify**

```bash
cd backend && mvn compile -q
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/dto/VendaDTO.java backend/src/main/java/com/projeto/mamaecontente/service/VendaMapper.java
git commit -m "feat: add eventoId and eventoNome to VendaDTO"
```

---

### Task 2: Backend — Add listarVendasBazar/Avulsas to VendaService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java`

**Interfaces:**
- Consumes: `VendaRepository.findByEventoIdIsNotNull()`, `VendaRepository.findByEventoIdIsNull()`, `VendaMapper.toDTO()`
- Produces: `List<VendaDTO> listarVendasBazar()` and `List<VendaDTO> listarVendasAvulsas()`

- [ ] **Step 1: Add methods to VendaService interface**

Edit `VendaService.java`:
```java
List<VendaDTO> listarVendasBazar();
List<VendaDTO> listarVendasAvulsas();
```

- [ ] **Step 2: Implement in VendaServiceImpl**

Edit `VendaServiceImpl.java` — add before the `atualizarStatusPagamento` method:
```java
@Override
@Transactional(readOnly = true)
public List<VendaDTO> listarVendasBazar() {
    return vendaRepository.findByEventoIdIsNotNull().stream()
            .map(vendaMapper::toDTO)
            .collect(Collectors.toList());
}

@Override
@Transactional(readOnly = true)
public List<VendaDTO> listarVendasAvulsas() {
    return vendaRepository.findByEventoIdIsNull().stream()
            .map(vendaMapper::toDTO)
            .collect(Collectors.toList());
}
```

- [ ] **Step 3: Build**

```bash
cd backend && mvn compile -q
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java
git commit -m "feat: add listarVendasBazar and listarVendasAvulsas to VendaService"
```

---

### Task 3: Backend — Add deletarVenda to VendaService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java`

**Interfaces:**
- Consumes: `vendaRepository.deleteById(id)`, `vendaRepository.findById(id)`
- Produces: `void deletarVenda(Long vendaId)` (throws `RecursoNaoEncontradoException` if not found)

- [ ] **Step 1: Add method to VendaService**

Edit `VendaService.java`:
```java
void deletarVenda(Long vendaId);
```

- [ ] **Step 2: Implement in VendaServiceImpl**

Edit `VendaServiceImpl.java` — add method:
```java
@Override
@Transactional
public void deletarVenda(Long vendaId) {
    if (!vendaRepository.existsById(vendaId)) {
        throw new RecursoNaoEncontradoException("Venda não encontrada com ID: " + vendaId);
    }
    vendaRepository.deleteById(vendaId);
}
```

- [ ] **Step 3: Build**

```bash
cd backend && mvn compile -q
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java
git commit -m "feat: add deletarVenda to VendaService"
```

---

### Task 4: Backend — Add delete to DoacaoFinanceiraService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraServiceImpl.java`

**Interfaces:**
- Consumes: `doacaoFinanceiraRepository.deleteById(id)`, `doacaoFinanceiraRepository.existsById(id)`
- Produces: `void deletar(Long id)`

- [ ] **Step 1: Add method to DoacaoFinanceiraService**

Edit `DoacaoFinanceiraService.java`:
```java
void deletar(Long id);
```

- [ ] **Step 2: Implement in DoacaoFinanceiraServiceImpl**

Edit `DoacaoFinanceiraServiceImpl.java` — add method before `toDTO`:
```java
@Override
@Transactional
public void deletar(Long id) {
    if (!repository.existsById(id)) {
        throw new RecursoNaoEncontradoException("Doação financeira não encontrada com ID: " + id);
    }
    repository.deleteById(id);
}
```

Import `RecursoNaoEncontradoException` if needed (should already be imported).

- [ ] **Step 3: Build**

```bash
cd backend && mvn compile -q
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraService.java backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraServiceImpl.java
git commit -m "feat: add delete to DoacaoFinanceiraService"
```

---

### Task 5: Backend — Add endpoints to Controllers

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/VendaQueryController.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/DoacaoFinanceiraController.java`
- Create: none

**Interfaces:**
- Consumes: `service.listarVendasBazar()`, `service.listarVendasAvulsas()`, `service.deletarVenda(id)`, `service.deletar(id)`
- Produces: REST endpoints

- [ ] **Step 1: Add bazar, avulsas, and delete endpoints to VendaQueryController**

Edit `VendaQueryController.java`:
```java
import java.util.List;

@GetMapping("/bazar")
public List<VendaDTO> listarBazar() {
    return service.listarVendasBazar();
}

@GetMapping("/avulsas")
public List<VendaDTO> listarAvulsas() {
    return service.listarVendasAvulsas();
}

@DeleteMapping("/{vendaId}")
public ResponseEntity<Void> deletar(@PathVariable Long vendaId) {
    service.deletarVenda(vendaId);
    return ResponseEntity.noContent().build();
}
```

Add import for `ResponseEntity` if not present.

- [ ] **Step 2: Add delete endpoint to DoacaoFinanceiraController**

Edit `DoacaoFinanceiraController.java`:
```java
import org.springframework.http.ResponseEntity;

@DeleteMapping("/{id}")
public ResponseEntity<Void> deletar(@PathVariable Long id) {
    service.deletar(id);
    return ResponseEntity.noContent().build();
}
```

- [ ] **Step 3: Build**

```bash
cd backend && mvn compile -q
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/projeto/mamaecontente/controller/VendaQueryController.java backend/src/main/java/com/projeto/mamaecontente/controller/DoacaoFinanceiraController.java
git commit -m "feat: add bazar/avulsas/delete endpoints"
```

---

### Task 6: Mobile — Add eventoId/eventoNome to Venda model

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/Venda.kt`

**Interfaces:**
- Consumes: existing `Venda` data class
- Produces: `Venda` with optional `eventoId`, `eventoNome` fields

- [ ] **Step 1: Add fields to Venda data class**

Edit `Venda.kt`:
```kotlin
data class Venda(
    val id: Long? = null,
    val dataHora: String? = null,
    val valorTotal: Double? = null,
    val formaPagamento: FormaPagamento,
    val nomeCliente: String? = null,
    val statusPagamento: StatusPagamento = StatusPagamento.PAGO,
    val itens: List<ItemVendaRequest>,
    val eventoId: Long? = null,
    val eventoNome: String? = null
)
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/Venda.kt
git commit -m "feat: add eventoId and eventoNome to Venda model"
```

---

### Task 7: Mobile — Add endpoints to VendaApiService

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/VendaApiService.kt`

**Interfaces:**
- Consumes: Retrofit annotations
- Produces: `listarVendasBazar()`, `listarVendasAvulsas()`, `deletarVenda(id)`

- [ ] **Step 1: Add endpoints**

Edit `VendaApiService.kt`:
```kotlin
interface VendaApiService {
    @GET("api/vendas/{id}")
    suspend fun getVendaById(@Path("id") vendaId: Long): Venda

    @PATCH("api/vendas/{vendaId}/pagamento")
    suspend fun quitarVenda(
        @Path("vendaId") vendaId: Long,
        @Query("status") status: StatusPagamento,
        @Query("formaPagamento") formaPagamento: FormaPagamento? = null,
        @Query("valorPago") valorPago: Double? = null
    ): Venda

    @GET("api/vendas/bazar")
    suspend fun listarVendasBazar(): List<Venda>

    @GET("api/vendas/avulsas")
    suspend fun listarVendasAvulsas(): List<Venda>

    @DELETE("api/vendas/{vendaId}")
    suspend fun deletarVenda(@Path("vendaId") vendaId: Long)
}
```

Add `import retrofit2.http.DELETE` if needed.

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/VendaApiService.kt
git commit -m "feat: add bazar/avulsas/delete endpoints to VendaApiService"
```

---

### Task 8: Mobile — Add delete to DoacaoFinanceiraApiService and Repository

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/DoacaoFinanceiraApiService.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepository.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepositoryImpl.kt`

- [ ] **Step 1: Add delete endpoint to DoacaoFinanceiraApiService**

Edit `DoacaoFinanceiraApiService.kt`:
```kotlin
import retrofit2.http.DELETE
import retrofit2.http.Path

interface DoacaoFinanceiraApiService {
    @POST("api/doacoes-financeiras")
    suspend fun criar(@Body dto: DoacaoFinanceira): DoacaoFinanceira

    @GET("api/doacoes-financeiras")
    suspend fun listar(): List<DoacaoFinanceira>

    @DELETE("api/doacoes-financeiras/{id}")
    suspend fun deletar(@Path("id") id: Long)
}
```

- [ ] **Step 2: Add delete method to DoacaoFinanceiraRepository**

Edit `DoacaoFinanceiraRepository.kt`:
```kotlin
interface DoacaoFinanceiraRepository {
    suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira>
    suspend fun deletar(id: Long): Result<Unit>
}
```

- [ ] **Step 3: Implement in DoacaoFinanceiraRepositoryImpl**

Edit `DoacaoFinanceiraRepositoryImpl.kt`:
```kotlin
override suspend fun deletar(id: Long): Result<Unit> = safeApiCall { api.deletar(id) }
```

- [ ] **Step 4: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 5: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/DoacaoFinanceiraApiService.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepository.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepositoryImpl.kt
git commit -m "feat: add delete to DoacaoFinanceira API and repository"
```

---

### Task 9: Mobile — Update fake services

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/fake/FakeVendaApiService.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/fake/FakeDoacaoFinanceiraApiService.kt`

- [ ] **Step 1: Update FakeVendaApiService**

Edit `FakeVendaApiService.kt`:
```kotlin
class FakeVendaApiService : VendaApiService {
    private val mockVendas = mutableListOf(
        Venda(
            id = 1, dataHora = "2026-07-20T14:30:00", valorTotal = 100.0,
            formaPagamento = FormaPagamento.PIX, nomeCliente = "Maria",
            statusPagamento = StatusPagamento.PAGO,
            itens = listOf(ItemVendaRequest(1, 2, 30.0), ItemVendaRequest(2, 1, 40.0)),
            eventoId = 1, eventoNome = "Bazar Julho"
        ),
        Venda(
            id = 2, dataHora = "2026-07-21T10:00:00", valorTotal = 75.0,
            formaPagamento = FormaPagamento.DINHEIRO, nomeCliente = "João",
            statusPagamento = StatusPagamento.PENDENTE,
            itens = listOf(ItemVendaRequest(3, 1, 75.0))
        ),
        Venda(
            id = 3, dataHora = "2026-07-21T16:00:00", valorTotal = 50.0,
            formaPagamento = FormaPagamento.PIX, nomeCliente = "Ana",
            statusPagamento = StatusPagamento.PAGO,
            itens = listOf(ItemVendaRequest(1, 1, 50.0))
        )
    )

    override suspend fun getVendaById(vendaId: Long): Venda {
        delay(300)
        return mockVendas.find { it.id == vendaId }
            ?: throw Exception("Venda não encontrada")
    }

    override suspend fun quitarVenda(...): Venda {
        delay(300)
        val idx = mockVendas.indexOfFirst { it.id == vendaId }
        if (idx == -1) throw Exception("Venda não encontrada")
        mockVendas[idx] = mockVendas[idx].copy(
            statusPagamento = status,
            formaPagamento = formaPagamento ?: mockVendas[idx].formaPagamento
        )
        return mockVendas[idx]
    }

    override suspend fun listarVendasBazar(): List<Venda> {
        delay(300)
        return mockVendas.filter { it.eventoId != null }
    }

    override suspend fun listarVendasAvulsas(): List<Venda> {
        delay(300)
        return mockVendas.filter { it.eventoId == null }
    }

    override suspend fun deletarVenda(vendaId: Long) {
        delay(300)
        mockVendas.removeAll { it.id == vendaId }
    }
}
```

- [ ] **Step 2: Update FakeDoacaoFinanceiraApiService**

Edit `FakeDoacaoFinanceiraApiService.kt`:
```kotlin
class FakeDoacaoFinanceiraApiService : DoacaoFinanceiraApiService {
    private val mockDoacoes = mutableListOf(
        DoacaoFinanceira(1L, 100.0, FormaPagamento.PIX, "2026-07-21T14:00:00", "João Silva"),
        DoacaoFinanceira(2L, 50.0, FormaPagamento.DINHEIRO, "2026-07-20T10:00:00", "Maria Souza")
    )

    override suspend fun criar(dto: DoacaoFinanceira): DoacaoFinanceira {
        delay(500)
        val novoId = (mockDoacoes.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1L
        val nova = dto.copy(id = novoId, dataHora = "2026-07-22T12:00:00")
        mockDoacoes.add(nova)
        return nova
    }

    override suspend fun listar(): List<DoacaoFinanceira> {
        delay(300)
        return mockDoacoes.toList()
    }

    override suspend fun deletar(id: Long) {
        delay(300)
        mockDoacoes.removeAll { it.id == id }
    }
}
```

- [ ] **Step 3: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/fake/
git commit -m "feat: update fake services with new endpoints"
```

---

### Task 10: Mobile — Add routes to Screen.kt

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt`

- [ ] **Step 1: Add 3 new routes**

Edit `Screen.kt`:
```kotlin
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object ArtesanatoListagem : Screen("artesanato_listagem")
    object ArtesanatoCadastro : Screen("artesanato_cadastro")
    object ArtesanatoEdicao : Screen("artesanato_edicao")
    object BazarListagem : Screen("bazar_listagem")
    object BazarCadastro : Screen("bazar_cadastro")
    object BazarEdicao : Screen("bazar_edicao")
    object VendaListagem : Screen("venda_listagem")
    object VendaPDV : Screen("venda_pdv")
    object VendaAvulsa : Screen("venda_avulsa")
    object DoacaoListagem : Screen("doacao_listagem")
    object DoacaoCadastro : Screen("doacao_cadastro")
    object DoacaoEdicao : Screen("doacao_edicao")
    object Caixa : Screen("caixa")
    object Fiados : Screen("fiados")
    object BazarVendas : Screen("bazar_vendas")
    object AvulsaVendas : Screen("avulsa_vendas")
    object DoacaoFinanceiraLista : Screen("doacao_financeira_lista")
}
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt
git commit -m "feat: add bazar_vendas, avulsa_vendas, doacao_financeira_lista routes"
```

---

### Task 11: Mobile — Create VendaListaViewModel

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/VendaListaViewModel.kt`

- [ ] **Step 1: Create ViewModel**

```kotlin
package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VendaListaUiState {
    object Idle : VendaListaUiState()
    object Loading : VendaListaUiState()
    data class Success(val vendas: List<Venda>) : VendaListaUiState()
    data class Error(val message: String) : VendaListaUiState()
}

@HiltViewModel
class VendaListaViewModel @Inject constructor(
    private val vendaApiService: VendaApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow<VendaListaUiState>(VendaListaUiState.Idle)
    val uiState: StateFlow<VendaListaUiState> = _uiState.asStateFlow()

    private val _vendaDetalhe = MutableStateFlow<Venda?>(null)
    val vendaDetalhe: StateFlow<Venda?> = _vendaDetalhe.asStateFlow()

    fun carregarVendas(tipo: String) {
        viewModelScope.launch {
            _uiState.value = VendaListaUiState.Loading
            val result = safeApiCall {
                if (tipo == "bazar") vendaApiService.listarVendasBazar()
                else vendaApiService.listarVendasAvulsas()
            }
            result.onSuccess { _uiState.value = VendaListaUiState.Success(it) }
                .onFailure { _uiState.value = VendaListaUiState.Error(it.message ?: "Erro ao carregar vendas") }
        }
    }

    fun deletarVenda(vendaId: Long) {
        viewModelScope.launch {
            safeApiCall { vendaApiService.deletarVenda(vendaId) }
                .onSuccess {
                    val current = _uiState.value
                    if (current is VendaListaUiState.Success) {
                        _uiState.value = VendaListaUiState.Success(
                            current.vendas.filter { it.id != vendaId }
                        )
                    }
                }
                .onFailure { _uiState.value = VendaListaUiState.Error(it.message ?: "Erro ao deletar venda") }
        }
    }

    fun carregarVendaDetalhe(vendaId: Long) {
        viewModelScope.launch {
            safeApiCall { vendaApiService.getVendaById(vendaId) }
                .onSuccess { _vendaDetalhe.value = it }
                .onFailure { _vendaDetalhe.value = null }
        }
    }

    fun limparVendaDetalhe() {
        _vendaDetalhe.value = null
    }
}
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -5
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/VendaListaViewModel.kt
git commit -m "feat: create VendaListaViewModel"
```

---

### Task 12: Mobile — Create VendaListaScreen

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/VendaListaScreen.kt`

- [ ] **Step 1: Create VendaListaScreen composable**

```kotlin
package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.viewmodel.VendaListaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaListaViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaListaScreen(
    navController: NavController,
    tipo: String,
    viewModel: VendaListaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendaDetalhe by viewModel.vendaDetalhe.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var deleteVendaId by remember { mutableStateOf<Long?>(null) }

    val titulo = if (tipo == "bazar") "Vendas de Bazar" else "Vendas Avulsas"

    LaunchedEffect(Unit) {
        viewModel.carregarVendas(tipo)
    }

    Scaffold(
        topBar = { DefaultTopAppBar(title = titulo, navController = navController) }
    ) { padding ->
        when (val state = uiState) {
            is VendaListaUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is VendaListaUiState.Success -> {
                val vendas = state.vendas
                if (vendas.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                            Spacer(Modifier.height(16.dp))
                            Text("Nenhuma venda encontrada.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vendas, key = { it.id ?: 0 }) { venda ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        VendaTitulo(venda = venda, onClick = { viewModel.carregarVendaDetalhe(venda.id!!) })
                                        IconButton(onClick = { deleteVendaId = venda.id }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Deletar",
                                                tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    VendaInfo(venda = venda)
                                }
                            }
                        }
                    }
                }
            }
            is VendaListaUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {}
        }
    }

    vendaDetalhe?.let { venda ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.limparVendaDetalhe() },
            sheetState = sheetState
        ) {
            VendaDetalheContent(venda = venda)
        }
    }

    if (deleteVendaId != null) {
        AlertDialog(
            onDismissRequest = { deleteVendaId = null },
            title = { Text("Excluir Venda") },
            text = { Text("Tem certeza que deseja excluir esta venda? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteVendaId?.let { viewModel.deletarVenda(it) }
                    deleteVendaId = null
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteVendaId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun VendaTitulo(venda: Venda, onClick: () -> Unit) {
    Column(modifier = Modifier.weight(1f).let { if (venda.id != null) it else it }) {
        Text(
            text = "Venda #${venda.id}",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )
        venda.eventoNome?.let { nome ->
            Text("Bazar: $nome", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("${venda.itens.size} item(ns)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun VendaInfo(venda: Venda) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("Cliente: ${venda.nomeCliente ?: "Consumidor Final"}", fontSize = 14.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPagamentoChip(status = venda.statusPagamento)
                Spacer(Modifier.width(8.dp))
                Text(venda.formaPagamento.displayName, fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                FormatUtils.formatarMoeda(venda.valorTotal ?: 0.0),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            venda.valorPago?.let { pago ->
                if (pago != (venda.valorTotal ?: 0.0)) {
                    Text("Pago: ${FormatUtils.formatarMoeda(pago)}", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
```

- [ ] **Step 2: Build** (may have minor unused import issues, adjust if needed)

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/VendaListaScreen.kt
git commit -m "feat: create VendaListaScreen (generic reusable)"
```

---

### Task 13: Mobile — Create DoacaoFinanceiraListScreen

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/DoacaoFinanceiraListScreen.kt`

- [ ] **Step 1: Create the screen**

```kotlin
package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListUiState
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListViewModel
import com.projeto.mamaecontente.util.FormatUtils

@Composable
fun DoacaoFinanceiraListScreen(
    navController: NavController,
    viewModel: DoacaoFinanceiraListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var deleteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { viewModel.carregarDoacoes() }

    Scaffold(
        topBar = { DefaultTopAppBar(title = "Doações Financeiras", navController = navController) }
    ) { padding ->
        when (val state = uiState) {
            is DoacaoFinanceiraListUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is DoacaoFinanceiraListUiState.Success -> {
                val doacoes = state.doacoes
                if (doacoes.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.VolunteerActivism, contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                            Spacer(Modifier.height(16.dp))
                            Text("Nenhuma doação financeira encontrada.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(doacoes, key = { it.id ?: 0 }) { doacao ->
                            DoacaoFinanceiraCard(
                                doacao = doacao,
                                onDeleteClick = { deleteId = doacao.id }
                            )
                        }
                    }
                }
            }
            is DoacaoFinanceiraListUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {}
        }
    }

    if (deleteId != null) {
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Excluir Doação") },
            text = { Text("Tem certeza que deseja excluir esta doação? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteId?.let { viewModel.deletarDoacao(it) }
                    deleteId = null
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DoacaoFinanceiraCard(doacao: DoacaoFinanceira, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    FormatUtils.formatarMoeda(doacao.valor),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Row {
                    Text(doacao.formaPagamento.displayName, fontSize = 13.sp)
                    doacao.nomeDoador?.let {
                        Text(" • $it", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                doacao.dataHora?.let {
                    Text(FormatUtils.formatarDataISO(it), fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
```

- [ ] **Step 2: Create DoacaoFinanceiraListViewModel**

Create `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/DoacaoFinanceiraListViewModel.kt`:

```kotlin
package com.projeto.mamaecontente.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projeto.mamaecontente.data.repository.DoacaoFinanceiraRepository
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DoacaoFinanceiraListUiState {
    object Idle : DoacaoFinanceiraListUiState()
    object Loading : DoacaoFinanceiraListUiState()
    data class Success(val doacoes: List<DoacaoFinanceira>) : DoacaoFinanceiraListUiState()
    data class Error(val message: String) : DoacaoFinanceiraListUiState()
}

@HiltViewModel
class DoacaoFinanceiraListViewModel @Inject constructor(
    private val repository: DoacaoFinanceiraRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DoacaoFinanceiraListUiState>(DoacaoFinanceiraListUiState.Idle)
    val uiState: StateFlow<DoacaoFinanceiraListUiState> = _uiState.asStateFlow()

    fun carregarDoacoes() {
        viewModelScope.launch {
            _uiState.value = DoacaoFinanceiraListUiState.Loading
            val result = runCatching { repository.listar() }
            result.onSuccess { _uiState.value = DoacaoFinanceiraListUiState.Success(it) }
                .onFailure { _uiState.value = DoacaoFinanceiraListUiState.Error(it.message ?: "Erro ao carregar doações") }
        }
    }

    fun deletarDoacao(id: Long) {
        viewModelScope.launch {
            repository.deletar(id)
                .onSuccess { carregarDoacoes() }
                .onFailure { _uiState.value = DoacaoFinanceiraListUiState.Error(it.message ?: "Erro ao deletar doação") }
        }
    }
}
```

- [ ] **Step 3: Add `listar()` method to DoacaoFinanceiraRepository**

Edit `DoacaoFinanceiraRepository.kt`:
```kotlin
interface DoacaoFinanceiraRepository {
    suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira>
    suspend fun listar(): Result<List<DoacaoFinanceira>>
    suspend fun deletar(id: Long): Result<Unit>
}
```

Edit `DoacaoFinanceiraRepositoryImpl.kt`:
```kotlin
override suspend fun listar(): Result<List<DoacaoFinanceira>> = safeApiCall { api.listar() }
override suspend fun deletar(id: Long): Result<Unit> = safeApiCall { api.deletar(id) }
```

- [ ] **Step 4: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 5: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/DoacaoFinanceiraListScreen.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/DoacaoFinanceiraListViewModel.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepository.kt mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepositoryImpl.kt
git commit -m "feat: create DoacaoFinanceiraListScreen and ViewModel"
```

---

### Task 14: Mobile — Make dashboard cards clickable

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/CaixaDashboardScreen.kt`

- [ ] **Step 1: Make StatCard and Fiado card clickable**

Edit `CaixaDashboardScreen.kt`:

Replace the `StatCard` calls with clickable versions:
```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp)
) {
    Card(
        modifier = Modifier.weight(1f).clickable {
            navController.navigate(Screen.BazarVendas.route)
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Bazar", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(4.dp))
            Text(
                FormatUtils.formatarMoeda(consolidado.totalBazar),
                fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
    Card(
        modifier = Modifier.weight(1f).clickable {
            navController.navigate(Screen.AvulsaVendas.route)
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Vendas Avulsas", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(4.dp))
            Text(
                FormatUtils.formatarMoeda(consolidado.totalVendaAvulsa),
                fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
    Card(
        modifier = Modifier.weight(1f).clickable {
            navController.navigate(Screen.DoacaoFinanceiraLista.route)
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Doações", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(4.dp))
            Text(
                FormatUtils.formatarMoeda(consolidado.totalDoacao),
                fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
```

Remove the now-unused `StatCard` and `TotalGeralCard` composables if no longer needed (keep `TotalGeralCard`).

Add import for `androidx.compose.foundation.clickable` if not already present.

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/CaixaDashboardScreen.kt
git commit -m "feat: make bazar/avulsa/doacao cards clickable on dashboard"
```

---

### Task 15: Mobile — Add delete to FiadoListScreen and CaixaViewModel

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/FiadoListScreen.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/CaixaViewModel.kt`

- [ ] **Step 1: Add deletarFiado to CaixaViewModel**

Edit `CaixaViewModel.kt` — add method:
```kotlin
fun deletarFiado(vendaId: Long) {
    viewModelScope.launch {
        safeApiCall { vendaApiService.deletarVenda(vendaId) }
            .onSuccess { carregarDados() }
            .onFailure { _uiState.value = CaixaUiState.Error(it.message ?: "Erro ao deletar fiado") }
    }
}
```

- [ ] **Step 2: Add delete button to FiadoCard and FiadoListScreen**

In `FiadoListScreen.kt`:

Add a `onDeleteClick` callback to `FiadoCard`:
```kotlin
@Composable
private fun FiadoCard(fiado: FiadoItem, onClick: () -> Unit, onQuitarClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(...) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(...) {
                Text(..., modifier = Modifier.weight(1f))
                Text(...)
            }
            // ... existing content ...
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onQuitarClick, ...) {
                    Icon(Icons.Default.CheckCircle, ...)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirmar Pagamento (Quitar)")
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Deletar",
                        tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
```

Add delete state and dialog in `FiadoListScreen`:
```kotlin
var deleteFiadoId by remember { mutableStateOf<Long?>(null) }

// In the items lambda:
FiadoCard(
    fiado = fiado,
    onClick = { viewModel.carregarVenda(fiado.vendaId) },
    onQuitarClick = { ... },
    onDeleteClick = { deleteFiadoId = fiado.vendaId }
)

// After Scaffold:
if (deleteFiadoId != null) {
    AlertDialog(
        onDismissRequest = { deleteFiadoId = null },
        title = { Text("Excluir Fiado") },
        text = { Text("Tem certeza que deseja excluir este fiado? Esta ação não pode ser desfeita.") },
        confirmButton = {
            TextButton(onClick = {
                deleteFiadoId?.let { viewModel.deletarFiado(it) }
                deleteFiadoId = null
            }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = {
            TextButton(onClick = { deleteFiadoId = null }) { Text("Cancelar") }
        }
    )
}
```

Add imports: `import androidx.compose.material.icons.filled.Delete`

- [ ] **Step 3: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/CaixaViewModel.kt mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/FiadoListScreen.kt
git commit -m "feat: add delete to FiadoListScreen and CaixaViewModel"
```

---

### Task 16: Mobile — Register new routes in AppNavigation

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt`

- [ ] **Step 1: Register the 3 new composable routes**

Edit `AppNavigation.kt` — add after the existing `Screen.Fiados` composable:
```kotlin
composable(Screen.BazarVendas.route) {
    val viewModel: VendaListaViewModel = hiltViewModel()
    VendaListaScreen(navController = navController, tipo = "bazar", viewModel = viewModel)
}
composable(Screen.AvulsaVendas.route) {
    val viewModel: VendaListaViewModel = hiltViewModel()
    VendaListaScreen(navController = navController, tipo = "avulsa", viewModel = viewModel)
}
composable(Screen.DoacaoFinanceiraLista.route) {
    val viewModel: DoacaoFinanceiraListViewModel = hiltViewModel()
    DoacaoFinanceiraListScreen(navController = navController, viewModel = viewModel)
}
```

Add imports:
```kotlin
import com.projeto.mamaecontente.ui.viewmodel.VendaListaViewModel
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListViewModel
```

- [ ] **Step 2: Build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1 | tail -10
```

- [ ] **Step 3: Full build to confirm everything compiles**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1
```

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/AppNavigation.kt
git commit -m "feat: register new routes for bazar/avulsa/doacao screens"
```

---

### Task 17: Final verification

- [ ] **Step 1: Full backend build**

```bash
cd backend && mvn clean compile -q
```

- [ ] **Step 2: Full mobile build**

```bash
cd mobile && ./gradlew :app:compileDevDebugKotlin 2>&1
```

Expected: BUILD SUCCESSFUL, no errors.
