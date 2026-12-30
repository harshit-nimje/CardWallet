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
    val accent = when (palette) {
        "MINT" -> Color(0xFF00695C)
        "ROSE" -> Color(0xFFB4265A)
        "SLATE" -> Color(0xFF1F62B8)
        "PEACH" -> Color(0xFFA84300)
        "LAVENDER" -> Color(0xFF8E3FB8)
        else -> PastelSand
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scheme = if (dynamicColor && android.os.Build.VERSION.SDK_INT >= 31) dynamicLightColorScheme(context) else lightColorScheme(
        primary = accent, onPrimary = Color.White,
        primaryContainer = PastelSandDark, onPrimaryContainer = TextPrimary,
        secondary = PastelClay, secondaryContainer = PastelClayDark, onSecondaryContainer = TextPrimary,
        background = DarkBackground, onBackground = TextPrimary,
        surface = DarkBackground, onSurface = TextPrimary,
        surfaceVariant = DarkSurfaceVariant, onSurfaceVariant = TextSecondary,
        outline = DarkBorder
    )
    MaterialTheme(colorScheme = scheme, typography = Typography, shapes = ExpressiveShapes, content = content)
}
