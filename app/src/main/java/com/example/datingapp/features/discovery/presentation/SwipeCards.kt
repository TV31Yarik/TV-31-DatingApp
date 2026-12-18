package com.example.datingapp.features.discovery.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.datingapp.features.profile.domain.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

enum class SwipeDirection { LEFT, RIGHT }

class SwipeController {
    internal val requests = MutableSharedFlow<SwipeDirection>(extraBufferCapacity = 1)

    fun swipe(direction: SwipeDirection) {
        requests.tryEmit(direction)
    }
}

@Composable
fun SwipeCards(
    top: UserProfile,
    next: UserProfile?,
    controller: SwipeController,
    onSwiped: (UserProfile, SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    var width by remember { mutableFloatStateOf(1f) }
    val backOffset = with(LocalDensity.current) { 40.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) },
    ) {
        key(top.uid) {
            val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
            var flying by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            suspend fun flyOut(direction: SwipeDirection) {
                if (flying) return
                flying = true
                val sign = if (direction == SwipeDirection.RIGHT) 1f else -1f
                offset.animateTo(Offset(sign * width * 1.5f, offset.value.y), tween(250))
                onSwiped(top, direction)
            }

            LaunchedEffect(Unit) {
                controller.requests.collect { flyOut(it) }
            }

            val progress = min(abs(offset.value.x) / (width * 0.35f), 1f)

            if (next != null) {
                ProfileCard(
                    profile = next,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 0.9f + 0.1f * progress
                            scaleX = scale
                            scaleY = scale
                            translationY = backOffset * (1f - progress)
                        },
                )
            }

            ProfileCard(
                profile = top,
                onBlocked = { scope.launch { flyOut(SwipeDirection.LEFT) } },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = offset.value.x
                        translationY = offset.value.y
                        rotationZ = offset.value.x / width * 20f
                    }
                    .pointerInput(top.uid) {
                        detectDragGestures(
                            onDrag = { change, drag ->
                                change.consume()
                                scope.launch { offset.snapTo(offset.value + drag) }
                            },
                            onDragEnd = {
                                scope.launch {
                                    val x = offset.value.x
                                    if (abs(x) > width * 0.35f) {
                                        flyOut(if (x > 0) SwipeDirection.RIGHT else SwipeDirection.LEFT)
                                    } else {
                                        offset.animateTo(Offset.Zero, spring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { offset.animateTo(Offset.Zero, spring()) }
                            },
                        )
                    },
            )
        }
    }
}
