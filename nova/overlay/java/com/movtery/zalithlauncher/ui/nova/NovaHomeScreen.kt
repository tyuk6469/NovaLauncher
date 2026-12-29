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

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.state.rememberCardGridState
import com.movtery.guide.GuideSide
import com.movtery.guide.guideNode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.filemanager.FileManagerLauncher
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.launch.executeJarWithUri
import com.movtery.zalithlauncher.game.multirt.RuntimesManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.FirstLoginMenu
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.HomeGrid
import com.movtery.zalithlauncher.ui.screens.content.home.server.LocalServerCardQuickPlay
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardVersionSettings
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.utils.animation.swapAnimateDpAsState
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import java.io.File

/** One shortcut of the home screen. Every shortcut opens a real launcher function. */
data class NovaTile(val icon: Int, val title: Int, val onClick: () -> Unit)

@Composable
fun NovaHomeScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    LaunchedEffect(Unit) { startGuideOnce(GuideKeys.Main) }

    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
        val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val versions by VersionsManager.versions.collectAsStateWithLifecycle()
        val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

        val versionCards by VersionCardManager.cards.collectAsStateWithLifecycle()
        val serverCards by ServerCardManager.cards.collectAsStateWithLifecycle()
        val hasPinned = versionCards.isNotEmpty() || serverCards.isNotEmpty()

        NovaHomeContent(
            isVisible = isVisible,
            pinned = if (!hasPinned) null else {
                {
                    CompositionLocalProvider(
                        LocalHomeCardLauncher provides { onLaunchGame(it) },
                        LocalHomeCardVersionSettings provides navigateToVersions,
                        LocalServerCardQuickPlay provides onQuickPlayServer
                    ) {
                        HomeGrid(state = rememberCardGridState(), isVisible = isVisible)
                    }
                }
            },
            account = account,
            version = version,
            versions = versions,
            isRefreshing = isRefreshing,
            tiles = rememberNovaTiles(backStackViewModel),
            onAccount = {
                backStackViewModel.mainScreen.navigateTo(
                    NormalNavKey.AccountManager(FirstLoginMenu.NONE)
                )
            },
            onManageVersions = {
                backStackViewModel.mainScreen.removeAndNavigateTo(
                    remove = NestedNavKey.VersionSettings::class,
                    screenKey = NormalNavKey.VersionsManager
                )
            },
            onInstallGame = { backStackViewModel.navigateToDownload() },
            onVersionSettings = navigateToVersions,
            onSelectVersion = { VersionsManager.saveVersion(it) },
            onLaunch = onLaunchGame
        )
    }
}

