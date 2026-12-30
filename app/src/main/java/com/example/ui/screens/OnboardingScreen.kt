package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.tactile
import com.example.ui.viewmodel.WalletViewModel
import kotlinx.coroutines.launch

private val reasons = listOf(
    Triple(R.drawable.ob_card, "Keep the card, not just a number", "Contacts saves text. CardWallet keeps both sides, just as you got it."),
    Triple(R.drawable.ob_pin, "Remember why you saved them", "Note where you met and set a follow-up in one tap."),
    Triple(R.drawable.ob_find, "Find who you need", "Forgot the name? Ask for the skill or job instead.")
)

@Composable
fun OnboardingScreen(viewModel: WalletViewModel, onDone: () -> Unit) {
    val pager = rememberPagerState { reasons.size + 1 }
    val scope = rememberCoroutineScope()
    val palette by viewModel.selectedPaletteTheme.collectAsState()
    val compact by viewModel.compactStackView.collectAsState()
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    val last = pager.currentPage == reasons.size
    BackHandler(pager.currentPage > 0) { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                if (page < reasons.size) {
                    val (art, title, body) = reasons[page]
                    Image(painterResource(art), null, Modifier.size(220.dp).tactile(depth = 18f).graphicsLayer {
                        val away = (pager.currentPage - page) + pager.currentPageOffsetFraction
                        rotationY = away * 45f
                        translationY = bob * 8.dp.toPx()
                        rotationZ = bob * 2f
                    })
                    Spacer(Modifier.height(32.dp))
                    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Text(body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                } else {
                    Text("Make it yours", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(24.dp))
                    Text("Pick a colour")
                    listOf("DEFAULT", "MINT", "LAVENDER", "ROSE", "SLATE", "PEACH").chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { name ->
                                FilterChip(palette == name, { viewModel.setSelectedPaletteTheme(name) },
                                    { Text(name.lowercase().replaceFirstChar(Char::uppercase)) }, Modifier.tactile())
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("How should cards stack?")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(!compact, { viewModel.setCompactStackView(false) }, { Text("Roomy") }, Modifier.tactile())
                        FilterChip(compact, { viewModel.setCompactStackView(true) }, { Text("Compact") }, Modifier.tactile())
                    }
                }
            }
        }
        Button(
            onClick = { if (last) onDone() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
            modifier = Modifier.fillMaxWidth().height(56.dp).tactile()
        ) { Text(if (last) "Get started" else "Next") }
        TextButton(onClick = onDone, enabled = !last) { Text(if (last) "" else "Skip") }
    }
}
