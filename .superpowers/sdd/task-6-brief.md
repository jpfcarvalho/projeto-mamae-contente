# Task 6: Mobile — Add eventoId/eventoNome to Venda model

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/domain/model/Venda.kt`

**Steps:**
1. Add `val eventoId: Long? = null` and `val eventoNome: String? = null` to the Venda data class
2. Build with `./gradlew :app:compileDevDebugKotlin`
3. Commit

**Current Venda.kt:**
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
(Add the two last fields)

Build from: mobile directory
