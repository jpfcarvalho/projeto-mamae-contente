# Task 10: Mobile — Add routes to Screen.kt

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/Screen.kt`

**Steps:**
1. Add 3 new route objects to the sealed class:
```kotlin
object BazarVendas : Screen("bazar_vendas")
object AvulsaVendas : Screen("avulsa_vendas")
object DoacaoFinanceiraLista : Screen("doacao_financeira_lista")
```

2. Build: `./gradlew :app:compileDevDebugKotlin`
3. Commit

Work from: mobile directory
