package com.example.datingapp.features.profile.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.datingapp.core.Services

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Створення профілю") },
                actions = {
                    IconButton(onClick = { Services.authRepository.signOut() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Вийти")
                    }
                },
            )
        },
    ) { padding ->
        ProfileForm(
            initial = null,
            initialPhotos = emptyList(),
            submitLabel = "Готово",
            onSaved = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        )
    }
}
