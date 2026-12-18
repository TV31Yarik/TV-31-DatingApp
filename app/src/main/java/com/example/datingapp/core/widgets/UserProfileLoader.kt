package com.example.datingapp.core.widgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import com.example.datingapp.core.Services
import com.example.datingapp.features.profile.domain.UserProfile

sealed interface ProfileLoad {
    data object Loading : ProfileLoad
    data class Loaded(val profile: UserProfile?) : ProfileLoad
}

@Composable
fun rememberUserProfile(uid: String): State<ProfileLoad> =
    produceState<ProfileLoad>(ProfileLoad.Loading, uid) {
        value = ProfileLoad.Loaded(
            try {
                Services.profileRepository.getProfile(uid)
            } catch (e: Exception) {
                null
            }
        )
    }
