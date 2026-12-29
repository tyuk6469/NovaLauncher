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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.utils.animation.isSwapAnimateClosed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val SPLASH_MS = 1700
private const val SPLASH_CALM_MS = 500

private class Spark(val angle: Float, val distance: Float, val radius: Float, val delay: Float)

private val sparks: List<Spark> = Random(2026).let { random ->
    List(44) {
        Spark(
            angle = random.nextFloat() * 2f * PI.toFloat(),
            distance = 0.35f + random.nextFloat() * 0.75f,
            radius = 0.8f + random.nextFloat() * 2f,
            delay = random.nextFloat() * 0.18f
        )
    }
}

/** Progress of one part of the animation inside the whole 0..1 timeline. */
private fun part(progress: Float, from: Float, to: Float): Float =
    FastOutSlowInEasing.transform(((progress - from) / (to - from)).coerceIn(0f, 1f))

/** Start animation. A tap skips it. With page animations turned off it is a short still picture. */
@Composable
fun NovaSplash(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val finish by rememberUpdatedState(onFinished)
    val calm = remember { isSwapAnimateClosed() }
    val progress = remember { Animatable(if (calm) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (calm) kotlinx.coroutines.delay(SPLASH_CALM_MS.toLong())
        else progress.animateTo(1f, tween(SPLASH_MS, easing = LinearEasing))
        finish()
    }
    NovaSplashFrame(
        progress = { progress.value },
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { finish() }
        )
    )
}

@Composable
fun NovaSplashFrame(progress: () -> Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val center = Offset(size.width / 2f, size.height * 0.42f)
                val reach = size.minDimension
                val base = Brush.radialGradient(
                    listOf(Color(0xFF34187A), Color(0xFF24115A), Color(0xFF180C3A), Color(0xFF110926), Color(0xFF0D0718)),
                    center = center,
                    radius = size.maxDimension * 0.62f
                )
                val glow = Brush.radialGradient(
                    softFade(Color(0xFF9A55FF), 0.75f),
                    center = center,
                    radius = reach * 0.62f
                )
                val ring = Brush.sweepGradient(
                    listOf(Color.Transparent, Color(0xFFFF9DE6), Color(0xFFB89CFF), Color.Transparent, Color(0xFF7FC4FF), Color.Transparent),
                    center = center
                )
                val stroke = Stroke(2.dp.toPx())
                val unit = 1.dp.toPx()
                onDrawBehind {
                    val p = progress()
                    drawRect(Color(0xFF0D0718))
                    drawRect(base, alpha = part(p, 0f, 0.35f))
                    drawRect(glow, alpha = part(p, 0.02f, 0.40f) * (1f - 0.25f * part(p, 0.6f, 1f)))
                    val rings = part(p, 0.06f, 0.70f)
                    rotate(p * 150f, center) {
                        drawCircle(ring, reach * (0.16f + 0.14f * rings), center, alpha = rings, style = stroke)
                    }
                    rotate(-p * 110f, center) {
                        drawCircle(ring, reach * (0.16f + 0.24f * rings), center, alpha = rings * 0.6f, style = stroke)
                    }
                    for (spark in sparks) {
                        val s = part(p, 0.04f + spark.delay, 0.62f + spark.delay)
                        if (s <= 0f) continue
                        val far = reach * spark.distance * s
                        drawCircle(
                            color = Color(0xFFE9DDFF),
                            radius = spark.radius * unit,
                            center = Offset(center.x + cos(spark.angle) * far, center.y + sin(spark.angle) * far),
                            alpha = (0.95f - 0.6f * s)
                        )
                    }
                }
            }
    ) {
        Image(
            modifier = Modifier
                .align(androidx.compose.ui.BiasAlignment(0f, -0.23f))
                .size(116.dp)
                .graphicsLayer {
                    val show = part(progress(), 0f, 0.42f)
                    scaleX = 0.55f + 0.45f * show
                    scaleY = 0.55f + 0.45f * show
                    alpha = show
                }
                .clip(RoundedCornerShape(30.dp))
                .scale(1.1f),
            painter = painterResource(R.drawable.nova_icon),
            contentDescription = null
        )
        Column(
            modifier = Modifier
                .align(androidx.compose.ui.BiasAlignment(0f, 0.72f))
                .graphicsLayer {
                    val show = part(progress(), 0.30f, 0.68f)
                    alpha = show
                    translationY = (1f - show) * 22.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = BuildKeys.LAUNCHER_NAME,
                style = MaterialTheme.typography.headlineMedium.copy(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFC9B4FF), Color(0xFFFF9DE6))),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.nova_unofficial_full),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBBFE2)
            )
        }
    }
}