@Composable
private fun rememberNovaTiles(viewModel: ScreenBackStackViewModel): List<NovaTile> {
    val context = LocalContext.current
    val jarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val activity = context as? Activity
        if (uri != null && activity != null) {
            if (RuntimesManager.getExactJreName(8) == null) {
                Toast.makeText(context, R.string.multirt_no_java_8, Toast.LENGTH_LONG).show()
            } else {
                val jreName = AllSettings.javaRuntime
                    .takeIf { AllSettings.autoPickJavaRuntime.getValue() }?.getValue()
                executeJarWithUri(activity, uri, jreName)
            }
        }
    }

    return remember(viewModel, context, jarPicker) {
        fun download(screen: TitledNavKey): () -> Unit = { viewModel.navigateToDownload(screen) }
        fun settings(page: NormalNavKey.Settings): () -> Unit = {
            viewModel.settingsScreen.clearWith(page)
            viewModel.mainScreen.removeAndNavigateTo(
                removes = viewModel.clearBeforeNavKeys,
                screenKey = viewModel.settingsScreen
            )
        }
        listOfNotNull(
            NovaTile(R.drawable.ic_extension_outlined, R.string.nova_tile_mods, download(viewModel.downloadModScreen)),
            NovaTile(R.drawable.ic_package_2_outlined, R.string.nova_tile_modpacks, download(viewModel.downloadModPackScreen)),
            NovaTile(R.drawable.ic_format_paint_outlined, R.string.nova_tile_textures, download(viewModel.downloadResourcePackScreen)),
            NovaTile(R.drawable.ic_lightbulb, R.string.nova_tile_shaders, download(viewModel.downloadShadersScreen)),
            // Maps exist only on CurseForge
            NovaTile(R.drawable.ic_public, R.string.nova_tile_maps, download(viewModel.downloadSavesScreen))
                .takeIf { isCurseForgeAvailable },
            NovaTile(R.drawable.ic_videogame_asset_outlined, R.string.nova_tile_controls, settings(NormalNavKey.Settings.ControlManager)),
            NovaTile(R.drawable.ic_folder_outlined, R.string.nova_tile_folder) {
                FileManagerLauncher.launch(
                    context = context,
                    rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath,
                    logsDir = PathManager.DIR_LAUNCHER_LOGS.absolutePath
                )
            },
            NovaTile(R.drawable.ic_java, R.string.nova_tile_jar) { jarPicker.launch(arrayOf("*/*")) },
            NovaTile(R.drawable.ic_share_filled, R.string.nova_tile_logs) {
                TaskSystem.submitTask(
                    Task.runTask(
                        id = "ZIP_LOGS",
                        task = { task ->
                            task.updateProgress(-1f)
                            val logsFile = File(PathManager.DIR_CACHE, "logs.zip")
                            Logger.pack(logsFile)
                            task.updateProgress(1f)
                            shareFile(context = context, file = logsFile)
                        },
                        onError = { e -> Logger.error("NovaHome", "Failed to package log files.", e) }
                    )
                )
            },
            NovaTile(R.drawable.ic_info_outlined, R.string.nova_tile_about, settings(NormalNavKey.Settings.AboutInfo)),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovaHomeContent(
    isVisible: Boolean,
    account: Account?,
    version: Version?,
    versions: List<Version>,
    isRefreshing: Boolean,
    tiles: List<NovaTile>,
    onAccount: () -> Unit,
    onManageVersions: () -> Unit,
    onInstallGame: () -> Unit,
    onVersionSettings: (Version) -> Unit,
    onSelectVersion: (Version) -> Unit,
    onLaunch: (Version?) -> Unit,
    pinned: (@Composable () -> Unit)? = null,
) {
    val leftShift by swapAnimateDpAsState(targetValue = (-40).dp, swapIn = isVisible, isHorizontal = true)
    val rightShift by swapAnimateDpAsState(targetValue = 40.dp, swapIn = isVisible, isHorizontal = true)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
    ) {
        val roomy = maxHeight >= 460.dp
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.7f)
                    .fillMaxHeight()
                    .offset { IntOffset(leftShift.roundToPx(), 0) },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NovaHero(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    version = version,
                    isRefreshing = isRefreshing,
                    onManageVersions = onManageVersions,
                    onInstallGame = onInstallGame,
                    onVersionSettings = onVersionSettings,
                    onLaunch = { onLaunch(null) }
                )
                val guide = Modifier.guideNode(key = GuideKeys.Main.Step.CardTip, preferSide = GuideSide.Above)
                if (roomy) {
                    FlowRow(
                        modifier = guide.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        maxItemsInEachRow = 5
                    ) {
                        tiles.forEach { NovaTileCard(it, Modifier.weight(1f)) }
                    }
                } else {
                    Row(
                        modifier = guide
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        tiles.forEach { NovaTileCard(it, Modifier.width(86.dp)) }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .offset { IntOffset(rightShift.roundToPx(), 0) },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NovaAccountCard(account = account, onClick = onAccount)
                NovaVersionsCard(
                    modifier = Modifier.weight(1f),
                    pinned = pinned,
                    current = version,
                    versions = versions,
                    onManageVersions = onManageVersions,
                    onSelect = onSelectVersion,
                    onLaunch = { onLaunch(it) }
                )
            }
        }
    }
}

