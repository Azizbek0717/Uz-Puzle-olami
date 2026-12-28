package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudioExtraColors(
    val boardFelt: Color,
    val boardBorder: Color,
    val starGold: Color,
    val headerGlowStart: Color,
    val headerGlowEnd: Color,
)

val LocalStudioColors = staticCompositionLocalOf {
    StudioExtraColors(
        boardFelt = StudioBoardFelt,
        boardBorder = StudioBoardBorder,
        starGold = GoldStarColor,
        headerGlowStart = CobaltPrimary,
        headerGlowEnd = Color(0xFF2875D9),
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = EmeraldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseContainer,
    onErrorContainer = Color(0xFF5A0B15),
    background = StudioCreamBg,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = StudioInkMuted,
    outline = StudioOutline,
    outlineVariant = StudioBoardFelt,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkCobaltPrimary,
    onPrimary = Color(0xFF0A244F),
    primaryContainer = DarkCobaltContainer,
    onPrimaryContainer = DarkOnCobaltContainer,
    secondary = DarkAmberSecondary,
    onSecondary = Color(0xFF422200),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkOnAmberContainer,
    tertiary = DarkEmeraldTertiary,
    onTertiary = Color(0xFF023123),
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = Color(0xFFCFF6E8),
    error = Color(0xFFFF8895),
    onError = Color(0xFF4E000C),
    background = DarkStudioBg,
    onBackground = DarkInk,
    surface = DarkStudioSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkStudioSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = DarkBoardBorder,
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PazlOlamiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) {
        StudioExtraColors(
            boardFelt = DarkBoardFelt,
            boardBorder = DarkBoardBorder,
            starGold = GoldStarColor,
            headerGlowStart = Color(0xFF173A72),
            headerGlowEnd = Color(0xFF2857A3),
        )
    } else {
        StudioExtraColors(
            boardFelt = StudioBoardFelt,
            boardBorder = StudioBoardBorder,
            starGold = GoldStarColor,
            headerGlowStart = CobaltPrimary,
            headerGlowEnd = Color(0xFF2E7CE6),
        )
    }

    CompositionLocalProvider(LocalStudioColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = StudioShapes,
            content = content,
        )
    }
}
