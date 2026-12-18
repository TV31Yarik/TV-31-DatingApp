package com.example.datingapp.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.datingapp.core.Messenger
import com.example.datingapp.core.Services
import com.example.datingapp.features.auth.presentation.LoginScreen
import com.example.datingapp.features.auth.presentation.RegisterScreen
import com.example.datingapp.features.profile.presentation.OnboardingScreen

@Composable
fun DatingAppRoot(sessionViewModel: SessionViewModel = viewModel()) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        Messenger.messages.collect { snackbar.showSnackbar(it) }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            when (val s = session) {
                Session.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                Session.SignedOut -> AuthNavHost()
                is Session.NoProfile -> OnboardingScreen()
                is Session.Ready -> MainNavHost(s.profile)
                is Session.Failed -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Не вдалося завантажити профіль\n${s.message}", textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = { Services.authRepository.signOut() }) { Text("Вийти") }
                }
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp),
            )
        }
    }
}

@Composable
private fun AuthNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onRegister = {
                nav.navigate(Routes.REGISTER) { popUpTo(Routes.LOGIN) { inclusive = true } }
            })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onLogin = {
                nav.navigate(Routes.LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
            })
        }
    }
}
