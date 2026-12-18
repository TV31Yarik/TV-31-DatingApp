package com.example.datingapp.features.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datingapp.core.Messenger
import com.example.datingapp.core.Services
import com.example.datingapp.features.chat.domain.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MessagesState {
    data object Loading : MessagesState
    data class Error(val message: String) : MessagesState
    data class Data(val messages: List<Message>) : MessagesState
}

class ChatViewModel(private val matchId: String, private val myUid: String) : ViewModel() {

    val messages: StateFlow<MessagesState> = Services.chatRepository.watchMessages(matchId)
        .map { MessagesState.Data(it) as MessagesState }
        .catch { emit(MessagesState.Error(it.message ?: it.javaClass.simpleName)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MessagesState.Loading)

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending

    fun send(text: String, onFailed: (String) -> Unit) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _sending.value) return
        _sending.value = true
        viewModelScope.launch {
            try {
                Services.chatRepository.sendMessage(matchId, myUid, trimmed)
            } catch (e: Exception) {
                onFailed(trimmed)
                Messenger.show("Не вдалося надіслати: ${e.message}")
            } finally {
                _sending.value = false
            }
        }
    }
}
