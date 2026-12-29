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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Seconds of decorative animation. Read it only while drawing. */
val LocalNovaClock = compositionLocalOf<FloatState> { mutableFloatStateOf(0f) }

private const val FRAME_GAP_MS = 24L
private const val MAX_STEP_SECONDS = 0.1f

/**
 * One shared clock for all decorative motion, limited to about 30 frames per second.
 * It stops when the screen is not in front, so it costs nothing while the game runs.
 */
@Composable
fun rememberNovaClock(running: Boolean): FloatState {
    val time = remember { mutableFloatStateOf(0f) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(running, owner) {
        if (!running) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var last = withFrameNanos { it }
            while (isActive) {
                delay(FRAME_GAP_MS)
                val now = withFrameNanos { it }
                time.floatValue += ((now - last) / 1_000_000_000f).coerceIn(0f, MAX_STEP_SECONDS)
                last = now
            }
        }
    }
    return time
}
