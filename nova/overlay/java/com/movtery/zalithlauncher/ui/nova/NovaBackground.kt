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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val radius: Float, val phase: Float, val speed: Float)

private val stars: List<Star> = Random(6469).let { random ->
    List(46) {
        Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = 0.6f + random.nextFloat() * 1.3f,
            phase = random.nextFloat() * 6.28f,
            speed = 0.5f + random.nextFloat() * 1.1f
        )
    }
}

/**
 * Animated Nova background: slow nebula glows, two light ribbons and stars.
 * Gradients are built once per size; every frame only moves them.
 */
@Composable
fun NovaBackground(time: FloatState, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val accent = LocalNovaAccent.current
    val dark = scheme.surfaceContainer.luminance() < 0.5f

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val base = Brush.linearGradient(
                    0f to lerp(scheme.surfaceContainerLowest, accent.start, if (dark) 0.10f else 0.06f),
                    0.5f to lerp(scheme.surfaceContainer, accent.start, if (dark) 0.16f else 0.08f),
                    1f to lerp(scheme.surfaceContainerLowest, accent.end, if (dark) 0.07f else 0.05f),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
                val glowAlpha = if (dark) 0.34f else 0.16f
                fun glow(color: Color, radius: Float, alpha: Float) = Brush.radialGradient(
                    colors = softFade(color, alpha),
                    center = Offset.Zero,
                    radius = radius
                )
                val r1 = w * 0.46f
                val r2 = w * 0.38f
                val r3 = w * 0.30f
                val glow1 = glow(accent.start, r1, glowAlpha)
                val glow2 = glow(accent.end, r2, glowAlpha * 0.8f)
                val glow3 = glow(lerp(accent.end, scheme.primary, 0.4f), r3, glowAlpha * 0.5f)

                val ribbon1 = Brush.horizontalGradient(
                    listOf(Color.Transparent, scheme.tertiary.copy(alpha = 0.22f), scheme.primary.copy(alpha = 0.30f), Color.Transparent)
                )
                val ribbon2 = Brush.horizontalGradient(
                    listOf(Color.Transparent, scheme.primary.copy(alpha = 0.26f), accent.end.copy(alpha = 0.22f), Color.Transparent)
                )
                val ribbonStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                val starColor = if (dark) Color(0xFFE9DDFF) else scheme.primary
                val path = Path()
                val unit = 1.dp.toPx()

                fun ribbon(t: Float, level: Float, height: Float, phase: Float) {
                    path.rewind()
                    val steps = 28
                    for (i in 0..steps) {
                        val fx = i / steps.toFloat()
                        val y = h * level +
                                sin(fx * 5.2f + t * 0.22f + phase) * h * height +
                                sin(fx * 11f - t * 0.16f + phase) * h * height * 0.3f
                        if (i == 0) path.moveTo(0f, y) else path.lineTo(w * fx, y)
                    }
                }

                onDrawBehind {
                    val t = time.floatValue
                    drawRect(base)
                    translate(w * (0.18f + 0.06f * sin(t * 0.13f)), h * (0.22f + 0.12f * cos(t * 0.11f))) {
                        drawCircle(glow1, radius = r1, center = Offset.Zero)
                    }
                    translate(w * (0.86f + 0.05f * cos(t * 0.10f)), h * (0.80f + 0.12f * sin(t * 0.14f))) {
                        drawCircle(glow2, radius = r2, center = Offset.Zero)
                    }
                    translate(w * (0.62f + 0.07f * sin(t * 0.09f + 2f)), h * (0.10f + 0.08f * cos(t * 0.12f))) {
                        drawCircle(glow3, radius = r3, center = Offset.Zero)
                    }

                    ribbon(t, level = 0.60f, height = 0.10f, phase = 0f)
                    drawPath(path, ribbon1, style = ribbonStroke)
                    ribbon(t, level = 0.66f, height = 0.12f, phase = 1.7f)
                    drawPath(path, ribbon2, style = ribbonStroke)

                    for (star in stars) {
                        val twinkle = 0.5f + 0.5f * sin(t * star.speed + star.phase)
                        drawCircle(
                            color = starColor,
                            radius = star.radius * unit,
                            center = Offset(star.x * w, star.y * h),
                            alpha = (0.12f + 0.5f * twinkle) * (if (dark) 1f else 0.35f)
                        )
                    }
                }
            }
    )
}
