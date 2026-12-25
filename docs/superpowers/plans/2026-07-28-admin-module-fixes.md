# Admin Module Fixes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix 4 issues in the Admin module: form validation indicators, password reset in edit mode, role assignment wildcard bug, and error state in CustomTextField

**Architecture:** 4 independent tasks touching 4 files — CustomTextField component gets error support, AdminApiService gets `@JvmSuppressWildcards` for Retrofit compatibility, ViewModel gains resetPassword method, Screen gets validation UI + reset password button

**Tech Stack:** Kotlin, Jetpack Compose, Hilt, Retrofit

## Global Constraints

- All text in Portuguese (UI labels, error messages)
- Follow existing Compose patterns — use `MaterialTheme.colorScheme` for colors
- Button enabled/disabled logic already exists; add visual feedback only
- The `resetPassword` repository method already exists — do not recreate it

---

### Task 1: Add error state to CustomTextField

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/FormComponents.kt`
- No test file (UI component)

**Interfaces:**
- Consumes: Nothing from other tasks
- Produces: `CustomTextField` with `isError: Boolean` and `errorMessage: String?` parameters

- [ ] **Step 1: Add `isError` and `errorMessage` parameters to `CustomTextField`**

Change the function signature in `FormComponents.kt`:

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
) {
    Column(modifier = modifier) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = isError,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            ),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
```

- [ ] **Step 2: Verify the file compiles**

Run: `cd mobile; .\gradlew.bat assembleDevDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/components/FormComponents.kt
git commit -m "feat: add isError/errorMessage support to CustomTextField"
```

---

### Task 2: Fix Retrofit wildcard bug in AdminApiService

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/AdminApiService.kt`
- No test file (Retrofit interface)

**Interfaces:**
- Consumes: Nothing from other tasks
- Produces: `assignRoles` with `@JvmSuppressWildcards` annotation on `List<String>` parameter

- [ ] **Step 1: Add `@JvmSuppressWildcards` to `assignRoles` body parameter**

Change `AdminApiService.kt` line 25-26 from:

```kotlin
    @PUT("api/admin/users/{id}/roles")
    suspend fun assignRoles(@Path("id") id: String, @Body body: Map<String, List<String>>): Response<Void>
```

To:

```kotlin
    @PUT("api/admin/users/{id}/roles")
    suspend fun assignRoles(@Path("id") id: String, @Body body: Map<String, @JvmSuppressWildcards List<String>>): Response<Void>
```

- [ ] **Step 2: Verify compilation**

Run: `cd mobile; .\gradlew.bat assembleDevDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/data/remote/AdminApiService.kt
git commit -m "fix: add @JvmSuppressWildcards to assignRoles body type for Retrofit compatibility"
```

---

### Task 3: Add resetPassword method to AdminUserFormViewModel

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/AdminUserFormViewModel.kt`
- No test file (calls existing repository method)

**Interfaces:**
- Consumes: Task 2 (ApiService fix — but not strictly needed for compilation)
- Produces: `AdminUserFormViewModel.resetPassword(newPassword, onSuccess)` method

- [ ] **Step 1: Add `resetPassword` method to ViewModel**

Inside `AdminUserFormViewModel` class, add after the existing `deleteUser` method:

```kotlin
    fun resetPassword(newPassword: String, onSuccess: () -> Unit) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = AdminUserFormUiState.Saving
            repository.resetPassword(userId, newPassword)
                .onSuccess { onSuccess() }
                .onFailure { e ->
                    _uiState.value = AdminUserFormUiState.Error(e.message ?: "Erro ao redefinir senha")
                }
        }
    }
```

- [ ] **Step 2: Verify compilation**

Run: `cd mobile; .\gradlew.bat assembleDevDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/viewmodel/AdminUserFormViewModel.kt
git commit -m "feat: add resetPassword method to AdminUserFormViewModel"
```

---

