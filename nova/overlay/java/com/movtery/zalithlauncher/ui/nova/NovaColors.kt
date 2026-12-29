/*
 * NovaLauncher - Unofficial Modified Version of Zalith Launcher 2
 * Copyright (C) 2026 tyuk6469 and contributors
 * Based on Zalith Launcher 2, Copyright (C) 2025 MovTery and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.nova

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Links of the NovaLauncher project itself (the upstream links stay in UrlManager). */
const val URL_NOVA_PROJECT = "https://github.com/tyuk6469/NovaLauncher"

/** Ready builds; NovaLauncher has no release feed yet. */
const val URL_NOVA_BUILDS = "$URL_NOVA_PROJECT/actions/workflows/build.yml"

val novaDark = darkColorScheme(
    primary = Color(0xFFB89CFF),
    onPrimary = Color(0xFF23005C),
    primaryContainer = Color(0xFF4A2A9E),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFCDBDF0),
    onSecondary = Color(0xFF33275A),
    secondaryContainer = Color(0xFF3A2C66),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = Color(0xFFFF9DE6),
    onTertiary = Color(0xFF5C0A4C),
    tertiaryContainer = Color(0xFF702766),
    onTertiaryContainer = Color(0xFFFFD7F1),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0D0718),
    onBackground = Color(0xFFEDE6FA),
    surface = Color(0xFF120A20),
    onSurface = Color(0xFFEFE9FB),
    surfaceVariant = Color(0xFF2A1F45),
    onSurfaceVariant = Color(0xFFCBBFE2),
    outline = Color(0xFF8E80AB),
    outlineVariant = Color(0xFF463A63),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFEDE6FA),
    inverseOnSurface = Color(0xFF2A1F45),
    inversePrimary = Color(0xFF6B3FE0),
    surfaceDim = Color(0xFF0D0718),
    surfaceBright = Color(0xFF241839),
    surfaceContainerLowest = Color(0xFF090412),
    surfaceContainerLow = Color(0xFF150D25),
    surfaceContainer = Color(0xFF180F2A),
    surfaceContainerHigh = Color(0xFF22173A),
    surfaceContainerHighest = Color(0xFF2D2049),
)

val novaLight = lightColorScheme(
    primary = Color(0xFF6B3FE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF23005C),
    secondary = Color(0xFF655690),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE9DEFF),
    onSecondaryContainer = Color(0xFF21134A),
    tertiary = Color(0xFFA8348F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD7F1),
    onTertiaryContainer = Color(0xFF3B0030),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1D1828),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1D1828),
    surfaceVariant = Color(0xFFE9E0F5),
    onSurfaceVariant = Color(0xFF4A4359),
    outline = Color(0xFF7C728D),
    outlineVariant = Color(0xFFCDC3DD),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF322C3F),
    inverseOnSurface = Color(0xFFF5EEFF),
    inversePrimary = Color(0xFFB89CFF),
    surfaceDim = Color(0xFFDDD6EA),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1FF),
    surfaceContainer = Color(0xFFF1EBFC),
    surfaceContainerHigh = Color(0xFFEBE4F8),
    surfaceContainerHighest = Color(0xFFE5DDF3),
)

/**
 * Accent gradient used by buttons, progress bars and selected items.
 * Other colour themes get a gradient derived from their own colours.
 */
@Immutable
data class NovaAccent(
    val start: Color,
    val end: Color,
    val onAccent: Color,
) {
    val brush: Brush = Brush.linearGradient(listOf(start, end))
    val horizontal: Brush = Brush.horizontalGradient(listOf(start, end))
}

private val NovaBrandAccent = NovaAccent(
    start = Color(0xFF6236EE),
    end = Color(0xFFA638DE),
    onAccent = Color.White,
)

val LocalNovaAccent = staticCompositionLocalOf { NovaBrandAccent }

/** True while the animated Nova background is what lies behind the cards. */
val LocalNovaBackdrop = compositionLocalOf { false }

fun novaAccentOf(scheme: ColorScheme, isNovaTheme: Boolean): NovaAccent =
    if (isNovaTheme) NovaBrandAccent
    else NovaAccent(
        start = scheme.primary,
        end = lerp(scheme.primary, scheme.tertiary, 0.45f),
        onAccent = scheme.onPrimary,
    )

/** A gentle gradient around any solid colour. */
fun novaShade(color: Color): Brush = Brush.linearGradient(
    listOf(
        lerp(color, Color.White, if (color.luminance() > 0.5f) 0.25f else 0.10f).copy(alpha = color.alpha),
        lerp(color, Color.Black, if (color.luminance() > 0.5f) 0.05f else 0.18f).copy(alpha = color.alpha),
    )
)

/** Colour stops of a glow that fades out without a visible edge. */
fun softFade(color: Color, alpha: Float = 1f): List<Color> =
    listOf(1f, 0.86f, 0.62f, 0.38f, 0.19f, 0.07f, 0f).map { color.copy(alpha = alpha * it) }

/** Thin light catching the edge of cards and dialogs. */
@Composable
@ReadOnlyComposable
fun novaEdgeColors(strength: Float = 1f): List<Color> {
    val scheme = MaterialTheme.colorScheme
    return listOf(
        scheme.primary.copy(alpha = 0.42f * strength),
        scheme.outlineVariant.copy(alpha = 0.28f * strength),
        scheme.tertiary.copy(alpha = 0.26f * strength),
    )
}

internal fun sheenBrush(primary: Color, tertiary: Color, width: Float, height: Float): Brush =
    Brush.linearGradient(
        0f to primary.copy(alpha = 0.13f),
        0.55f to primary.copy(alpha = 0.03f),
        1f to tertiary.copy(alpha = 0.05f),
        start = Offset.Zero,
        end = Offset(width.coerceAtLeast(1f), height.coerceAtLeast(1f)),
    )
