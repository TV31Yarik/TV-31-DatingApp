package com.example.datingapp.core.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.datingapp.core.Services
import com.example.datingapp.core.photos.PhotoCache

private sealed interface PhotoState {
    data object Loading : PhotoState
    data object Empty : PhotoState
    data class Loaded(val bitmap: ImageBitmap) : PhotoState
}

@Composable
fun UserPhoto(
    uid: String,
    modifier: Modifier = Modifier,
    index: Int = 0,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val key = PhotoCache.key(uid, index)
    val version by PhotoCache.version.collectAsState()
    val state by produceState<PhotoState>(
        initialValue = PhotoCache.get(key)?.let { PhotoState.Loaded(it) } ?: PhotoState.Loading,
        key,
        version,
    ) {
        val cached = PhotoCache.get(key)
        value = if (cached != null) {
            PhotoState.Loaded(cached)
        } else {
            try {
                val bytes = Services.photoRepository.loadPhoto(uid, index)
                val bitmap = bytes?.let { PhotoCache.decode(it) }
                if (bitmap == null) {
                    PhotoState.Empty
                } else {
                    PhotoCache.put(key, bitmap)
                    PhotoState.Loaded(bitmap)
                }
            } catch (e: Exception) {
                PhotoState.Empty
            }
        }
    }

    Box(modifier) {
        when (val s = state) {
            PhotoState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            PhotoState.Empty -> NoPhoto()
            is PhotoState.Loaded -> Image(
                bitmap = s.bitmap,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun NoPhoto() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
    }
}
