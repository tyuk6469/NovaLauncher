#!/usr/bin/env python3
"""Apply the small, versioned NovaLauncher branding patch to the pinned upstream source."""
from pathlib import Path

# Give NovaLauncher its own application id (the Kotlin namespace stays unchanged).
gradle = Path("upstream/ZalithLauncher2/ZalithLauncher/build.gradle.kts")
gradle_text = gradle.read_text(encoding="utf-8")
new_id = 'applicationId = "io.github.tyuk6469.novalauncher"'
old_id = "applicationId = zalithPackageName" + chr(10)
old_suffix = 'applicationIdSuffix = ".v2"'
if new_id not in gradle_text:
    if gradle_text.count(old_id) != 1 or gradle_text.count(old_suffix) != 1:
        raise SystemExit("Could not locate the application id safely.")
    gradle_text = gradle_text.replace(old_id, new_id + chr(10))
    gradle_text = gradle_text.replace(old_suffix, "")
    gradle.write_text(gradle_text, encoding="utf-8")
    print("Applied NovaLauncher application id.")

# --- Nova home screen: menu list in the style of the first Zalith Launcher ---
main = Path("upstream/ZalithLauncher2/ZalithLauncher/src/main")
content = main / "java/com/movtery/zalithlauncher/ui/screens/content"

menu_kt = '''package com.movtery.zalithlauncher.ui.screens.content

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.filemanager.FileManagerLauncher
import com.movtery.zalithlauncher.game.launch.executeJarWithUri
import com.movtery.zalithlauncher.game.multirt.RuntimesManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import java.io.File

@Composable
fun NovaMainMenu(
    backStackViewModel: ScreenBackStackViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val openSettings: (NormalNavKey.Settings) -> Unit = { page ->
        backStackViewModel.settingsScreen.navigateTo(page)
        backStackViewModel.mainScreen.navigateTo(backStackViewModel.settingsScreen)
    }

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

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NovaMenuItem(R.drawable.ic_info_outlined, R.string.about_launcher_title) {
                openSettings(NormalNavKey.Settings.AboutInfo)
            }
        }
        item {
            NovaMenuItem(R.drawable.ic_videogame_asset_outlined, R.string.settings_tab_control_manage) {
                openSettings(NormalNavKey.Settings.ControlManager)
            }
        }
        item {
            NovaMenuItem(R.drawable.ic_folder_outlined, R.string.nova_open_folder) {
                FileManagerLauncher.launch(
                    context = context,
                    rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath,
                    logsDir = PathManager.DIR_LAUNCHER_LOGS.absolutePath
                )
            }
        }
        item {
            NovaMenuItem(R.drawable.ic_java, R.string.execute_jar_title) {
                jarPicker.launch(arrayOf("*/*"))
            }
        }
        item {
            NovaMenuItem(R.drawable.ic_share_filled, R.string.settings_launcher_log_share_title) {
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
                        onError = { e -> Logger.error("NovaMainMenu", "Failed to package log files.", e) }
                    )
                )
            }
        }
    }
}

@Composable
private fun NovaMenuItem(icon: Int, title: Int, onClick: () -> Unit) {
    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(icon),
                contentDescription = null
            )
            Spacer(Modifier.width(20.dp))
            Text(text = stringResource(title), style = MaterialTheme.typography.titleSmall)
        }
    }
}
'''

screen = content / "LauncherScreen.kt"
screen_text = screen.read_text(encoding="utf-8")
if "NovaMainMenu(" not in screen_text:
    start = "                ContentMenu(" + chr(10)
    end = "                    onOpenVersionSettings = navigateToVersions" + chr(10) + "                )" + chr(10)
    if screen_text.count(start) != 1 or screen_text.count(end) != 1:
        raise SystemExit("Could not locate the home screen content safely.")
    a = screen_text.index(start)
    b = screen_text.index(end) + len(end)
    call = """                NovaMainMenu(
                    backStackViewModel = backStackViewModel,
                    modifier = Modifier
                        .guideNode(
                            key = GuideKeys.Main.Step.CardTip,
                            holeRadius = 0.dp
                        )
                        .weight(ContentWeight)
                        .offset { IntOffset(x = dragState.previewShift.value.roundToInt(), y = 0) }
                )
"""
    screen.write_text(screen_text[:a] + call + screen_text[b:], encoding="utf-8")
    print("Applied NovaLauncher home screen.")
(content / "NovaMainMenu.kt").write_text(menu_kt, encoding="utf-8")

strings = list((main / "res").glob("values/strings.xml")) + list((main / "res").glob("values-ru*/strings.xml"))
for path in strings:
    xml = path.read_text(encoding="utf-8")
    if 'name="nova_open_folder"' in xml:
        continue
    label = "Открыть главную папку" if path.parent.name.startswith("values-ru") else "Open main folder"
    line = '    <string name="nova_open_folder">' + label + '</string>' + chr(10)
    path.write_text(xml.replace("</resources>", line + "</resources>"), encoding="utf-8")

source = Path("upstream/ZalithLauncher2/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/activities/MainActivity.kt")
text = source.read_text(encoding="utf-8")

marker = "// NOVALAUNCHER_UNOFFICIAL_NOTICE"
if marker in text:
    print("NovaLauncher notice patch already applied.")
    raise SystemExit(0)

anchor = "                ObserveFullScreenSetting(AllSettings.launcherFullScreen.state)" + chr(10)
if text.count(anchor) != 1:
    raise SystemExit("Expected exactly one main-screen insertion point; refusing to patch unknown upstream source.")

imports_anchor = "import androidx.activity.compose.setContent" + chr(10)
imports = [
    "import androidx.compose.material3.AlertDialog",
    "import androidx.compose.material3.Text",
    "import androidx.compose.material3.TextButton",
    "import androidx.compose.runtime.mutableStateOf",
    "import androidx.compose.runtime.remember",
    "import androidx.compose.runtime.setValue",
]
if text.count(imports_anchor) != 1:
    raise SystemExit("Could not locate Compose imports safely.")
missing_imports = [item for item in imports if item not in text]
text = text.replace(imports_anchor, imports_anchor + chr(10).join(missing_imports) + chr(10), 1)

notice = '''                // NOVALAUNCHER_UNOFFICIAL_NOTICE
                var showUnofficialNotice by remember { mutableStateOf(true) }
                if (showUnofficialNotice) {
                    AlertDialog(
                        onDismissRequest = { showUnofficialNotice = false },
                        title = { Text("NovaLauncher") },
                        text = {
                            Text(
                                "Unofficial Modified Version. NovaLauncher is an independent " +
                                    "community modification and is not an official upstream release."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { showUnofficialNotice = false }) {
                                Text("Continue")
                            }
                        }
                    )
                }

'''
text = text.replace(anchor, anchor + notice, 1)
source.write_text(text, encoding="utf-8")
print(f"Applied NovaLauncher startup notice to {source}.")
