package com.haydinamaza.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.haydinamaza.app.R
import com.haydinamaza.app.model.ThemeMode

val QuranArabicFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold)
)

@Immutable
data class HaydiColors(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardElevated: Color,
    val gold: Color,
    val goldLight: Color,
    val goldDark: Color,
    val goldBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onGold: Color,
    val navBg: Color,
    val divider: Color,
    val isDark: Boolean
)

val DarkNavyColors = HaydiColors(
    bgTop = Color(0xFF071426),
    bgBottom = Color(0xFF040C18),
    cardBg = Color(0xFF0B1A30),
    cardElevated = Color(0xFF112440),
    gold = Color(0xFFE9B83F),
    goldLight = Color(0xFFF7D56E),
    goldDark = Color(0xFFB88624),
    goldBorder = Color(0x88E9B83F),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF9FB2CA),
    onGold = Color(0xFF071426),
    navBg = Color(0xFF08162A),
    divider = Color(0x33E9B83F),
    isDark = true
)

val LightIvoryColors = HaydiColors(
    bgTop = Color(0xFFF7F4EC),
    bgBottom = Color(0xFFEDE8DB),
    cardBg = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFFDFBF7),
    gold = Color(0xFFB8861B),
    goldLight = Color(0xFFD9A63A),
    goldDark = Color(0xFF8C6310),
    goldBorder = Color(0x88B8861B),
    textPrimary = Color(0xFF0E1D33),
    textSecondary = Color(0xFF4A5B73),
    onGold = Color(0xFFFFFFFF),
    navBg = Color(0xFFFFFFFF),
    divider = Color(0x338C6310),
    isDark = false
)

val LocalHaydiColors = staticCompositionLocalOf { DarkNavyColors }

@Composable
fun HaydiNamazaTheme(
    themeMode: ThemeMode,
    fontScale: Float = 1.0f,
    highContrast: Boolean = false,
    accentColorHex: Long = 0xFFE9B83F,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK_NAVY -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val rawBase = if (useDark) DarkNavyColors else LightIvoryColors
    val basePalette = if (accentColorHex != 0xFFE9B83FL) {
        val acc = Color(accentColorHex)
        val onAcc = if (acc.luminance() > 0.45f) Color(0xFF071426) else Color(0xFFFFFFFF)
        rawBase.copy(
            gold = acc,
            goldLight = acc.copy(alpha = 0.88f),
            goldDark = acc,
            goldBorder = acc.copy(alpha = 0.60f),
            divider = acc.copy(alpha = 0.25f),
            onGold = onAcc
        )
    } else rawBase
    val palette = if (highContrast) {
        if (useDark) {
            basePalette.copy(
                bgTop = Color(0xFF000000),
                bgBottom = Color(0xFF050B14),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFD6E0EC),
                goldBorder = Color(0xFFE5B646)
            )
        } else {
            basePalette.copy(
                textPrimary = Color(0xFF000000),
                textSecondary = Color(0xFF1F2D3D),
                goldBorder = Color(0xFF8C6310)
            )
        }
    } else basePalette

    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = palette.gold,
            onPrimary = palette.onGold,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            secondary = palette.goldLight
        )
    } else {
        lightColorScheme(
            primary = palette.gold,
            onPrimary = palette.onGold,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            secondary = palette.goldDark
        )
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontScale.coerceIn(0.85f, 1.3f)
    )

    CompositionLocalProvider(
        LocalHaydiColors provides palette,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
