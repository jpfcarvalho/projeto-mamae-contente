# Task 8: Mobile — Add delete to DoacaoFinanceiraApiService and Repository

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/DoacaoFinanceiraApiService.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepository.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/repository/DoacaoFinanceiraRepositoryImpl.kt`

**Steps:**

### 1. DoacaoFinanceiraApiService.kt
Add:
```kotlin
import retrofit2.http.DELETE
import retrofit2.http.Path

@DELETE("api/doacoes-financeiras/{id}")
suspend fun deletar(@Path("id") id: Long)
```

### 2. DoacaoFinanceiraRepository.kt
Add:
```kotlin
suspend fun listar(): Result<List<DoacaoFinanceira>>
suspend fun deletar(id: Long): Result<Unit>
```

### 3. DoacaoFinanceiraRepositoryImpl.kt
Add implementations:
```kotlin
override suspend fun listar(): Result<List<DoacaoFinanceira>> = safeApiCall { api.listar() }
override suspend fun deletar(id: Long): Result<Unit> = safeApiCall { api.deletar(id) }
```

### Build & Commit
4. Build: `./gradlew :app:compileDevDebugKotlin`
5. Commit

Work from: mobile directory
