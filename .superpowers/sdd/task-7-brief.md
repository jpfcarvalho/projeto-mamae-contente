# Task 7: Mobile — Add endpoints to VendaApiService

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/VendaApiService.kt`

**Steps:**
1. Add these 3 methods to the VendaApiService interface:

```kotlin
@GET("api/vendas/bazar")
suspend fun listarVendasBazar(): List<Venda>

@GET("api/vendas/avulsas")
suspend fun listarVendasAvulsas(): List<Venda>

@DELETE("api/vendas/{vendaId}")
suspend fun deletarVenda(@Path("vendaId") vendaId: Long)
```

Add import: `import retrofit2.http.DELETE`

2. Build: `./gradlew :app:compileDevDebugKotlin`
3. Commit

Work from: mobile directory
