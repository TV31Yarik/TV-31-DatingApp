package com.example.datingapp.features.matches.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datingapp.core.Services
import com.example.datingapp.features.matches.domain.UserMatch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

sealed interface MatchesState {
    data object Loading : MatchesState
    data class Error(val message: String) : MatchesState
    data class Data(val matches: List<UserMatch>) : MatchesState
}

class MatchesViewModel(myUid: String) : ViewModel() {
    val state: StateFlow<MatchesState> = combine(
        Services.matchesRepository.watchMatches(myUid),
        Services.moderationRepository.watchBlocked(myUid).onStart { emit(emptySet()) },
    ) { matches, blocked ->
        MatchesState.Data(matches.filter { it.otherUserId(myUid) !in blocked }) as MatchesState
    }
        .catch { emit(MatchesState.Error(it.message ?: it.javaClass.simpleName)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchesState.Loading)
}
