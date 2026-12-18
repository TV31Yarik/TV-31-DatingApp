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
fun LoginScreen(onRegister: () -> Unit, vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        emailError = Validators.email(email)
        passwordError = Validators.password(password)
        if (emailError == null && passwordError == null) vm.signIn(email, password)
    }

    AuthFormLayout(
        title = "Вхід",
        submitLabel = "Увійти",
        loading = state.loading,
        error = state.error,
        onSubmit = ::submit,
        footer = {
            TextButton(onClick = onRegister) { Text("Немає акаунта? Зареєструватися") }
        },
    ) {
        AuthTextField(email, { email = it }, "Email", emailError)
        AuthTextField(password, { password = it }, "Пароль", passwordError, password = true, isLast = true, onDone = ::submit)
    }
}
