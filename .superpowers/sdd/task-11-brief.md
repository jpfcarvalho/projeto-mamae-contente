# Task 11: Mobile — Create VendaListaViewModel

**Files:**
- Create: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/VendaListaViewModel.kt`

**Steps:**
1. Create the file with the sealed class `VendaListaUiState` and `VendaListaViewModel` as specified in the plan (Section "Task 11")

2. Build: `./gradlew :app:compileDevDebugKotlin`
3. Commit

Work from: mobile directory

**ViewModel preview:**
```kotlin
@HiltViewModel
class VendaListaViewModel @Inject constructor(
    private val vendaApiService: VendaApiService
) : ViewModel() {
    // uiState: StateFlow<VendaListaUiState>
    // vendaDetalhe: StateFlow<Venda?>
    // fun carregarVendas(tipo: String)
    // fun deletarVenda(vendaId: Long)
    // fun carregarVendaDetalhe(vendaId: Long)
    // fun limparVendaDetalhe()
}
```
