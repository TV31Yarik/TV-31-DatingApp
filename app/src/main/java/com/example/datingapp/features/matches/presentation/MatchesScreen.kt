package com.example.datingapp.features.matches.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.datingapp.core.utils.formatTime
import com.example.datingapp.core.utils.toLocalDateTime
import com.example.datingapp.core.widgets.ProfileLoad
import com.example.datingapp.core.widgets.UserPhoto
import com.example.datingapp.core.widgets.rememberUserProfile
import com.example.datingapp.features.matches.domain.UserMatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    myUid: String,
    onOpenChat: (String) -> Unit,
    vm: MatchesViewModel = viewModel(key = "matches-$myUid") { MatchesViewModel(myUid) },
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Матчі") }) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val s = state) {
                MatchesState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is MatchesState.Error -> Text("Помилка: ${s.message}", Modifier.align(Alignment.Center))
                is MatchesState.Data -> if (s.matches.isEmpty()) {
                    Text(
                        text = "Поки немає матчів.\nСвайпайте анкети — коли симпатія буде взаємною, людина зʼявиться тут.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        itemsIndexed(s.matches, key = { _, m -> m.id }) { i, match ->
                            if (i > 0) HorizontalDivider(Modifier.padding(start = 88.dp))
                            MatchTile(match, myUid, onClick = { onOpenChat(match.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchTile(match: UserMatch, myUid: String, onClick: () -> Unit) {
    val otherUid = match.otherUserId(myUid)
    val profile by rememberUserProfile(otherUid)
    val name = when (val p = profile) {
        ProfileLoad.Loading -> "…"
        is ProfileLoad.Loaded -> p.profile?.name ?: "Користувач"
    }
    val time = match.lastMessageAt
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            UserPhoto(
                uid = otherUid,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
            )
        },
        headlineContent = { Text(name, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Text(
                text = match.lastMessage ?: "Новий матч — напишіть першим!",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = if (time != null) {
            { Text(time.toLocalDateTime().formatTime()) }
        } else {
            null
        },
    )
}
