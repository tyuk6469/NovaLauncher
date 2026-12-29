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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

/** Remembers the size of a card so that its content layer can paint a gradient over the whole card. */
@Stable
class NovaSheenState {
    var size by mutableStateOf(IntSize.Zero)
}

@Composable
fun rememberNovaSheenState(): NovaSheenState = remember { NovaSheenState() }

/** Gradient across the full card. The card clips it to its own shape. */
@Composable
fun Modifier.novaCardSheen(state: NovaSheenState): Modifier {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    return drawWithCache {
        val area: Size = state.size.toSize()
        val brush = sheenBrush(primary, tertiary, area.width, area.height)
        onDrawBehind {
            if (area.width > 0f && area.height > 0f) drawRect(brush = brush, size = area)
        }
    }
}

@Composable
fun Modifier.novaSheen(): Modifier {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    return drawWithCache {
        val brush = sheenBrush(primary, tertiary, size.width, size.height)
        onDrawBehind { drawRect(brush) }
    }
}

@Composable
fun rememberNovaEdge(strength: Float = 1f): BorderStroke {
    val colors = novaEdgeColors(strength)
    return remember(colors) { BorderStroke(1.dp, Brush.linearGradient(colors)) }
}

/** Glass panel behind the side navigation. */
@Composable
fun Modifier.novaSidePanel(shape: Shape = MaterialTheme.shapes.extraLarge): Modifier {
    val scheme = MaterialTheme.colorScheme
    val colors = listOf(
        scheme.surfaceContainerHigh.copy(alpha = 0.82f),
        scheme.surfaceContainerLow.copy(alpha = 0.66f),
    )
    val brush = remember(colors) { Brush.verticalGradient(colors) }
    return this
        .clip(shape)
        .background(brush)
        .border(rememberNovaEdge(0.8f), shape)
}
