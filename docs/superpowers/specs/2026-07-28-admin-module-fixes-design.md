# Admin Module Fixes — Design Spec

## Scope

Fix 4 issues in the Admin module (mobile + backend) reported during validation:

1. No visual validation indicators on form fields (email, password, required fields)
2. Cannot reset password when editing an existing volunteer
3. Role assignment broken — Retrofit wildcard type error
4. `CustomTextField` component lacks error state support

## Files Changed

| File | Change |
|------|--------|
| `mobile/.../ui/components/FormComponents.kt` | Add `isError`/`errorMessage` to `CustomTextField` |
| `mobile/.../ui/screens/admin/AdminUserFormScreen.kt` | Show validation errors, add "Redefinir Senha" button |
| `mobile/.../ui/viewmodel/AdminUserFormViewModel.kt` | Add `resetPassword()` method |
| `mobile/.../data/remote/AdminApiService.kt` | Add `@JvmSuppressWildcards` to `assignRoles` parameter |

## Detailed Design

### 1. `CustomTextField` — Error state support

**`FormComponents.kt`** — Add parameters:

```kotlin
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    errorMessage: String? = null
)
```

When `isError = true`:
- `OutlinedTextField` receives `isError = true` — M3 renders red border
- If `errorMessage != null`, show a `Text` below the field in `MaterialTheme.colorScheme.error` with the message

### 2. `AdminUserFormScreen` — Validation

**Real-time validations** (evaluated on every keystroke, used for button enable + error display):

| Field | Validation | Error message |
|-------|-----------|---------------|
| `nome` | `isNotBlank()` | "Nome é obrigatório" |
| `email` | matches regex `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$` | "Email inválido" |
| `password` (create mode) | `isNotBlank()` | "Senha é obrigatória" |
| `confirmPassword` (create mode) | `password == confirmPassword` | "Senhas não conferem" (shown on confirmPassword field) |

**Visual behavior:**
- Error messages appear below each field in real-time as the user types
- The field border turns red when `isError = true`
- Button remains disabled until all validations pass (already works this way)

### 3. `AdminUserFormScreen` — Reset password in edit mode

Add a new `OutlinedButton` "Redefinir Senha" below the existing "Gerenciar Permissões" button (only visible when `isEditing`).

Clicking it opens an `AlertDialog` with:
- Title: "Redefinir Senha"
- Two `CustomTextField` fields: "Nova Senha" (password transformation) and "Confirmar Senha"
- Validation: both non-blank and must match
- Confirm button: calls `viewModel.resetPassword(newPassword) { onSuccess }`
- Cancel button: dismisses dialog

### 4. `AdminUserFormViewModel` — New method

```kotlin
fun resetPassword(newPassword: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
        _uiState.value = AdminUserFormUiState.Saving
        val userId = currentUserId ?: return@launch
        repository.resetPassword(userId, newPassword)
            .onSuccess { onSuccess() }
            .onFailure { e ->
                _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao redefinir senha")
            }
    }
}
```

### 5. `AdminApiService` — Wildcard bug fix

In `assignRoles`, change the body parameter to suppress wildcards:

```kotlin
@PUT("api/admin/users/{id}/roles")
suspend fun assignRoles(
    @Path("id") id: String,
    @Body body: Map<String, @JvmSuppressWildcards List<String>>
): Response<Void>
```

Kotlin compiles `List<String>` to `List<? extends String>` on the JVM by default. Retrofit's reflective parameter parsing chokes on the wildcard. `@JvmSuppressWildcards` removes the wildcard from the JVM signature.