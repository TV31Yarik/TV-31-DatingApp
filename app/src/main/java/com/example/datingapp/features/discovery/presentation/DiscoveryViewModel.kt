package com.example.datingapp.features.discovery.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datingapp.core.Messenger
import com.example.datingapp.core.Services
import com.example.datingapp.features.profile.domain.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface CandidatesState {
    data object Loading : CandidatesState
    data class Error(val message: String) : CandidatesState
    data class Data(val cards: List<UserProfile>, val index: Int) : CandidatesState {
        val top: UserProfile? get() = cards.getOrNull(index)
        val next: UserProfile? get() = cards.getOrNull(index + 1)
    }
}

data class MatchEvent(val target: UserProfile, val matchId: String)

class DiscoveryViewModel(private val myUid: String) : ViewModel() {

    private val _state = MutableStateFlow<CandidatesState>(CandidatesState.Loading)
    val state: StateFlow<CandidatesState> = _state

    private val _sameCityOnly = MutableStateFlow(false)
    val sameCityOnly: StateFlow<Boolean> = _sameCityOnly

    private val _match = MutableStateFlow<MatchEvent?>(null)
    val match: StateFlow<MatchEvent?> = _match

    private var loadJob: Job? = null

    init {
        reload()
    }

    fun setSameCityOnly(value: Boolean) {
        _sameCityOnly.value = value
        reload()
    }

    fun reload() {
        loadJob?.cancel()
        _state.value = CandidatesState.Loading
        loadJob = viewModelScope.launch {
            _state.value = try {
                val me = Services.profileRepository.getProfile(myUid)
                if (me == null) {
                    CandidatesState.Data(emptyList(), 0)
                } else {
                    val blocked = Services.moderationRepository.blockedIds(myUid)
                    val swiped = Services.discoveryRepository.swipedUserIds(myUid)
                    val cards = Services.discoveryRepository.fetchCandidates(
                        me = me,
                        excludeIds = swiped + blocked,
                        sameCityOnly = _sameCityOnly.value,
                    )
                    CandidatesState.Data(cards, 0)
                }
            } catch (e: Exception) {
                CandidatesState.Error(e.message ?: e.javaClass.simpleName)
            }
        }
    }

    fun onSwiped(target: UserProfile, liked: Boolean) {
        val current = _state.value
        if (current is CandidatesState.Data) {
            _state.value = current.copy(index = current.index + 1)
        }
        viewModelScope.launch {
            try {
                val matchId = Services.discoveryRepository.swipe(myUid, target.uid, liked)
                if (matchId != null) _match.value = MatchEvent(target, matchId)
            } catch (e: Exception) {
                Messenger.show("Не вдалося зберегти свайп: ${e.message}")
            }
        }
    }

    fun dismissMatch() {
        _match.value = null
    }

    fun resetSwipes() {
        viewModelScope.launch {
            try {
                Services.discoveryRepository.resetSwipes(myUid)
                reload()
                Messenger.show("Свайпи скинуто — анкети знову в стрічці")
            } catch (e: Exception) {
                Messenger.show("Не вдалося скинути свайпи: ${e.message}")
            }
        }
    }
}
