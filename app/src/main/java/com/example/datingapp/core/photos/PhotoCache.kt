package com.example.datingapp.core.photos

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

object PhotoCache {
    private val cache = LruCache<String, ImageBitmap>(40)
    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version

    fun key(uid: String, index: Int) = "$uid/$index"

    fun get(key: String): ImageBitmap? = cache.get(key)

    fun put(key: String, bitmap: ImageBitmap) {
        cache.put(key, bitmap)
    }

    fun invalidate(uid: String) {
        cache.snapshot().keys.filter { it.startsWith("$uid/") }.forEach { cache.remove(it) }
        _version.value = _version.value + 1
    }

    suspend fun decode(bytes: ByteArray): ImageBitmap? = withContext(Dispatchers.Default) {
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }
}
