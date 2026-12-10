package app.qat.netcut.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import app.qat.netcut.R

@Immutable
data class QatColors(
    val bg: Color, val s1: Color, val s2: Color, val line: Color,
    val tx: Color, val mu: Color, val mint: Color, val coral: Color,
    val coralText: Color, val ink: Color, val coralBg: Color, val coralLine: Color,
    val offTrack: Color, val dark: Boolean,
)

val QatDark = QatColors(
    bg = Color(0xFF0C1412), s1 = Color(0xFF141F1C), s2 = Color(0xFF1C2A26), line = Color(0xFF27382F),
    tx = Color(0xFFEAF2EE), mu = Color(0xFF93AAA0), mint = Color(0xFF4FE3A1), coral = Color(0xFFFF6A4D),
    coralText = Color(0xFFFF8A72), ink = Color(0xFF06130E), coralBg = Color(0xFF2A1A17),
    coralLine = Color(0xFF5A2E26), offTrack = Color(0xFF3A2420), dark = true,
)

val QatLight = QatColors(
    bg = Color(0xFFF4F7F5), s1 = Color(0xFFFFFFFF), s2 = Color(0xFFE8EFEB), line = Color(0xFFD5E0DA),
    tx = Color(0xFF0E1A16), mu = Color(0xFF566A61), mint = Color(0xFF0B8A55), coral = Color(0xFFD13A1F),
    coralText = Color(0xFFB8321A), ink = Color(0xFFFFFFFF), coralBg = Color(0xFFFDECE8),
    coralLine = Color(0xFFF0B8AC), offTrack = Color(0xFFF6D9D3), dark = false,
)

val LocalQat = staticCompositionLocalOf { QatDark }

val Body = FontFamily(
    Font(R.font.plex_regular, FontWeight.Normal),
    Font(R.font.plex_medium, FontWeight.Medium),
    Font(R.font.plex_semibold, FontWeight.SemiBold),
    Font(R.font.plex_semibold, FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
val Display = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.readex_pro, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.readex_pro, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.readex_pro, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

private val QatTypography = Typography().let { t ->
    t.copy(
        displayLarge = t.displayLarge.copy(fontFamily = Display), displayMedium = t.displayMedium.copy(fontFamily = Display),
        displaySmall = t.displaySmall.copy(fontFamily = Display), headlineLarge = t.headlineLarge.copy(fontFamily = Display),
        headlineMedium = t.headlineMedium.copy(fontFamily = Display), headlineSmall = t.headlineSmall.copy(fontFamily = Display),
        titleLarge = t.titleLarge.copy(fontFamily = Display), titleMedium = t.titleMedium.copy(fontFamily = Body),
        titleSmall = t.titleSmall.copy(fontFamily = Body), bodyLarge = t.bodyLarge.copy(fontFamily = Body),
        bodyMedium = t.bodyMedium.copy(fontFamily = Body), bodySmall = t.bodySmall.copy(fontFamily = Body),
        labelLarge = t.labelLarge.copy(fontFamily = Body), labelMedium = t.labelMedium.copy(fontFamily = Body),
        labelSmall = t.labelSmall.copy(fontFamily = Body),
    )
}

object Q {
    val c: QatColors @Composable get() = LocalQat.current
}

/** theme: 0 system, 1 dark, 2 light */
@Composable
fun QatTheme(theme: Int, content: @Composable () -> Unit) {
    val dark = when (theme) { 1 -> true; 2 -> false; else -> isSystemInDarkTheme() }
    val c = if (dark) QatDark else QatLight
    val scheme = if (dark) darkColorScheme(background = c.bg, surface = c.s1, primary = c.mint, onSurface = c.tx)
    else lightColorScheme(background = c.bg, surface = c.s1, primary = c.mint, onSurface = c.tx)
    val view = LocalView.current
    SideEffect {
        val w = (view.context as Activity).window
        w.statusBarColor = c.bg.toArgb()
        w.navigationBarColor = c.s1.toArgb()
        WindowCompat.getInsetsController(w, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalQat provides c) {
        MaterialTheme(colorScheme = scheme, typography = QatTypography, content = content)
    }
}
