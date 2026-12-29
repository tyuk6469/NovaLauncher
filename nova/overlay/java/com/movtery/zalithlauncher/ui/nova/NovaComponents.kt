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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

/*
 * Drop-in replacements for the Material components with the same names and parameters.
 * scripts/apply-nova-branding.py redirects the imports, so every existing screen gets
 * the Nova look while its behaviour stays exactly as upstream wrote it.
 */

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    @Suppress("UNUSED_PARAMETER") elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val accent = LocalNovaAccent.current
    val isAccent = colors.containerColor == MaterialTheme.colorScheme.primary
    val brush = remember(colors, enabled, accent, isAccent) {
        when {
            !enabled -> novaShade(colors.disabledContainerColor)
            isAccent -> accent.brush
            else -> novaShade(colors.containerColor)
        }
    }
    NovaButtonBody(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        brush = brush,
        contentColor = when {
            !enabled -> colors.disabledContentColor
            isAccent -> accent.onAccent
            else -> colors.contentColor
        },
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    @Suppress("UNUSED_PARAMETER") elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val container = if (enabled) colors.containerColor else colors.disabledContainerColor
    NovaButtonBody(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        brush = remember(container) { novaShade(container) },
        contentColor = if (enabled) colors.contentColor else colors.disabledContentColor,
        border = border ?: rememberNovaEdge(if (enabled) 0.9f else 0.3f),
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
private fun NovaButtonBody(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    shape: Shape,
    brush: Brush,
    contentColor: Color,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    interactionSource: MutableInteractionSource?,
    content: @Composable RowScope.() -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        enabled = enabled,
        shape = shape,
        color = Color.Transparent,
        contentColor = contentColor,
        border = border,
        interactionSource = interactionSource
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.merge(MaterialTheme.typography.labelLarge)
        ) {
            Row(
                modifier = Modifier
                    .background(brush)
                    .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = ButtonDefaults.MinHeight)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border
    ) {
        SheenBox(visible = color.alpha > 0f, content = content)
    }
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        interactionSource = interactionSource
    ) {
        SheenBox(visible = color.alpha > 0f, content = content)
    }
}

@Composable
private fun SheenBox(visible: Boolean, content: @Composable () -> Unit) {
    if (!visible) {
        content()
    } else {
        Box(modifier = Modifier.novaSheen(), propagateMinConstraints = true) { content() }
    }
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    @Suppress("UNUSED_PARAMETER") tonalElevation: Dp = 0.dp,
    properties: DialogProperties = DialogProperties()
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .novaSheen()
            .border(rememberNovaEdge(1.2f), shape),
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = shape,
        containerColor = Color.Transparent,
        iconContentColor = iconContentColor,
        titleContentColor = titleContentColor,
        textContentColor = textContentColor,
        tonalElevation = 0.dp,
        properties = properties
    )
}

@Composable
fun NavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null
) {
    val accent = LocalNovaAccent.current
    val shape = MaterialTheme.shapes.large
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(260),
        label = "NovaRailSelection"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accent.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(260),
        label = "NovaRailContent"
    )
    Column(
        modifier = modifier
            .padding(horizontal = 6.dp)
            .width(84.dp)
            .clip(shape)
            .drawBehind {
                if (progress > 0f) drawRect(accent.brush, alpha = progress)
            }
            .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            icon()
            label?.let {
                Spacer(Modifier.height(4.dp))
                it()
            }
        }
    }
}

@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier
) {
    val accent = LocalNovaAccent.current
    val track = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val target = progress().let { if (it.isNaN()) 0f else it.coerceIn(0f, 1f) }
    val shown by animateFloatAsState(target, tween(220), label = "NovaProgress")
    Spacer(
        modifier = modifier
            .progressSemantics(target)
            .size(width = 240.dp, height = 6.dp)
            .drawBehind {
                val corner = CornerRadius(size.height / 2)
                drawRoundRect(track, cornerRadius = corner)
                if (shown > 0f) {
                    drawRoundRect(
                        brush = accent.horizontal,
                        size = Size((size.width * shown).coerceAtLeast(size.height), size.height),
                        cornerRadius = corner
                    )
                }
            }
    )
}

@Composable
fun LinearProgressIndicator(modifier: Modifier = Modifier) {
    val accent = LocalNovaAccent.current
    val track = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val move = rememberInfiniteTransition(label = "NovaProgressLoop").animateFloat(
        initialValue = -0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "NovaProgressMove"
    )
    Spacer(
        modifier = modifier
            .progressSemantics()
            .size(width = 240.dp, height = 6.dp)
            .clip(MaterialTheme.shapes.small)
            .drawBehind {
                val corner = CornerRadius(size.height / 2)
                drawRoundRect(track, cornerRadius = corner)
                drawRoundRect(
                    brush = accent.horizontal,
                    topLeft = Offset(size.width * move.value, 0f),
                    size = Size(size.width * 0.4f, size.height),
                    cornerRadius = corner
                )
            }
    )
}
