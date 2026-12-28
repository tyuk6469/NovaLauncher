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
            Text(
                text = "NovaLauncher",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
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
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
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

# --- Import of control layouts made in the first Zalith Launcher ---
control = Path("upstream/ZalithLauncher2/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/control")
converter_kt = r'''package com.movtery.zalithlauncher.game.control

import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.Display
import com.movtery.zalithlauncher.context.GlobalContext
import androidx.compose.ui.graphics.Color
import com.movtery.inputmap.keycodes.ControlEventKeycode
import com.movtery.layer_controller.data.ButtonPosition
import com.movtery.layer_controller.data.ButtonShape
import com.movtery.layer_controller.data.ButtonSize
import com.movtery.layer_controller.data.ButtonStyle
import com.movtery.layer_controller.data.JoystickData
import com.movtery.layer_controller.data.NormalData
import com.movtery.layer_controller.data.TextAlignment
import com.movtery.layer_controller.data.VisibilityType
import com.movtery.layer_controller.data.lang.TranslatableString
import com.movtery.layer_controller.event.ClickEvent
import com.movtery.layer_controller.layout.ControlLayer
import com.movtery.layer_controller.layout.ControlLayout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * NovaLauncher: converts a control layout made in the first Zalith Launcher
 * (Pojav format) into the layout format used here.
 */
object NovaZl1Converter {
    private val LAYOUT_VERSION = 12

    /** Returns null when the text is not a first-generation layout. */
    fun convert(json: String): ControlLayout? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        if (!root.has("mControlDataList")) return null
        return Conversion(root).run()
    }

    private fun id(): String = UUID.randomUUID().toString().replace("-", "").take(18)

    private fun text(value: String) = TranslatableString(value, emptyList())

    private fun JSONArray?.objects(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }

    private val keyNames: Map<Int, String> by lazy {
        buildMap {
            ControlEventKeycode::class.java.fields
                .filter { it.type == String::class.java }
                .forEach { field ->
                    val name = field.get(null) as? String ?: return@forEach
                    if (!name.startsWith("GLFW_KEY_")) return@forEach
                    val code = ControlEventKeycode.getKeycodeFromEvent(name)?.toInt() ?: return@forEach
                    if (code > 0) put(code, name)
                }
        }
    }

    private class Conversion(private val root: JSONObject) {
        // The whole screen, like the first launcher used. System resources report a
        // narrower width (without the display cutout), which shifted the buttons.
        private val metrics = DisplayMetrics().also { target ->
            @Suppress("DEPRECATION")
            GlobalContext.getSystemService(DisplayManager::class.java)
                .getDisplay(Display.DEFAULT_DISPLAY)
                .getRealMetrics(target)
        }
        private val screenWidth = max(metrics.widthPixels, metrics.heightPixels).toFloat()
        private val screenHeight = min(metrics.widthPixels, metrics.heightPixels).toFloat()
        private val density = metrics.density
        private val scale = root.optDouble("scaledAt", 100.0).toFloat().takeIf { it > 0f } ?: 100f
        private val styles = mutableListOf<ButtonStyle>()

        private val mainId = id()
        private val buttons = mutableListOf<NormalData>()
        private val toggles = mutableListOf<NormalData>()
        private val drawers = mutableListOf<ControlLayer>()

        fun run(): ControlLayout {
            root.optJSONArray("mControlDataList").objects().forEach { add(it) }

            root.optJSONArray("mDrawerDataList").objects().forEachIndexed { index, drawer ->
                val parent = drawer.getJSONObject("properties")
                val layerId = id()
                val (px, py) = pixelPosition(parent)
                val stepX = widthDp(parent) * density + 2f * density
                val stepY = heightDp(parent) * density + 2f * density
                val orientation = drawer.optString("orientation", "LEFT")
                val children = drawer.optJSONArray("buttonProperties").objects().mapIndexedNotNull { i, child ->
                    val n = i + 1
                    if (orientation == "FREE") {
                        button(child)
                    } else {
                        child.put("width", parent.optDouble("width", 50.0))
                        child.put("height", parent.optDouble("height", 50.0))
                        val x = px + when (orientation) { "LEFT" -> -n * stepX; "RIGHT" -> n * stepX; else -> 0f }
                        val y = py + when (orientation) { "UP" -> -n * stepY; "DOWN" -> n * stepY; else -> 0f }
                        button(child, x to y)
                    }
                }
                drawers += layer(layerId, "Drawer ${index + 1}", children, hide = true)
                buttons += normal(parent, listOf(ClickEvent(ClickEvent.Type.SwitchLayer, layerId)), null)
            }

            val joysticks = root.optJSONArray("mJoystickDataList").objects().map { data ->
                val (x, y) = pixelPosition(data)
                val size = widthDp(data)
                JoystickData(
                    uuid = id(),
                    position = position(x, y, size, size),
                    sizeType = ButtonSize.Type.Dp,
                    sizeDp = max(size, 20f),
                    visibilityType = visibility(data),
                    canLock = data.optBoolean("forwardLock", false)
                )
            }

            val layers = buildList {
                add(layer(mainId, "Main", buttons, hide = false).copy(joystickButtons = joysticks))
                addAll(drawers)
                if (toggles.isNotEmpty()) add(layer(id(), "GUI", toggles, hide = false))
            }

            val info = root.optJSONObject("mControlInfoDataList")
            fun infoValue(key: String, fallback: String): String =
                info?.optString(key)?.takeIf { it.isNotBlank() && it != "null" } ?: fallback

            return ControlLayout(
                info = ControlLayout.Info(
                    name = text(infoValue("name", "Zalith 1")),
                    author = text(infoValue("author", "")),
                    description = text(infoValue("desc", "")),
                    versionCode = 1,
                    versionName = infoValue("version", "1.0")
                ),
                layers = layers,
                styles = styles,
                editorVersion = LAYOUT_VERSION
            )
        }

        private fun add(data: JSONObject) {
            val codes = keycodes(data)
            if (-2 in codes) {
                toggles += normal(data, listOf(ClickEvent(ClickEvent.Type.SwitchLayer, mainId)), null)
            } else {
                button(data)?.let { buttons += it }
            }
        }

        private fun button(data: JSONObject, at: Pair<Float, Float>? = null): NormalData? {
            val events = keycodes(data).mapNotNull { event(it) }
            return normal(data, events, at)
        }

        private fun keycodes(data: JSONObject): List<Int> {
            val array = data.optJSONArray("keycodes") ?: return emptyList()
            return (0 until array.length()).map { array.getInt(it) }.filter { it != 0 }
        }

        private fun event(code: Int): ClickEvent? {
            fun key(name: String) = ClickEvent(ClickEvent.Type.Key, name)
            fun launcher(name: String) = ClickEvent(ClickEvent.Type.LauncherEvent, name)
            return when (code) {
                -1 -> launcher("launcher.event.switch_ime")
                -3 -> key("GLFW_MOUSE_BUTTON_LEFT")
                -4 -> key("GLFW_MOUSE_BUTTON_RIGHT")
                -6 -> key("GLFW_MOUSE_BUTTON_MIDDLE")
                -7 -> launcher("launcher.event.scroll_up")
                -8 -> launcher("launcher.event.scroll_down")
                -9 -> launcher("launcher.event.switch_menu")
                else -> keyNames[code]?.let { key(it) }
            }
        }

        private fun normal(data: JSONObject, events: List<ClickEvent>, at: Pair<Float, Float>?): NormalData {
            val width = widthDp(data)
            val height = heightDp(data)
            val (x, y) = at ?: pixelPosition(data)
            return NormalData(
                text = text(data.optString("name")),
                uuid = id(),
                position = position(x, y, width, height),
                buttonSize = ButtonSize(
                    type = ButtonSize.Type.Dp,
                    widthDp = width,
                    heightDp = height,
                    widthPercentage = 1000,
                    heightPercentage = 1000,
                    widthReference = ButtonSize.Reference.ScreenHeight,
                    heightReference = ButtonSize.Reference.ScreenHeight
                ),
                buttonStyle = style(data, width, height),
                textAlignment = TextAlignment.Center,
                visibilityType = visibility(data),
                _clickEvents = events,
                isSwipple = data.optBoolean("isSwipeable", false),
                isPenetrable = data.optBoolean("passThruEnabled", false),
                isToggleable = data.optBoolean("isToggle", false)
            )
        }

        private fun layer(uuid: String, name: String, list: List<NormalData>, hide: Boolean) = ControlLayer(
            name = name,
            uuid = uuid,
            hide = hide,
            visibilityType = VisibilityType.ALWAYS,
            normalButtons = list
        )

        private fun widthDp(data: JSONObject) = max(data.optDouble("width", 50.0).toFloat(), 5f)

        private fun heightDp(data: JSONObject) = max(data.optDouble("height", 50.0).toFloat(), 5f)

        private fun visibility(data: JSONObject): VisibilityType {
            val game = data.optBoolean("displayInGame", true)
            val menu = data.optBoolean("displayInMenu", true)
            return when {
                game && !menu -> VisibilityType.IN_GAME
                menu && !game -> VisibilityType.IN_MENU
                else -> VisibilityType.ALWAYS
            }
        }

        private fun position(x: Float, y: Float, width: Float, height: Float): ButtonPosition {
            val freeX = max(screenWidth - width * density, 1f)
            val freeY = max(screenHeight - height * density, 1f)
            return ButtonPosition(
                (x / freeX * 10000f).roundToInt().coerceIn(0, 10000),
                (y / freeY * 10000f).roundToInt().coerceIn(0, 10000)
            )
        }

        private fun pixelPosition(data: JSONObject): Pair<Float, Float> {
            val width = widthDp(data) * density
            val height = heightDp(data) * density
            val variables = mapOf(
                "screen_width" to screenWidth,
                "screen_height" to screenHeight,
                "width" to width,
                "height" to height,
                "right" to screenWidth - width,
                "bottom" to screenHeight - height,
                "top" to 0f,
                "left" to 0f,
                "margin" to (2f * density).toInt().toFloat(),
                "preferred_scale" to scale
            )
            fun value(key: String): Float {
                var source = data.optString(key, "0")
                variables.forEach { (name, number) -> source = source.replace("\${$name}", "($number)") }
                return Expression(source, density).parse()
            }
            return value("dynamicX") to value("dynamicY")
        }

        private fun style(data: JSONObject, width: Float, height: Float): String {
            val opacity = data.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f)
            val background = Color(data.optInt("bgColor", 0x4D000000))
            val stroke = Color(data.optInt("strokeColor", -1))
            val border = data.optDouble("strokeWidth", 0.0).roundToInt().coerceIn(0, 50)
            val radius = ButtonShape(
                (data.optDouble("cornerRadius", 0.0).toFloat().coerceIn(0f, 100f) / 100f * min(width, height) / 2f)
                    .coerceAtMost(100f)
            )
            val config = ButtonStyle.StyleConfig(
                alpha = opacity,
                pressedAlpha = opacity,
                backgroundColor = background,
                pressedBackgroundColor = Color.Gray.copy(alpha = 0.7f),
                contentColor = Color.White,
                pressedContentColor = Color.White,
                borderWidth = border,
                pressedBorderWidth = border,
                fontSize = 14,
                pressedFontSize = 14,
                borderColor = stroke,
                pressedBorderColor = stroke,
                borderRadius = radius,
                pressedBorderRadius = radius
            )
            styles.firstOrNull { it.lightStyle == config }?.let { return it.uuid }
            val style = ButtonStyle(
                name = "Zalith 1 #${styles.size + 1}",
                uuid = id(),
                animateSwap = false,
                commonStyle = true,
                lightStyle = config,
                darkStyle = config
            )
            styles += style
            return style.uuid
        }
    }

    /** Small calculator for the position formulas: + - * / ( ) dp() px(). */
    private class Expression(source: String, private val density: Float) {
        private val s = source.filterNot { it.isWhitespace() }
        private var i = 0

        fun parse(): Float {
            val result = sum()
            require(i == s.length) { "Bad position formula" }
            return result
        }

        private fun sum(): Float {
            var v = product()
            while (i < s.length && (s[i] == '+' || s[i] == '-')) {
                v = if (s[i++] == '+') v + product() else v - product()
            }
            return v
        }

        private fun product(): Float {
            var v = unary()
            while (i < s.length && (s[i] == '*' || s[i] == '/')) {
                v = if (s[i++] == '*') v * unary() else v / unary()
            }
            return v
        }

        private fun unary(): Float {
            require(i < s.length) { "Bad position formula" }
            if (s[i] == '-') { i++; return -unary() }
            if (s[i] == '+') { i++; return unary() }
            if (s.startsWith("px(", i)) { i += 2; return unary() * density }
            if (s.startsWith("dp(", i)) { i += 2; return unary() / density }
            if (s[i] == '(') {
                i++
                val v = sum()
                require(i < s.length && s[i] == ')') { "Bad position formula" }
                i++
                return v
            }
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            if (i < s.length && i > start && (s[i] == 'E' || s[i] == 'e')) {
                i++
                if (i < s.length && (s[i] == '-' || s[i] == '+')) i++
                while (i < s.length && s[i].isDigit()) i++
            }
            require(i > start) { "Bad position formula" }
            return s.substring(start, i).toFloat()
        }
    }
}
'''
manager = control / "ControlManager.kt"
manager_text = manager.read_text(encoding="utf-8")
if "NovaZl1Converter" not in manager_text:
    old_line = "val layout = loadLayoutFromString(jsonString)" + chr(10)
    if manager_text.count(old_line) != 1:
        raise SystemExit("Could not locate the control import safely.")
    new_line = "val layout = NovaZl1Converter.convert(jsonString) ?: loadLayoutFromString(jsonString)" + chr(10)
    manager.write_text(manager_text.replace(old_line, new_line), encoding="utf-8")
    print("Applied first-generation control import.")
(control / "NovaZl1Converter.kt").write_text(converter_kt, encoding="utf-8")

# --- NovaLauncher app icon ---
import base64
import re
icon_dir = Path("upstream/ZalithLauncher2/ZalithLauncher/src/main/res/drawable-nodpi")
icon_dir.mkdir(parents=True, exist_ok=True)
(icon_dir / "nova_icon.webp").write_bytes(base64.b64decode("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"))
manifest = Path("upstream/ZalithLauncher2/ZalithLauncher/src/main/AndroidManifest.xml")
manifest_text = manifest.read_text(encoding="utf-8")
manifest_text, icon_count = re.subn(r'android:(icon|roundIcon)="[^"]*"', r'android:\1="@drawable/nova_icon"', manifest_text)
if icon_count == 0:
    raise SystemExit("Could not locate the app icon safely.")
manifest.write_text(manifest_text, encoding="utf-8")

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
