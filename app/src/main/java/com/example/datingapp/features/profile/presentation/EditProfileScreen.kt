package com.example.datingapp.features.profile.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.datingapp.core.Services
import com.example.datingapp.core.photos.PhotoCache
import com.example.datingapp.features.profile.domain.UserProfile

private sealed interface EditLoad {
    data object Loading : EditLoad
    data class Ready(val profile: UserProfile, val photos: List<PickedPhoto>) : EditLoad
    data class Failed(val message: String) : EditLoad
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val load by produceState<EditLoad>(EditLoad.Loading) {
        value = try {
            val uid = Services.currentUid ?: throw IllegalStateException("Профіль не знайдено")
            val profile = Services.profileRepository.getProfile(uid)
                ?: throw IllegalStateException("Профіль не знайдено")
            val photos = (0 until profile.photoCount).mapNotNull { i ->
                val bytes = Services.photoRepository.loadPhoto(uid, i) ?: return@mapNotNull null
                val bitmap = PhotoCache.decode(bytes) ?: return@mapNotNull null
                PickedPhoto(bytes, bitmap)
            }
            EditLoad.Ready(profile, photos)
        } catch (e: Exception) {
            EditLoad.Failed(e.message ?: e.javaClass.simpleName)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редагування профілю") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (val s = load) {
            EditLoad.Loading -> Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is EditLoad.Failed -> Box(modifier, contentAlignment = Alignment.Center) { Text("Помилка: ${s.message}") }
            is EditLoad.Ready -> ProfileForm(
                initial = s.profile,
                initialPhotos = s.photos,
                submitLabel = "Зберегти",
                onSaved = onBack,
                modifier = modifier,
            )
        }
    }
}