@Composable
private fun NovaHero(
    version: Version?,
    isRefreshing: Boolean,
    onManageVersions: () -> Unit,
    onInstallGame: () -> Unit,
    onVersionSettings: (Version) -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalNovaAccent.current
    val clock = LocalNovaClock.current
    val shape = MaterialTheme.shapes.extraLarge
    val onHero = Color.White

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val base = Brush.linearGradient(
                    0f to lerp(accent.start, Color.Black, 0.48f),
                    0.6f to lerp(lerp(accent.start, accent.end, 0.45f), Color.Black, 0.50f),
                    1f to lerp(accent.start, Color.Black, 0.74f),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                val center = Offset(size.width * 0.86f, size.height * 0.30f)
                val radius = size.height * 0.62f
                val glow = Brush.radialGradient(
                    softFade(lerp(accent.end, Color.White, 0.25f), 0.55f),
                    center = center,
                    radius = radius * 1.5f
                )
                val ring = Brush.sweepGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent, Color.White.copy(alpha = 0.20f), Color.Transparent),
                    center = center
                )
                val stroke = Stroke(1.6.dp.toPx())
                onDrawBehind {
                    drawRect(base)
                    drawRect(glow)
                    val t = clock.floatValue
                    rotate(t * 9f, center) { drawCircle(ring, radius * 0.72f, center, style = stroke) }
                    rotate(-t * 6f, center) { drawCircle(ring, radius, center, style = stroke) }
                }
            }
            .border(rememberNovaEdge(1.3f), shape)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .guideNode(key = GuideKeys.Main.Step.VersionList, preferSide = GuideSide.Below)
                        .clip(MaterialTheme.shapes.large)
                        .clickable(role = Role.Button, onClick = onManageVersions)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        VersionIconImage(version = version, modifier = Modifier.size(42.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.nova_selected_version),
                            style = MaterialTheme.typography.labelMedium,
                            color = onHero.copy(alpha = 0.78f)
                        )
                        Text(
                            modifier = Modifier.basicMarquee(),
                            text = when {
                                isRefreshing -> stringResource(R.string.nova_loading_versions)
                                version == null -> stringResource(R.string.versions_manage_no_versions)
                                else -> version.getVersionName()
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = onHero,
                            maxLines = 1
                        )
                        if (version != null) {
                            Text(
                                text = novaVersionDetails(version),
                                style = MaterialTheme.typography.bodyMedium,
                                color = onHero.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (version != null && !isRefreshing && version.isValid()) {
                    IconButton(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f)),
                        onClick = { onVersionSettings(version) }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings_filled),
                            contentDescription = stringResource(R.string.versions_manage_settings),
                            tint = onHero
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            if (version == null && !isRefreshing) {
                NovaPlayButton(
                    text = stringResource(R.string.nova_install_game),
                    icon = R.drawable.ic_download_2_filled,
                    onClick = onInstallGame
                )
            } else {
                NovaPlayButton(
                    text = stringResource(R.string.nova_play),
                    icon = R.drawable.ic_play_arrow_filled,
                    onClick = onLaunch
                )
            }
        }
    }
}

