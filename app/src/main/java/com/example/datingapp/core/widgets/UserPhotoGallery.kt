package com.example.datingapp.core.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun UserPhotoGallery(uid: String, photoCount: Int, modifier: Modifier = Modifier) {
    if (photoCount <= 1) {
        UserPhoto(uid = uid, modifier = modifier)
        return
    }
    var index by remember(uid) { mutableIntStateOf(0) }
    if (index >= photoCount) index = 0

    Box(
        modifier = modifier.pointerInput(uid, photoCount) {
            detectTapGestures { offset ->
                val next = if (offset.x > size.width / 2f) index + 1 else index - 1
                if (next in 0 until photoCount) index = next
            }
        },
    ) {
        key(index) {
            UserPhoto(uid = uid, index = index, modifier = Modifier.fillMaxSize())
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            repeat(photoCount) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i == index) Color.White else Color.White.copy(alpha = 0.38f)),
                )
            }
        }
    }
}
