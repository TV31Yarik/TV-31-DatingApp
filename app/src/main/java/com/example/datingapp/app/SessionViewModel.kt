package com.example.datingapp.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datingapp.core.Services
import com.example.datingapp.features.profile.domain.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

sealed interface Session {
    data object Loading : Session
    data object SignedOut : Session
    data class NoProfile(val uid: String) : Session
    data class Ready(val profile: UserProfile) : Session
    data class Failed(val message: String) : Session
}

class SessionViewModel : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val session: StateFlow<Session> = Services.authRepository.uidChanges()
        .flatMapLatest { uid ->
            if (uid == null) {
                flowOf(Session.SignedOut)
            } else {
                Services.profileRepository.watchProfile(uid)
                    .map { profile -> if (profile == null) Session.NoProfile(uid) else Session.Ready(profile) }
                    .onStart { emit(Session.Loading) }
                    .catch { emit(Session.Failed(it.message ?: it.javaClass.simpleName)) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Session.Loading)
}
