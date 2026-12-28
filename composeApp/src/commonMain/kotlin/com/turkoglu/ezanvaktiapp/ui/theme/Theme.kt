package com.turkoglu.ezanvaktiapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGoldDark
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGoldSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.BackgroundDark
import com.turkoglu.ezanvaktiapp.core.presentation.BackgroundLight
import com.turkoglu.ezanvaktiapp.core.presentation.BackgroundSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.BorderDark
import com.turkoglu.ezanvaktiapp.core.presentation.BorderLight
import com.turkoglu.ezanvaktiapp.core.presentation.BorderSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmeraldDarkAccent
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmeraldSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.ReadingPaperDark
import com.turkoglu.ezanvaktiapp.core.presentation.ReadingPaperLight
import com.turkoglu.ezanvaktiapp.core.presentation.ReadingPaperSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.SurfaceDark
import com.turkoglu.ezanvaktiapp.core.presentation.SurfaceLight
import com.turkoglu.ezanvaktiapp.core.presentation.SurfaceSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.SurfaceVariantDark
import com.turkoglu.ezanvaktiapp.core.presentation.SurfaceVariantSoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.TextPrimaryDark
import com.turkoglu.ezanvaktiapp.core.presentation.TextPrimaryLight
import com.turkoglu.ezanvaktiapp.core.presentation.TextPrimarySoftGray
import com.turkoglu.ezanvaktiapp.core.presentation.TextSecondaryDark
import com.turkoglu.ezanvaktiapp.core.presentation.TextSecondaryLight
import com.turkoglu.ezanvaktiapp.core.presentation.TextSecondarySoftGray
import com.turkoglu.ezanvaktiapp.domain.model.ThemeMode

val LocalReadingBackground = staticCompositionLocalOf { ReadingPaperLight }

private val LightColors = lightColorScheme(
    primary = PrimaryEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6ECE4),
    onPrimaryContainer = PrimaryEmerald,
    secondary = AccentGold,
    onSecondary = Color(0xFF241B00),
    secondaryContainer = Color(0xFFF7ECC9),
    onSecondaryContainer = Color(0xFF3A2D00),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFECF2EF),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

private val SoftGrayColors = lightColorScheme(
    primary = PrimaryEmeraldSoftGray,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCADCD5),
    onPrimaryContainer = Color(0xFF0C3D2D),
    secondary = AccentGoldSoftGray,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6DEC5),
    onSecondaryContainer = Color(0xFF3A2E06),
    background = BackgroundSoftGray,
    onBackground = TextPrimarySoftGray,
    surface = SurfaceSoftGray,
    onSurface = TextPrimarySoftGray,
    surfaceVariant = SurfaceVariantSoftGray,
    onSurfaceVariant = TextSecondarySoftGray,
    outline = BorderSoftGray
)

private val DarkColors = darkColorScheme(
    primary = PrimaryEmeraldDarkAccent,
    onPrimary = Color(0xFF042217),
    primaryContainer = Color(0xFF15382C),
    onPrimaryContainer = Color(0xFFC6F3E0),
    secondary = AccentGoldDark,
    onSecondary = Color(0xFF241B00),
    secondaryContainer = Color(0xFF332B14),
    onSecondaryContainer = Color(0xFFF6E3A1),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)

@Composable
fun EzanVaktiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val resolvedMode = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.DARK else ThemeMode.LIGHT
        else -> themeMode
    }

    val colorScheme = when (resolvedMode) {
        ThemeMode.DARK -> DarkColors
        ThemeMode.SOFT_GRAY -> SoftGrayColors
        else -> LightColors
    }

    val readingBg = when (resolvedMode) {
        ThemeMode.DARK -> ReadingPaperDark
        ThemeMode.SOFT_GRAY -> ReadingPaperSoftGray
        else -> ReadingPaperLight
    }

    CompositionLocalProvider(LocalReadingBackground provides readingBg) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
