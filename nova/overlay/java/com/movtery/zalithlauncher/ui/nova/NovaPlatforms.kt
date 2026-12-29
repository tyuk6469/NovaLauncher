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

import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.game.download.assets.platform.Platform

/** CurseForge refuses every request without an API key, so a build without one must not offer it. */
val isCurseForgeAvailable: Boolean = BuildKeys.CURSEFORGE_API.isNotBlank()

val availablePlatforms: List<Platform> =
    Platform.entries.filter { it != Platform.CURSEFORGE || isCurseForgeAvailable }
