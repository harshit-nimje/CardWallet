package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Button whose corners morph from round to squircle while pressed. */
@Composable
fun MorphButton(icon: ImageVector, label: String, color: androidx.compose.ui.graphics.Color, size: Int = 52, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val corner by animateIntAsState(if (pressed) 18 else 30, spring(0.4f, 500f), label = "morph")
    val scale = animateFloatAsState(if (pressed) 0.86f else 1f, spring(0.4f, 600f), label = "squish")
    Surface(color = color, shape = RoundedCornerShape(corner.coerceIn(0, 50)), modifier = Modifier
        .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
        .size(size.dp).clip(RoundedCornerShape(corner.coerceIn(0, 50)))
        .clickable(source, ripple(), onClick = onClick)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label) }
    }
}

private val tabs = listOf("Wallet" to Icons.Rounded.Style, "Find" to Icons.Rounded.AutoAwesome,
    "Import" to Icons.Rounded.Contacts, "Settings" to Icons.Rounded.Settings)

@Composable
fun FloatingDock(selected: Int, onSelect: (Int) -> Unit, onScan: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.navigationBarsPadding().padding(8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Surface(shape = com.example.ui.theme.ExpressiveShapes.medium, color = MaterialTheme.colorScheme.primaryContainer, shadowElevation = 8.dp) {
            Row(Modifier.padding(6.dp), Arrangement.spacedBy(2.dp)) {
                tabs.forEachIndexed { i, (name, icon) ->
                    val on = i == selected
                    Surface(onClick = { onSelect(i) }, shape = com.example.ui.theme.ExpressiveShapes.small,
                        color = if (on) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent) {
                        Row(Modifier.height(48.dp).padding(horizontal = 10.dp)
                            .animateContentSize(spring(0.8f, 900f)), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, name)
                            if (on) Text("  $name", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
        MorphButton(Icons.Rounded.AddAPhoto, "Scan card", MaterialTheme.colorScheme.secondaryContainer, 60, onScan)
    }
}
