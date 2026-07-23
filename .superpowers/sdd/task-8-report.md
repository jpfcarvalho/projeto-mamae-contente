# Task 8 Report: Mobile — Add delete to DoacaoFinanceiraApiService and Repository

**Status:** Complete

**Commits:**
- `56a0aeb` feat: add delete to DoacaoFinanceiraApiService and Repository

**Build summary:** `BUILD SUCCESSFUL` — `./gradlew :app:compileDevDebugKotlin` passed (3 executed, 14 up-to-date)

**Concerns:**
- Had to also update `FakeDoacaoFinanceiraApiService.kt` (not listed in the brief) to implement the new `deletar` method, otherwise the build failed.
