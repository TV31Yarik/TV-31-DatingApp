package com.example.datingapp.features.discovery.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.datingapp.core.showDemoTools
import com.example.datingapp.features.profile.domain.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryScreen(
    myUid: String,
    onOpenChat: (String) -> Unit,
    vm: DiscoveryViewModel = viewModel(key = "discovery-$myUid") { DiscoveryViewModel(myUid) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val sameCityOnly by vm.sameCityOnly.collectAsStateWithLifecycle()
    val match by vm.match.collectAsStateWithLifecycle()
    val controller = remember { SwipeController() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Анкети") },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Моє місто", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.size(8.dp))
                        Switch(checked = sameCityOnly, onCheckedChange = vm::setSameCityOnly)
                    }
                    IconButton(onClick = vm::reload) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Оновити")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val s = state) {
                CandidatesState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is CandidatesState.Error -> CenterMessage(
                    icon = Icons.Outlined.ErrorOutline,
                    text = "Не вдалося завантажити анкети\n${s.message}",
                    onRetry = vm::reload,
                )
                is CandidatesState.Data -> {
                    val top = s.top
                    if (top == null) {
                        CenterMessage(
                            icon = Icons.Filled.HourglassEmpty,
                            text = "Анкети закінчились.\nЗазирніть пізніше або змініть фільтри в профілі.",
                            onRetry = vm::reload,
                            onReset = if (showDemoTools) vm::resetSwipes else null,
                        )
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            SwipeCards(
                                top = top,
                                next = s.next,
                                controller = controller,
                                onSwiped = { profile, direction ->
                                    vm.onSwiped(profile, direction == SwipeDirection.RIGHT)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FloatingActionButton(
                                    onClick = { controller.swipe(SwipeDirection.LEFT) },
                                    containerColor = Color.White,
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Пропустити", tint = Color.Gray, modifier = Modifier.size(32.dp))
                                }
                                LargeFloatingActionButton(
                                    onClick = { controller.swipe(SwipeDirection.RIGHT) },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    elevation = FloatingActionButtonDefaults.elevation(),
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Лайк", modifier = Modifier.size(40.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    match?.let { event ->
        MatchDialog(
            target = event.target,
            onDismiss = vm::dismissMatch,
            onWrite = {
                vm.dismissMatch()
                onOpenChat(event.matchId)
            },
        )
    }
}

@Composable
private fun CenterMessage(
    icon: ImageVector,
    text: String,
    onRetry: () -> Unit,
    onReset: (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Оновити")
            }
            if (onReset != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onReset) {
                    Icon(Icons.Filled.RestartAlt, null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Скинути мої свайпи (демо)")
                }
            }
        }
    }
}
