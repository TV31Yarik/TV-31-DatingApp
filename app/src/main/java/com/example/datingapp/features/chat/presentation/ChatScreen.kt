package com.example.datingapp.features.chat.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.datingapp.core.Limits
import com.example.datingapp.core.widgets.ProfileLoad
import com.example.datingapp.core.widgets.UserPhoto
import com.example.datingapp.core.widgets.rememberUserProfile
import com.example.datingapp.features.matches.domain.UserMatch
import com.example.datingapp.features.moderation.presentation.ModerationMenuButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    matchId: String,
    myUid: String,
    onBack: () -> Unit,
    vm: ChatViewModel = viewModel(key = "chat-$matchId") { ChatViewModel(matchId, myUid) },
) {
    val otherUid = UserMatch.fromId(matchId).otherUserId(myUid)
    val other by rememberUserProfile(otherUid)
    val messages by vm.messages.collectAsStateWithLifecycle()
    val sending by vm.sending.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }

    fun send() {
        val text = input
        input = ""
        vm.send(text, onFailed = { input = it })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserPhoto(
                            uid = otherUid,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = when (val p = other) {
                                ProfileLoad.Loading -> "…"
                                is ProfileLoad.Loaded -> p.profile?.let { "${it.name}, ${it.age}" } ?: "Користувач"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    ModerationMenuButton(targetUid = otherUid, onBlocked = onBack)
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (val s = messages) {
                    MessagesState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    is MessagesState.Error -> Text("Помилка: ${s.message}", Modifier.align(Alignment.Center))
                    is MessagesState.Data -> if (s.messages.isEmpty()) {
                        Text("Напишіть перше повідомлення 👋", Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            reverseLayout = true,
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            items(s.messages.asReversed(), key = { it.id }) { message ->
                                MessageBubble(message, isMine = message.isMine(myUid))
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= Limits.MESSAGE_MAX_LENGTH) input = it },
                    placeholder = { Text("Повідомлення") },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = ::send, enabled = !sending) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Надіслати")
                }
            }
        }
    }
}
