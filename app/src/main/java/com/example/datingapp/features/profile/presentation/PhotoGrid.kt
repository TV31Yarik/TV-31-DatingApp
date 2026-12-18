package com.example.datingapp.features.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.datingapp.core.Limits

class PickedPhoto(val bytes: ByteArray, val bitmap: ImageBitmap)

@Composable
fun PhotoGrid(
    photos: List<PickedPhoto>,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onMakeMain: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (0 until Limits.MAX_PHOTOS).chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(3f / 4f),
                    ) {
                        if (i < photos.size) {
                            FilledSlot(photos[i], isMain = i == 0, onRemove = { onRemove(i) }, onLongPress = { onMakeMain(i) })
                        } else {
                            EmptySlot(isNext = i == photos.size, onAdd = onAdd)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledSlot(photo: PickedPhoto, isMain: Boolean, onRemove: () -> Unit, onLongPress: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(photo) { detectTapGestures(onLongPress = { onLongPress() }) },
    ) {
        Image(
            bitmap = photo.bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Видалити", tint = Color.White, modifier = Modifier.size(16.dp))
        }
        if (isMain) {
            Text(
                text = "Головне",
                color = Color.White,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.54f))
                    .padding(vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun EmptySlot(isNext: Boolean, onAdd: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .border(1.dp, colors.outlineVariant, shape)
            .background(colors.surfaceContainerHighest.copy(alpha = 0.4f))
            .clickable(enabled = isNext, onClick = onAdd),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.AddAPhoto,
            contentDescription = null,
            tint = if (isNext) colors.primary else colors.outlineVariant,
        )
    }
}
