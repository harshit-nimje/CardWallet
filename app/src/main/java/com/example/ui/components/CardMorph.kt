package com.example.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BusinessCard
import com.example.ui.theme.*

val LocalShared = compositionLocalOf<SharedTransitionScope?> { null }
val LocalScreenScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Same key on list thumbnail and detail card = one morphs into the other. */
@Composable
fun Modifier.sharedCard(id: Any): Modifier {
    val shared = LocalShared.current ?: return this
    val screen = LocalScreenScope.current ?: return this
    return with(shared) { this@sharedCard.sharedBounds(rememberSharedContentState("card-$id"), screen) }
}

/** Fixed 112x71 slot so text lines up for both landscape and portrait cards. */
@Composable
fun CardThumb(card: BusinessCard) {
    Box(Modifier.size(112.dp, 71.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.sharedCard(card.id).size(if (card.isVertical) 45.dp else 112.dp, 71.dp)
                .clip(ExpressiveShapes.extraSmall).background(CardGradients.getBrush(card.cardColor)),
            contentAlignment = Alignment.Center
        ) {
            if (card.frontImageUri.isBlank()) Text(card.company.ifBlank { card.name }, Modifier.padding(4.dp),
                color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 3, textAlign = TextAlign.Center)
            else AsyncImage(card.frontImageUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}
