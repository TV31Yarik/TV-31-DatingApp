package com.example.datingapp.features.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.datingapp.core.utils.formatTime
import com.example.datingapp.core.utils.toLocalDateTime
import com.example.datingapp.features.chat.domain.Message

@Composable
fun MessageBubble(message: Message, isMine: Boolean) {
    val colors = MaterialTheme.colorScheme
    val background = if (isMine) colors.primary else colors.surfaceContainerHighest
    val foreground = if (isMine) colors.onPrimary else colors.onSurface
    val maxWidth = (LocalConfiguration.current.screenWidthDp * 0.75f).dp
    val shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isMine) 16.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 16.dp,
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .clip(shape)
                .background(background)
                .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(message.text, color = foreground, fontSize = 15.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                text = message.createdAt?.toLocalDateTime()?.formatTime() ?: "…",
                color = foreground.copy(alpha = 0.7f),
                fontSize = 11.sp,
            )
        }
    }
}
