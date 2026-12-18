package com.example.datingapp.features.auth.presentation

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.datingapp.core.utils.Validators

@Composable
fun RegisterScreen(onLogin: () -> Unit, vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmError by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        emailError = Validators.email(email)
        passwordError = Validators.password(password)
        confirmError = if (confirm != password) "Паролі не збігаються" else null
        if (emailError == null && passwordError == null && confirmError == null) {
            vm.signUp(email, password)
        }
    }

    AuthFormLayout(
        title = "Реєстрація",
        submitLabel = "Створити акаунт",
        loading = state.loading,
        error = state.error,
        onSubmit = ::submit,
        footer = {
            TextButton(onClick = onLogin) { Text("Вже є акаунт? Увійти") }
        },
    ) {
        AuthTextField(email, { email = it }, "Email", emailError)
        AuthTextField(password, { password = it }, "Пароль", passwordError, password = true)
        AuthTextField(confirm, { confirm = it }, "Повторіть пароль", confirmError, password = true, isLast = true, onDone = ::submit)
    }
}
