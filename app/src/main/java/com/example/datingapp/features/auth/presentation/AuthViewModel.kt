package com.example.datingapp.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datingapp.core.Services
import com.example.datingapp.features.auth.data.authErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(val loading: Boolean = false, val error: String? = null)

class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    fun signIn(email: String, password: String) = execute {
        Services.authRepository.signIn(email.trim(), password)
    }

    fun signUp(email: String, password: String) = execute {
        Services.authRepository.signUp(email.trim(), password)
    }

    private fun execute(action: suspend () -> Unit) {
        if (_state.value.loading) return
        _state.value = AuthUiState(loading = true)
        viewModelScope.launch {
            try {
                action()
                _state.value = AuthUiState()
            } catch (e: Exception) {
                _state.value = AuthUiState(error = authErrorMessage(e))
            }
        }
    }
}
