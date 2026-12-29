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

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R

/** Nova name plus the "Unofficial Modified Version" mark required by the upstream licence terms. */
@Composable
fun NovaBrandTitle(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val nameBrush = remember(scheme) { Brush.horizontalGradient(listOf(scheme.primary, scheme.tertiary)) }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .scale(1.1f),
            painter = painterResource(R.drawable.nova_icon),
            contentDescription = null
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = BuildKeys.LAUNCHER_NAME,
            style = MaterialTheme.typography.titleMedium.copy(brush = nameBrush, fontWeight = FontWeight.Bold),
            softWrap = false,
            maxLines = 1
        )
        Spacer(Modifier.width(10.dp))
        Text(
            modifier = Modifier
                .clip(CircleShape)
                .background(scheme.primary.copy(alpha = 0.16f))
                .padding(horizontal = 9.dp, vertical = 3.dp),
            text = stringResource(R.string.nova_unofficial),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
            softWrap = false,
            maxLines = 1
        )
    }
}
