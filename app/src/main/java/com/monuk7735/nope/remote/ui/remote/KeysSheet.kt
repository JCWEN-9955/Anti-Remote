package com.monuk7735.nope.remote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.infrared.IrCodeSet
import com.monuk7735.nope.remote.infrared.PanasonicIrCodes
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.HdmiSwitchMode
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.TvBrandPreset
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ChoiceRow
import com.monuk7735.nope.remote.ui.components.KeySurface
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PlayPauseIcon
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.StableText
import com.monuk7735.nope.remote.ui.components.SwitchRow
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.RemoteViewModel
import com.monuk7735.nope.remote.viewmodels.deviceName

private enum class KeysTab { BOX, TV, TESTER }

/** Keys that are needed less often, for either device, and a tester for infrared codes. */
@Composable
fun KeysSheet(viewModel: RemoteViewModel, onOpenLibrary: () -> Unit, onDismiss: () -> Unit) {
    val role by viewModel.role.collectAsStateWithLifecycle()
    var tab by rememberSaveable {
        mutableStateOf(if (role == DeviceRole.BOX) KeysTab.BOX else KeysTab.TV)
    }
    AppSheet(Str.moreKeys(), onDismiss, fillsHeight = true) {
        SegmentedChoice(
            options = listOf(
                KeysTab.BOX to Str.box(),
                KeysTab.TV to Str.tv(),
                KeysTab.TESTER to Str.irTester(),
            ),
            selected = tab,
            onSelect = { tab = it },
        )
        when (tab) {
            KeysTab.BOX -> DeviceKeys(viewModel, DeviceRole.BOX, onDismiss)
            KeysTab.TV -> DeviceKeys(viewModel, DeviceRole.TV, onDismiss)
            KeysTab.TESTER -> IrTester(viewModel)
        }
        SettingsCard {
            NavigationRow(
                Str.library(),
                onOpenLibrary,
                detail = Str.libraryDetail(),
                icon = Icons.Rounded.SettingsRemote,
            )
        }
    }
}

@Composable
private fun DeviceKeys(viewModel: RemoteViewModel, device: DeviceRole, onDismiss: () -> Unit) {
    // Sheets sit on a raised surface, so their keys need a stronger one.
    val press: (RemoteKey) -> Unit = { viewModel.pressOn(device, it) }

    BoxWithConstraints {
        if (maxWidth > 520.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                KeyGroup(Modifier.weight(1f)) { NumberKeys(press) }
                KeyGroup(Modifier.weight(1f)) {
                    FunctionKeys(press)
                    if (device == DeviceRole.TV) TvKeys(press) else BoxKeys(viewModel, onDismiss)
                }
            }
        } else {
            // Keys only one of them has come last, so the numbers are in the same place for both.
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                KeyGroup { FunctionKeys(press) }
                KeyGroup { NumberKeys(press) }
                KeyGroup {
                    if (device == DeviceRole.TV) TvKeys(press) else BoxKeys(viewModel, onDismiss)
                }
            }
        }
    }
}

@Composable
private fun KeyGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp), content = content)

@Composable
private fun NumberKeys(press: (RemoteKey) -> Unit) {
    for (row in NUMBER_PAD) KeyRow { for (key in row) SheetKey(key, press) }
}

@Composable
private fun FunctionKeys(press: (RemoteKey) -> Unit) {
    KeyRow {
        SheetIconKey(Str.power(), { press(RemoteKey.POWER) }, isDestructive = true) {
            Icon(Icons.Rounded.PowerSettingsNew, null)
        }
        SheetIconKey(Str.rewind(), { press(RemoteKey.REWIND) }) {
            Icon(Icons.Rounded.FastRewind, null)
        }
        SheetIconKey(Str.playPause(), {
            press(RemoteKey.PLAY_PAUSE)
        }) { Icon(PlayPauseIcon, null, Modifier.size(28.dp)) }
        SheetIconKey(Str.fastForward(), { press(RemoteKey.FAST_FORWARD) }) {
            Icon(Icons.Rounded.FastForward, null)
        }
    }

    KeyRow {
        ColorKey(RemoteKey.RED, Color(0xFFD5392F), Color.White, press)
        ColorKey(RemoteKey.GREEN, Color(0xFF2E8B45), Color.White, press)
        ColorKey(RemoteKey.YELLOW, Color(0xFFF2B705), Color.Black, press)
        ColorKey(RemoteKey.BLUE, Color(0xFF2F6FDB), Color.White, press)
    }

    KeyRow {
        for (key in listOf(RemoteKey.INFO, RemoteKey.GUIDE, RemoteKey.TOOLS, RemoteKey.SLEEP)) {
            SheetKey(key, press)
        }
    }
}

@Composable
private fun BoxKeys(viewModel: RemoteViewModel, onDismiss: () -> Unit) = KeyRow {
    val shape = RoundedCornerShape(18.dp)
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    KeySurface(
        Str.wakeUpBox(),
        onPress = { isRepeat -> if (!isRepeat) viewModel.wakeUpBox() },
        shape = shape,
        color = color,
        modifier = Modifier.weight(1f),
    ) { IconLabel(Icons.Rounded.WbSunny, Str.wakeUpBox()) }
    KeySurface(
        Str.search(),
        onPress = { isRepeat ->
            if (!isRepeat) {
                onDismiss()
                viewModel.openSearch(DeviceRole.BOX)
            }
        },
        shape = shape,
        color = color,
        modifier = Modifier.weight(1f),
    ) { IconLabel(Icons.Rounded.Search, Str.search()) }
}

