package com.example.datingapp.features.moderation.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.datingapp.core.Messenger
import com.example.datingapp.core.Services
import com.example.datingapp.features.moderation.domain.Report
import kotlinx.coroutines.launch

@Composable
fun ModerationMenuButton(
    targetUid: String,
    iconColor: Color = LocalContentColor.current,
    onBlocked: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var reportOpen by remember { mutableStateOf(false) }
    var blockOpen by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuOpen = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Ще", tint = iconColor)
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text("Поскаржитися") },
                leadingIcon = { Icon(Icons.Outlined.Flag, null) },
                onClick = {
                    menuOpen = false
                    reportOpen = true
                },
            )
            DropdownMenuItem(
                text = { Text("Заблокувати") },
                leadingIcon = { Icon(Icons.Filled.Block, null) },
                onClick = {
                    menuOpen = false
                    blockOpen = true
                },
            )
        }
    }

    if (reportOpen) {
        AlertDialog(
            onDismissRequest = { reportOpen = false },
            title = { Text("Причина скарги") },
            text = {
                Column {
                    Report.reasons.forEach { reason ->
                        Text(
                            text = reason,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    reportOpen = false
                                    val myUid = Services.currentUid ?: return@clickable
                                    scope.launch {
                                        val message = try {
                                            Services.moderationRepository.report(Report(myUid, targetUid, reason))
                                            "Скаргу надіслано. Дякуємо!"
                                        } catch (e: Exception) {
                                            "Не вдалося надіслати скаргу: ${e.message}"
                                        }
                                        Messenger.show(message)
                                    }
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            },
            confirmButton = {},
        )
    }

    if (blockOpen) {
        AlertDialog(
            onDismissRequest = { blockOpen = false },
            title = { Text("Заблокувати?") },
            text = { Text("Ця людина більше не зʼявлятиметься у стрічці та матчах.") },
            dismissButton = {
                TextButton(onClick = { blockOpen = false }) { Text("Скасувати") }
            },
            confirmButton = {
                Button(onClick = {
                    blockOpen = false
                    val myUid = Services.currentUid ?: return@Button
                    scope.launch {
                        try {
                            Services.moderationRepository.block(myUid, targetUid)
                            onBlocked()
                            Messenger.show("Користувача заблоковано")
                        } catch (e: Exception) {
                            Messenger.show("Не вдалося заблокувати: ${e.message}")
                        }
                    }
                }) { Text("Заблокувати") }
            },
        )
    }
}
