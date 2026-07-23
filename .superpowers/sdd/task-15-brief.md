# Task 15: Mobile — Add delete to FiadoListScreen

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/CaixaViewModel.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/FiadoListScreen.kt`

**Steps:**

### Step 1: Add deletarFiado to CaixaViewModel
After the `registrarDoacao` method, add:
```kotlin
fun deletarFiado(vendaId: Long) {
    viewModelScope.launch {
        safeApiCall { vendaApiService.deletarVenda(vendaId) }
            .onSuccess { carregarDados() }
            .onFailure { _uiState.value = CaixaUiState.Error(it.message ?: "Erro ao deletar fiado") }
    }
}
```

### Step 2: Update FiadoListScreen
1. Add import: `import androidx.compose.material.icons.filled.Delete`
2. Add `var deleteFiadoId by remember { mutableStateOf<Long?>(null) }` state variable
3. Update `FiadoCard` composable signature to add `onDeleteClick: () -> Unit`
4. Add a delete IconButton in the FiadoCard (after the quitar button or at the top-right corner)
5. Add an `AlertDialog` for delete confirmation after the Scaffold (similar pattern to the quitar dialog)

### Step 3: Build & Commit
Build: `./gradlew :app:compileDevDebugKotlin`
Commit

**Reference:** Full details in the plan at `docs/superpowers/plans/2026-07-22-caixa-vendas-listas-delecao.md` "Task 15: Mobile — Add delete to FiadoListScreen and CaixaViewModel" section (lines ~1286-1380)

Work from: mobile directory