@Composable
private fun NovaPlayButton(text: String, icon: Int, onClick: () -> Unit) {
    val clock = LocalNovaClock.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "NovaPlayScale"
    )
    val accent = LocalNovaAccent.current
    val shape = RoundedCornerShape(20.dp)
    // White label needs a deep enough gradient in every colour theme.
    val start = lerp(accent.start, Color.Black, if (accent.onAccent == Color.White) 0f else 0.45f)
    val end = lerp(accent.end, Color.Black, if (accent.onAccent == Color.White) 0f else 0.45f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .drawWithCache {
                val base = Brush.horizontalGradient(listOf(start, end))
                val band = size.width * 0.22f
                val shine = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(band, size.height * 0.5f)
                )
                onDrawBehind {
                    drawRect(base)
                    val phase = (clock.floatValue % 4f) / 1.1f
                    if (phase < 1f) {
                        val x = -band + (size.width + band * 2) * phase
                        drawContext.transform.translate(x, 0f)
                        drawRect(shine, size = size.copy(width = band))
                        drawContext.transform.translate(-x, 0f)
                    }
                }
            }
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(30.dp),
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.White
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun NovaTileCard(tile: NovaTile, modifier: Modifier = Modifier) {
    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        onClick = tile.onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(tile.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = stringResource(tile.title),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NovaAccountCard(account: Account?, onClick: () -> Unit) {
    BackgroundCard(
        modifier = Modifier
            .fillMaxWidth()
            .guideNode(key = GuideKeys.Main.Step.Account, preferSide = GuideSide.Below),
        shape = MaterialTheme.shapes.extraLarge,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LocalNovaAccent.current.brush),
                contentAlignment = Alignment.Center
            ) {
                if (account != null) {
                    PlayerFace(account = account, avatarSize = 34.dp)
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = LocalNovaAccent.current.onAccent
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    modifier = Modifier.basicMarquee(),
                    text = account?.username ?: stringResource(R.string.account_add_new_account),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = account?.let { getAccountTypeName(it) } ?: stringResource(R.string.nova_account_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_rounded),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NovaVersionsCard(
    current: Version?,
    versions: List<Version>,
    onManageVersions: () -> Unit,
    onSelect: (Version) -> Unit,
    onLaunch: (Version) -> Unit,
    modifier: Modifier = Modifier,
    pinned: (@Composable () -> Unit)? = null
) {
    var pinnedTab by rememberSaveable { mutableStateOf(false) }
    val showPinned = pinnedTab && pinned != null
    BackgroundCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NovaCardTab(
                    text = stringResource(R.string.nova_my_versions),
                    selected = !showPinned,
                    onClick = { pinnedTab = false }
                )
                if (pinned != null) {
                    NovaCardTab(
                        text = stringResource(R.string.nova_pinned),
                        selected = showPinned,
                        onClick = { pinnedTab = true }
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(modifier = Modifier.size(40.dp), onClick = onManageVersions) {
                    Icon(
                        painter = painterResource(R.drawable.ic_list_alt_check_outlined),
                        contentDescription = stringResource(R.string.nova_all_versions),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (showPinned) {
                Box(modifier = Modifier.weight(1f)) { pinned?.invoke() }
            } else if (versions.isEmpty()) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    text = stringResource(R.string.nova_versions_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(versions) { item ->
                        NovaVersionRow(
                            version = item,
                            selected = item == current,
                            onSelect = { if (item != current) onSelect(item) },
                            onLaunch = { onLaunch(item) }
                        )
                    }
                    item { Spacer(Modifier.height(6.dp)) }
                }
            }
        }
    }
}

@Composable
private fun NovaCardTab(text: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Text(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = if (selected) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.7f),
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1
    )
}

@Composable
private fun NovaVersionRow(
    version: Version,
    selected: Boolean,
    onSelect: () -> Unit,
    onLaunch: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val selectedBrush = remember(scheme) {
        Brush.horizontalGradient(listOf(scheme.primary.copy(alpha = 0.26f), scheme.tertiary.copy(alpha = 0.12f)))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (selected) Modifier.background(selectedBrush) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VersionIconImage(version = version, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = version.getVersionName(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = novaVersionDetails(version),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onLaunch) {
            Icon(
                painter = painterResource(R.drawable.ic_play_arrow_filled),
                contentDescription = stringResource(R.string.main_launch_game),
                tint = scheme.primary
            )
        }
    }
}

@Composable
private fun novaVersionDetails(version: Version): String {
    val info = remember(version) { version.getVersionInfo() }
    val invalid = stringResource(R.string.versions_manage_invalid)
    val vanilla = stringResource(R.string.nova_vanilla)
    return remember(version, info, invalid, vanilla) {
        if (info == null || !version.isValid()) invalid
        else buildString {
            append(info.minecraftVersion)
            append("  ·  ")
            val loaders = info.loaderInfos.joinToString { "${it.loader.displayName} ${it.version}" }
            append(loaders.ifEmpty { vanilla })
        }
    }
}
