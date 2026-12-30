package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(44.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    palette: String = "DEFAULT",
    content: @Composable () -> Unit,
) {
    val dark = darkOverride ?: androidx.compose.foundation.isSystemInDarkTheme()
    isDarkUi = dark
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        (view.context as? android.app.Activity)?.window?.let {
            val bars = androidx.core.view.WindowCompat.getInsetsController(it, view)
            bars.isAppearanceLightStatusBars = !dark
            bars.isAppearanceLightNavigationBars = !dark
        }
    }
    val accent = if (dark) PastelSand else when (palette) {
        "MINT" -> Color(0xFF00695C)
        "ROSE" -> Color(0xFFB4265A)
        "SLATE" -> Color(0xFF1F62B8)
        "PEACH" -> Color(0xFFA84300)
        "LAVENDER" -> Color(0xFF8E3FB8)
        else -> PastelSand
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scheme = if (dynamicColor && android.os.Build.VERSION.SDK_INT >= 31) (if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)) else (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = accent, onPrimary = DarkSurface,
        primaryContainer = PastelSandDark, onPrimaryContainer = TextPrimary,
        secondary = PastelClay, secondaryContainer = PastelClayDark, onSecondaryContainer = TextPrimary,
        background = DarkBackground, onBackground = TextPrimary,
        surface = DarkBackground, onSurface = TextPrimary,
        surfaceVariant = DarkSurfaceVariant, onSurfaceVariant = TextSecondary,
        outline = DarkBorder
    )
    MaterialTheme(colorScheme = scheme, typography = Typography, shapes = ExpressiveShapes, content = content)
}