### Task 4: Update AdminUserFormScreen with validation indicators and password reset

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt`
- No test file (Compose UI)

**Interfaces:**
- Consumes: Task 1 (CustomTextField with error state), Task 3 (ViewModel.resetPassword)
- Produces: Functional Admin user form with visual validation and password reset in edit mode

- [ ] **Step 1: Add validation state variables**

After the existing state declarations (around line 54), add:

```kotlin
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }
```

- [ ] **Step 2: Add validation logic on field changes**

After declaring validation state, add a `LaunchedEffect` or use `derivedStateOf` to compute validation in real-time. Replace the existing field callbacks to set error states. Update each `onValueChange`:

For **email** (around line 107):
```kotlin
                    CustomTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = it.isNotBlank() && !it.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                        },
                        label = "E-mail",
                        isError = emailError,
                        errorMessage = if (emailError) "Email inválido" else null
                    )
```

For **password** (create mode only, around line 113):
```kotlin
                    if (!isEditing) {
                        CustomTextField(value = username, onValueChange = { username = it }, label = "Usuário")
                        Spacer(modifier = Modifier.height(16.dp))
                        CustomTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = it.isNotBlank() && confirmPassword.isNotBlank() && it != confirmPassword
                                confirmPasswordError = confirmPassword.isNotBlank() && it != confirmPassword
                            },
                            label = "Senha",
                            visualTransformation = PasswordVisualTransformation(),
                            isError = passwordError,
                            errorMessage = if (passwordError) "Senhas não conferem" else null
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CustomTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                confirmPasswordError = it.isNotBlank() && password != it
                                passwordError = password.isNotBlank() && password != it
                            },
                            label = "Confirmar Senha",
                            visualTransformation = PasswordVisualTransformation(),
                            isError = confirmPasswordError,
                            errorMessage = if (confirmPasswordError) "Senhas não conferem" else null
                        )
                    }
```

Also update the `enabled` condition on the `PrimaryButton` (line 147-150):

```kotlin
            PrimaryButton(
                text = if (isEditing) "Salvar" else "Criar Voluntário",
                onClick = { viewModel.saveUser(nome, sobrenome, email, username, password) { navController.popBackStack() } },
                enabled = nome.isNotBlank()
                        && email.isNotBlank()
                        && email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                        && (isEditing || (password.isNotBlank() && password == confirmPassword))
            )
```

- [ ] **Step 3: Add "Redefinir Senha" button in edit mode**

After the "Excluir Voluntário" button (around line 141), add:

```kotlin
                OutlinedButton(
                    onClick = { showResetPasswordDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Redefinir Senha")
                }
                Spacer(modifier = Modifier.height(16.dp))
```

- [ ] **Step 4: Add the reset password dialog**

Before the closing `}` of the Scaffold (before or after the existing delete dialog at line 155), add:

```kotlin
    if (showResetPasswordDialog) {
        var newPassword by remember { mutableStateOf("") }
        var newConfirm by remember { mutableStateOf("") }
        var mismatchError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showResetPasswordDialog = false },
            title = { Text("Redefinir Senha") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CustomTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            mismatchError = newConfirm.isNotBlank() && it != newConfirm
                        },
                        label = "Nova Senha",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        errorMessage = if (mismatchError) "Senhas não conferem" else null
                    )
                    CustomTextField(
                        value = newConfirm,
                        onValueChange = {
                            newConfirm = it
                            mismatchError = newPassword.isNotBlank() && it != newPassword
                        },
                        label = "Confirmar Senha",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        errorMessage = if (mismatchError) "Senhas não conferem" else null
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetPassword(newPassword) {
                            showResetPasswordDialog = false
                        }
                    },
                    enabled = newPassword.isNotBlank() && newPassword == newConfirm
                ) { Text("Redefinir") }
            },
            dismissButton = {
                TextButton(onClick = { showResetPasswordDialog = false }) { Text("Cancelar") }
            }
        )
    }
```

Add the missing import at the top of the file:
```kotlin
import androidx.compose.foundation.layout.Arrangement
```

- [ ] **Step 5: Build and verify**

Run: `cd mobile; .\gradlew.bat assembleDevDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/ui/screens/admin/AdminUserFormScreen.kt
git commit -m "feat: add validation indicators and password reset to AdminUserFormScreen"
```