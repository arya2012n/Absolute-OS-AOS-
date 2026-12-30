package com.example.ui.theme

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
data class AbsoluteExtras(
    val isDark: Boolean,
    val signalOrange: Color,
    val signalOrangeSoft: Color,
    val bentoDarkCard: Color,
    val bentoDarkInk: Color,
    val bentoDarkMuted: Color,
    val bentoDarkBorder: Color,
    val subtleBorder: Color,
    val cardSurface: Color,
    val glassSurface: Color,
    val textMuted: Color,
    val textDim: Color,
    val tagAd: Color,
    val tagTracker: Color,
    val tagIp: Color
)

val LocalAbsoluteExtras = staticCompositionLocalOf {
    AbsoluteExtras(
        isDark = true,
        signalOrange = SignalOrange,
        signalOrangeSoft = SignalOrangeSoft,
        bentoDarkCard = JetBlackCard,
        bentoDarkInk = OffWhiteInk,
        bentoDarkMuted = OffWhiteMuted,
        bentoDarkBorder = CharcoalBorder,
        subtleBorder = CharcoalBorder,
        cardSurface = CharcoalSurface,
        glassSurface = DarkGlassSurface,
        textMuted = OffWhiteMuted,
        textDim = OffWhiteDim,
        tagAd = TagAdColor,
        tagTracker = TagTrackerColor,
        tagIp = TagIpLeakColor
    )
}

private val AbsoluteDarkColorScheme = darkColorScheme(
    primary = SignalOrange,
    onPrimary = Color(0xFF0B0B0C),
    primaryContainer = SignalOrangeSoft,
    onPrimaryContainer = OffWhiteInk,
    secondary = OffWhiteInk,
    onSecondary = ObsidianBg,
    background = ObsidianBg,
    onBackground = OffWhiteInk,
    surface = CharcoalSurface,
    onSurface = OffWhiteInk,
    surfaceVariant = CharcoalSurfaceElevated,
    onSurfaceVariant = OffWhiteMuted,
    outline = CharcoalBorder,
    outlineVariant = Color(0xFF1F1F23),
    error = StatusAlertRed,
    onError = Color.White
)

private val AbsoluteLightColorScheme = lightColorScheme(
    primary = SignalOrange,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE6D6),
    onPrimaryContainer = Color(0xFF3B1500),
    secondary = JetBlackCard,
    onSecondary = PureWhiteSurface,
    background = WarmPaperBg,
    onBackground = InkBlack,
    surface = PureWhiteSurface,
    onSurface = InkBlack,
    surfaceVariant = SoftStoneSurface,
    onSurfaceVariant = InkMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFE0E0DA),
    error = StatusAlertRed,
    onError = Color.White
)

val AbsoluteShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AbsoluteOsTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AbsoluteDarkColorScheme else AbsoluteLightColorScheme
    val extras = if (darkTheme) {
        AbsoluteExtras(
            isDark = true,
            signalOrange = SignalOrange,
            signalOrangeSoft = SignalOrangeSoft,
            bentoDarkCard = Color(0xFF111113),
            bentoDarkInk = OffWhiteInk,
            bentoDarkMuted = OffWhiteMuted,
            bentoDarkBorder = CharcoalBorder,
            subtleBorder = CharcoalBorder,
            cardSurface = CharcoalSurface,
            glassSurface = Color(0xD9121214),
            textMuted = OffWhiteMuted,
            textDim = OffWhiteDim,
            tagAd = TagAdColor,
            tagTracker = TagTrackerColor,
            tagIp = TagIpLeakColor
        )
    } else {
        AbsoluteExtras(
            isDark = false,
            signalOrange = SignalOrange,
            signalOrangeSoft = Color(0x22FF5E00),
            bentoDarkCard = JetBlackCard,
            bentoDarkInk = OffWhiteInk,
            bentoDarkMuted = OffWhiteMuted,
            bentoDarkBorder = Color(0xFF26262A),
            subtleBorder = LightBorder,
            cardSurface = PureWhiteSurface,
            glassSurface = Color(0xE8FFFFFF),
            textMuted = InkMuted,
            textDim = InkDim,
            tagAd = TagAdColor,
            tagTracker = Color(0xFFC2820A),
            tagIp = Color(0xFF1E8F85)
        )
    }

    CompositionLocalProvider(LocalAbsoluteExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AbsoluteTypography,
            shapes = AbsoluteShapes,
            content = content
        )
    }
}

object AbsoluteTheme {
    val extras: AbsoluteExtras
        @Composable
        get() = LocalAbsoluteExtras.current
}
