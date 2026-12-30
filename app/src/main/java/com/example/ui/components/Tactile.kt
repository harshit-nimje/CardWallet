package com.example.ui.components

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

/** 2.5D press: the surface dips toward the finger and springs back. Never consumes touches. */
fun Modifier.tactile(depth: Float = 6f, sink: Float = 0.03f): Modifier = composed {
    var target by remember { mutableStateOf(Offset.Zero) }
    var down by remember { mutableStateOf(false) }
    val tilt = animateOffsetAsState(target, spring(0.45f, 400f), label = "tilt")
    val press = animateOffsetAsState(Offset(if (down) 1f else 0f, 0f), spring(0.5f, 600f), label = "press")
    pointerInput(Unit) {
        awaitEachGesture {
            val touch = awaitFirstDown(requireUnconsumed = false).position
            down = true
            target = Offset(
                (touch.x / size.width * 2f - 1f).coerceIn(-1f, 1f),
                (touch.y / size.height * 2f - 1f).coerceIn(-1f, 1f)
            )
            waitForUpOrCancellation()
            down = false
            target = Offset.Zero
        }
    }.graphicsLayer {
        rotationY = tilt.value.x * depth
        rotationX = -tilt.value.y * depth
        val s = 1f - sink * press.value.x
        scaleX = s
        scaleY = s
        cameraDistance = 16f * density
    }
}