@Composable
private fun TvKeys(press: (RemoteKey) -> Unit) {
    KeyRow { for (key in AppShortcutPresets.HDMI_INPUTS) SheetKey(key, press) }
    KeyRow {
        for (key in listOf(
            RemoteKey.TV_YOUTUBE,
            RemoteKey.TV_NETFLIX,
            RemoteKey.DIGITAL_TV,
            RemoteKey.APPS,
        )) {
            SheetKey(key, press)
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) = Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth().height(if (isShortScreen()) 48.dp else 54.dp),
    content = content,
)

@Composable
private fun RowScope.SheetKey(key: RemoteKey, onPress: (RemoteKey) -> Unit) {
    val label = RemoteI18n.keyLabel(key)()
    val isDigit = key in RemoteKey.DIGITS
    KeySurface(
        label,
        onPress = { isRepeat -> if (!isRepeat) onPress(key) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.weight(1f),
    ) {
        Text(
            label,
            style = if (isDigit) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.labelLarge
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun RowScope.SheetIconKey(
    label: String,
    onPress: () -> Unit,
    isDestructive: Boolean = false,
    icon: @Composable () -> Unit,
) = KeySurface(
    label,
    onPress = { isRepeat -> if (!isRepeat) onPress() },
    shape = RoundedCornerShape(18.dp),
    color = if (isDestructive) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    },
    contentColor = if (isDestructive) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    },
    modifier = Modifier.weight(1f),
    content = icon,
)

@Composable
private fun RowScope.ColorKey(
    key: RemoteKey,
    color: Color,
    contentColor: Color,
    onPress: (RemoteKey) -> Unit,
) {
    val label = RemoteI18n.keyLabel(key)()
    KeySurface(
        label,
        onPress = { isRepeat -> if (!isRepeat) onPress(key) },
        shape = RoundedCornerShape(18.dp),
        color = color,
        contentColor = contentColor,
        modifier = Modifier.weight(1f),
    ) { Text(label, style = MaterialTheme.typography.labelLarge) }
}

private class TestCode(val label: String, val spec: String, val pattern: IRPattern) {
    val name: String get() = "$label ($spec)"
}

@Composable
private fun rememberTestCodes(settings: IntegratedRemoteSettings): List<TestCode> {
    val lang = LocalAppLang.current
    return remember(settings.tvBrand, lang) {
        fun nameOf(id: String, fallback: String) =
            RemoteKey.fromId(id)?.let { RemoteI18n.keyLabel(it).of(lang) } ?: fallback

        val codes = settings.tvBrand.irCodes
        when {
            // Includes alternative codes that only some Panasonic models understand.
            settings.tvBrand == TvBrandPreset.PANASONIC -> PanasonicIrCodes.TESTER_CODES.map {
                TestCode(nameOf(it.id, it.label), it.specText(), it.toPattern())
            }
            codes is IrCodeSet -> RemoteKey.entries.flatMap { key ->
                codes.commandsFor(key).map {
                    TestCode(RemoteI18n.keyLabel(key).of(lang), it.spec(), it.toPattern())
                }
            }
            else -> emptyList()
        }
    }
}

@Composable
private fun IrTester(viewModel: RemoteViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val codes = rememberTestCodes(settings)
    var lastSent by remember { mutableStateOf<String?>(null) }

    val instruction = Str.irTesterText(settings.deviceName(DeviceRole.TV)())
    val longest = codes.maxByOrNull { it.name.length }?.name.orEmpty()
    // The list must not move under the finger when the text changes.
    StableText(
        when {
            !viewModel.hasIrEmitter -> Str.noIrEmitter()
            codes.isEmpty() -> Str.noBuiltInCodes()
            lastSent != null -> Str.sentCode(lastSent.orEmpty())
            else -> instruction
        },
        variants = listOf(instruction, Str.sentCode(longest)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (codes.isNotEmpty()) {
        SettingsCard {
            for (code in codes) {
                NavigationRow(
                    code.label,
                    detail = code.spec,
                    onClick = {
                        viewModel.transmit(code.pattern)
                        lastSent = code.name
                    },
                    trailing = {
                        Text(
                            Str.send(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
            }
        }
    }
    InputSwitchingCard(settings, viewModel::update, onTest = viewModel::testInputMacro)
}

/** Chooses how the TV is switched to the box: directly, or by stepping through its input list. */
@Composable
fun InputSwitchingCard(
    settings: IntegratedRemoteSettings,
    onUpdate: ((IntegratedRemoteSettings) -> IntegratedRemoteSettings) -> Unit,
    onTest: (() -> Unit)?,
) {
    val usesSteps = settings.hdmiSwitchMode == HdmiSwitchMode.MACRO_AV_STEPS
    SettingsCard(title = Str.inputSwitching()) {
        SwitchRow(
            Str.stepThroughInputs(),
            checked = usesSteps,
            onChange = { checked ->
                onUpdate {
                    it.copy(
                        hdmiSwitchMode = if (checked) {
                            HdmiSwitchMode.MACRO_AV_STEPS
                        } else {
                            HdmiSwitchMode.DISCRETE_HDMI1
                        },
                    )
                }
            },
            detail = Str.stepThroughInputsDetail(),
        )
        if (usesSteps) {
            StepperRow(
                Str.stepsDown(),
                "${settings.macroAvDownSteps}",
                onLess = { onUpdate { it.copy(macroAvDownSteps = stepsOf(it, -1)) } },
                onMore = { onUpdate { it.copy(macroAvDownSteps = stepsOf(it, 1)) } },
            )
            StepperRow(
                Str.stepDelay(),
                "${settings.macroStepDelayMs} ms",
                onLess = { onUpdate { it.copy(macroStepDelayMs = stepDelayOf(it, -50)) } },
                onMore = { onUpdate { it.copy(macroStepDelayMs = stepDelayOf(it, 50)) } },
            )
            if (onTest != null) {
                TextButton(onClick = onTest, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(Str.testSequence())
                }
            }
        }
        StepperRow(
            Str.launchDelay(),
            "${settings.macroLaunchDelayMs} ms",
            onLess = { onUpdate { it.copy(macroLaunchDelayMs = launchDelayOf(it, -50)) } },
            onMore = { onUpdate { it.copy(macroLaunchDelayMs = launchDelayOf(it, 50)) } },
        )
    }
}

private fun stepsOf(settings: IntegratedRemoteSettings, change: Int) =
    (settings.macroAvDownSteps + change).coerceIn(IntegratedRemotePrefs.MACRO_STEPS_RANGE)

private fun stepDelayOf(settings: IntegratedRemoteSettings, change: Long) =
    (settings.macroStepDelayMs + change).coerceIn(IntegratedRemotePrefs.MACRO_STEP_DELAY_RANGE)

private fun launchDelayOf(settings: IntegratedRemoteSettings, change: Long) =
    (settings.macroLaunchDelayMs + change).coerceIn(IntegratedRemotePrefs.MACRO_LAUNCH_DELAY_RANGE)

@Composable
fun StepperRow(title: String, value: String, onLess: () -> Unit, onMore: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        IconButton(onClick = onLess) { Icon(Icons.Rounded.Remove, Str.less(title)) }
        // As wide as the longest value, so that the buttons stay where they are.
        StableText(
            value,
            variants = listOf("0000 ms"),
            style = MaterialTheme.typography.labelLarge,
            alignment = Alignment.Center,
        )
        IconButton(onClick = onMore) { Icon(Icons.Rounded.Add, Str.more(title)) }
    }
}

@Composable
fun PowerSheet(viewModel: RemoteViewModel, onDismiss: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    AppSheet(Str.power(), onDismiss) {
        SettingsCard {
            NavigationRow(
                Str.powerOf(settings.deviceName(DeviceRole.BOX)()),
                {
                    onDismiss()
                    viewModel.pressOn(DeviceRole.BOX, RemoteKey.POWER)
                },
                icon = Icons.Rounded.SettingsInputHdmi,
                trailing = {},
            )
            NavigationRow(
                Str.powerOf(settings.deviceName(DeviceRole.TV)()),
                {
                    onDismiss()
                    viewModel.pressOn(DeviceRole.TV, RemoteKey.POWER)
                },
                icon = Icons.Rounded.Tv,
                trailing = {},
            )
        }
        QuietButton(
            Str.powerBoth(),
            {
                onDismiss()
                viewModel.powerBoth()
            },
            icon = Icons.Rounded.PowerSettingsNew,
            isDestructive = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun InputSheet(viewModel: RemoteViewModel, onDismiss: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    AppSheet(Str.chooseInput(), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            for (key in AppShortcutPresets.TV_INPUT_SOURCES) {
                ChoiceRow(
                    RemoteI18n.keyLabel(key)(),
                    isSelected = key.id == settings.selectedTvInputCodeId,
                    detail = if (key.id == settings.boxInputCodeId) {
                        settings.deviceName(DeviceRole.BOX)()
                    } else {
                        null
                    },
                    onClick = {
                        viewModel.update { it.copy(selectedTvInputCodeId = key.id) }
                        viewModel.pressOn(DeviceRole.TV, key)
                        onDismiss()
                    },
                )
            }
        }
        Spacer(Modifier.size(0.dp))
    }
}

@Composable
fun AddKeySheet(viewModel: RemoteViewModel, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AppSheet(Str.addShortcut(), onDismiss) {
        SheetTextField(name, { name = it }, Str.customName())
        SectionTitle(Str.chooseKey())
        for (row in AppShortcutPresets.TV_IR_SHORTCUT_KEYS.chunked(3)) {
            KeyRow {
                for (key in row) {
                    SheetKey(key) {
                        viewModel.addTvKeyShortcut(it, name)
                        onDismiss()
                    }
                }
            }
        }
    }
}
