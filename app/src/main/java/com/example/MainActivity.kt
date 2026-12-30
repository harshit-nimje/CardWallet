package com.example

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.model.BusinessCard
import com.example.ui.screens.AiFinderScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CardDetailScreen
import com.example.ui.screens.ContactsImportScreen
import com.example.ui.screens.ScanCardScreen
import com.example.ui.screens.WalletDeckScreen
import com.example.ui.screens.signOutUser
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.WalletViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

sealed interface WalletScreen {
    data object Deck : WalletScreen
    data class Detail(val card: BusinessCard) : WalletScreen
    data object Scan : WalletScreen
    data object AiFinder : WalletScreen
    data object ContactsImport : WalletScreen
    data object Settings : WalletScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check contract with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(0, 0),
            navigationBarStyle = androidx.activity.SystemBarStyle.light(0, 0)
        )

        getSharedPreferences("cardwallet_prefs", MODE_PRIVATE).let {
            if (it.contains("dark")) com.example.ui.theme.darkOverride = it.getBoolean("dark", false)
        }

        setContent {
            AppRoot()
        }
    }
}

@Composable
fun AppRoot(
    viewModel: WalletViewModel = viewModel()
) {
    val useMaterialDynamicTheme by viewModel.useMaterialDynamicTheme.collectAsState()
    val selectedPaletteTheme by viewModel.selectedPaletteTheme.collectAsState()

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    val isGuest by viewModel.isGuestMode.collectAsState()

    MyApplicationTheme(
        darkTheme = false,
        dynamicColor = useMaterialDynamicTheme,
        palette = selectedPaletteTheme
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose {
                    Firebase.auth.removeAuthStateListener(listener)
                }
            }

            val prefs = androidx.compose.ui.platform.LocalContext.current
                .getSharedPreferences("cardwallet_prefs", android.content.Context.MODE_PRIVATE)
            var onboarded by remember { mutableStateOf(prefs.getBoolean("onboarded", false)) }
            if (currentUser == null && !isGuest && !onboarded) {
                com.example.ui.screens.OnboardingScreen(viewModel) {
                    prefs.edit().putBoolean("onboarded", true).apply()
                    onboarded = true
                }
            } else if (currentUser == null && !isGuest) {
                AuthScreen(
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    },
                    onContinueAsGuest = {
                        viewModel.continueAsGuest()
                    }
                )
            } else {
                WalletMainFlow(
                    user = currentUser,
                    isGuest = isGuest,
                    onSignOutRequested = {
                        viewModel.exitGuestMode()
                        currentUser = null
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun WalletMainFlow(
    user: FirebaseUser?,
    isGuest: Boolean,
    onSignOutRequested: () -> Unit,
    viewModel: WalletViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentScreen by remember { mutableStateOf<WalletScreen>(WalletScreen.Deck) }
    val useMaterialTheme by viewModel.useMaterialDynamicTheme.collectAsState()
    val paletteTheme by viewModel.selectedPaletteTheme.collectAsState()

    MyApplicationTheme(darkTheme = false, dynamicColor = useMaterialTheme, palette = paletteTheme) {
        // System back returns to the wallet instead of closing the app
        androidx.activity.compose.BackHandler(currentScreen != WalletScreen.Deck) { currentScreen = WalletScreen.Deck }
        val tabs = listOf(WalletScreen.Deck, WalletScreen.AiFinder, WalletScreen.ContactsImport, WalletScreen.Settings)
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        val fadeInSpec = androidx.compose.material3.MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val fadeOutSpec = androidx.compose.material3.MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val saved = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
        androidx.compose.animation.SharedTransitionLayout {
        val shared = this
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = { fadeIn(fadeInSpec) togetherWith fadeOut(fadeOutSpec) },
            label = "screen_transition"
        ) { screen ->
            androidx.compose.runtime.CompositionLocalProvider(com.example.ui.components.LocalShared provides shared, com.example.ui.components.LocalScreenScope provides this) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().padding(bottom = if (screen in tabs.drop(1)) 96.dp else 0.dp)) {
            when (screen) {
                is WalletScreen.Deck -> {
                    saved.SaveableStateProvider("deck") { WalletDeckScreen(viewModel) { card -> currentScreen = WalletScreen.Detail(card) } }
                }
                is WalletScreen.Detail -> {
                    CardDetailScreen(
                        card = screen.card,
                        viewModel = viewModel,
                        onBack = { currentScreen = WalletScreen.Deck }
                    )
                }
                is WalletScreen.Scan -> {
                    ScanCardScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = WalletScreen.Deck },
                        onSaved = { currentScreen = WalletScreen.Deck }
                    )
                }
                is WalletScreen.AiFinder -> {
                    AiFinderScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = WalletScreen.Deck },
                        onCardClick = { card -> currentScreen = WalletScreen.Detail(card) }
                    )
                }
                is WalletScreen.ContactsImport -> {
                    ContactsImportScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = WalletScreen.Deck },
                        onCardImported = { currentScreen = WalletScreen.Deck }
                    )
                }
                is WalletScreen.Settings -> {
                    com.example.ui.screens.SettingsScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = WalletScreen.Deck },
                        onSignOut = {
                            signOutUser(
                                context = context,
                                credentialManager = credentialManager,
                                onSignOutComplete = onSignOutRequested,
                                scope = coroutineScope
                            )
                        }
                    )
                }
            }
        }
        }
        }
        }
        androidx.compose.animation.AnimatedVisibility(
            currentScreen in tabs, Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
            enter = androidx.compose.animation.slideInVertically { it },
            exit = androidx.compose.animation.slideOutVertically { it }
        ) {
            com.example.ui.components.FloatingDock(
                selected = tabs.indexOf(currentScreen).coerceAtLeast(0),
                onSelect = { currentScreen = tabs[it] },
                onScan = { currentScreen = WalletScreen.Scan }
            )
        }
        }
    }
}
