# Task 9: Mobile — Update fake services

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/fake/FakeVendaApiService.kt`

Note: FakeDoacaoFinanceiraApiService was already updated in Task 8.

**Steps:**
1. Rewrite FakeVendaApiService to:
   - Add a `mockVendas` list (in-memory data store) with sample Venda objects (include eventoId and eventoNome)
   - Implement `listarVendasBazar()` returning `mockVendas.filter { it.eventoId != null }`
   - Implement `listarVendasAvulsas()` returning `mockVendas.filter { it.eventoId == null }`
   - Implement `deletarVenda(vendaId)` removing from `mockVendas`
   - Update `getVendaById` and `quitarVenda` to use the `mockVendas` list

2. Build: `./gradlew :app:compileDevDebugKotlin`
3. Commit

**Current FakeVendaApiService:**
```kotlin
class FakeVendaApiService : VendaApiService {
    override suspend fun getVendaById(vendaId: Long): Venda { ... returns single hardcoded Venda }
    override suspend fun quitarVenda(vendaId: Long, status: StatusPagamento, formaPagamento: FormaPagamento?, valorPago: Double?): Venda { ... }
}
```

Work from: mobile directory
