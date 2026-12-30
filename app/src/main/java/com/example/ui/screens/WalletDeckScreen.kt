package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.contacts.GoogleContactsHelper
import com.example.data.export.VCardExporter
import com.example.data.model.BusinessCard
import com.example.ui.components.*
import com.example.ui.viewmodel.CardsUiState
import com.example.ui.viewmodel.WalletViewModel

private val candy get() = if (com.example.ui.theme.isDarkUi)
    listOf(Color(0xFF3B2F5C), Color(0xFF532B3A), Color(0xFF1F4430), Color(0xFF213A5E), Color(0xFF4D3C10))
else listOf(Color(0xFFE9DDFF), Color(0xFFFFD9E2), Color(0xFFCDF2D6), Color(0xFFD6E3FF), Color(0xFFFFE7A8))

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun WalletDeckScreen(viewModel: WalletViewModel, onCardClick: (BusinessCard) -> Unit) {
    val context = LocalContext.current
    val state by viewModel.cardsUiState.collectAsState()
    val cards by viewModel.filteredCards.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val filter by viewModel.cardTypeFilter.collectAsState()
    val selecting by viewModel.isSelectionMode.collectAsState()
    val selected by viewModel.selectedCardIds.collectAsState()
    val compact by viewModel.compactStackView.collectAsState()
    var open by remember { mutableStateOf<String?>(null) }
    var qr by remember { mutableStateOf<BusinessCard?>(null) }
    var delete by remember { mutableStateOf<BusinessCard?>(null) }
    var bulkDelete by remember { mutableStateOf(false) }
    var tag by remember { mutableStateOf<String?>(null) }
    BackHandler(selecting) { viewModel.clearSelection() }

    fun launch(intent: Intent) = try { context.startActivity(intent) } catch (e: android.content.ActivityNotFoundException) {
        android.widget.Toast.makeText(context, "No app for that", android.widget.Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (selecting) "${selected.size} picked" else "Your people", Modifier.weight(1f),
                    style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
                val dark = com.example.ui.theme.isDarkUi
                MorphButton(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Switch theme",
                    MaterialTheme.colorScheme.primaryContainer, 44) {
                    com.example.ui.theme.darkOverride = !dark
                    context.getSharedPreferences("cardwallet_prefs", 0).edit().putBoolean("dark", !dark).apply()
                }
            }
            Spacer(Modifier.height(12.dp))
            if (selecting) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val tint = MaterialTheme.colorScheme.primaryContainer
                val picked = { cards.filter { it.id in selected } }
                MorphButton(Icons.Rounded.SelectAll, "Select all", tint) { viewModel.selectAllCards(cards) }
                MorphButton(Icons.Rounded.Label, "Tag", tint) { tag = "" }
                MorphButton(Icons.Rounded.Share, "Share as vCard", tint) { VCardExporter.shareCardsAsVcf(context, picked()) }
                MorphButton(Icons.Rounded.TableChart, "Share as CSV", tint) { VCardExporter.shareCardsAsCsv(context, picked()) }
                MorphButton(Icons.Rounded.Delete, "Delete", tint) { bulkDelete = true }
                MorphButton(Icons.Rounded.Close, "Done", tint) { viewModel.clearSelection() }
            } else {
                TextField(query, viewModel::onSearchQueryChanged, Modifier.fillMaxWidth(), singleLine = true,
                    shape = com.example.ui.theme.ExpressiveShapes.small, placeholder = { Text("Name, skill, place…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "PHYSICAL" to "Paper", "VIRTUAL" to "Digital").forEach { (key, label) ->
                        androidx.compose.material3.ToggleButton(filter == key, { viewModel.setCardTypeFilter(key) }, Modifier.tactile(),
                            shapes = androidx.compose.material3.ToggleButtonDefaults.shapes(com.example.ui.theme.ExpressiveShapes.small, com.example.ui.theme.ExpressiveShapes.extraSmall, com.example.ui.theme.ExpressiveShapes.small)) { Text(label) }
                    }
                }
            }
        }
        if (cards.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (state is CardsUiState.Loading) androidx.compose.material3.LoadingIndicator() else {
                    Image(androidx.compose.ui.res.painterResource(com.example.R.drawable.ob_find), null, Modifier.size(180.dp))
                    Text(if (query.isBlank()) "Tap the camera to add someone" else "No match")
                }
            }
        }
        items(cards, key = { it.id }) { card ->
            val picked = card.id in selected
            Row(
                Modifier.animateItem(placementSpec = spring(0.7f, 350f)).fillMaxWidth().tactile(depth = 5f)
                    .clip(com.example.ui.theme.ExpressiveShapes.medium)
                    .background(if (picked) MaterialTheme.colorScheme.inversePrimary else candy[Math.floorMod(card.id.hashCode(), candy.size)])
                    .combinedClickable(
                        onClick = { if (selecting) viewModel.toggleCardSelection(card.id) else onCardClick(card) },
                        onLongClick = { viewModel.startSelectionMode(card.id) }
                    )
                    .padding(if (compact) 8.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.example.ui.components.CardThumb(card)
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    val ellipsis = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    Text(card.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = ellipsis)
                    listOf(card.title, card.company).filter { it.isNotBlank() && !it.equals(card.name, ignoreCase = true) }.forEach {
                        Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = ellipsis)
                    }
                }
            }
        }
    }

    qr?.let { CardQrDialog(it) { qr = null } }
    if (delete != null || bulkDelete) AlertDialog(
        onDismissRequest = { delete = null; bulkDelete = false },
        title = { Text(delete?.let { "Delete ${it.name}?" } ?: "Delete ${selected.size} cards?") },
        confirmButton = {
            TextButton({
                delete?.let { viewModel.deleteCard(it.id) } ?: viewModel.deleteSelectedCards()
                delete = null; bulkDelete = false
            }) { Text("Delete") }
        },
        dismissButton = { TextButton({ delete = null; bulkDelete = false }) { Text("Keep") } }
    )
    tag?.let { value ->
        AlertDialog(
            onDismissRequest = { tag = null },
            title = { Text("Add a tag") },
            text = { OutlinedTextField(value, { tag = it }, singleLine = true) },
            confirmButton = { TextButton({ viewModel.addTagToSelectedCards(value); tag = null }) { Text("Add") } }
        )
    }
}
