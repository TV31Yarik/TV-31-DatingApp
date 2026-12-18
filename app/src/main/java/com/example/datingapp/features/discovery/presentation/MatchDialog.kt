package com.example.datingapp.features.discovery.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.datingapp.core.widgets.UserPhoto
import com.example.datingapp.features.profile.domain.UserProfile

@Composable
fun MatchDialog(target: UserProfile, onDismiss: () -> Unit, onWrite: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("У вас матч! 🎉", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                UserPhoto(
                    uid = target.uid,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                )
                Spacer(Modifier.height(12.dp))
                Text("Ви сподобались одне одному з ${target.name}", textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Далі") }
        },
        confirmButton = {
            Button(onClick = onWrite) { Text("Написати") }
        },
    )
}
