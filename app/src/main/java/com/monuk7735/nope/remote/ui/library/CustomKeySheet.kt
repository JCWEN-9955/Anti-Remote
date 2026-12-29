package com.monuk7735.nope.remote.ui.library

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.monuk7735.nope.remote.infrared.ProtocolOption
import com.monuk7735.nope.remote.infrared.generateFrequencyPattern
import com.monuk7735.nope.remote.infrared.generateProtocolPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.remote.SheetTextField

private val COMMON_NAMES = listOf(
    "POWER", "VOL+", "VOL-", "MUTE", "CH+", "CH-", "OK", "UP", "DOWN", "LEFT", "RIGHT",
    "BACK", "HOME", "MENU", "EXIT", "INPUT", "PLAY", "PAUSE", "STOP", "REW", "FWD",
    "RED", "GREEN", "YELLOW", "BLUE", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
)

/** Accepts decimal numbers and, with a leading `0x`, hexadecimal ones. */
internal fun parseCodeNumber(input: String): Int? {
    val text = input.trim()
    val value = if (text.startsWith("0x", ignoreCase = true)) {
        text.drop(2).toIntOrNull(16)
    } else {
        text.toIntOrNull()
    }
    return value?.takeIf { it in 0..0xFFFF }
}

@Composable
fun CustomKeySheet(
    onTest: (IRPattern) -> Unit,
    onAdd: (String, IRPattern) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var isRaw by rememberSaveable { mutableStateOf(false) }
    var protocol by rememberSaveable { mutableStateOf(ProtocolOption.NEC) }
    var device by rememberSaveable { mutableStateOf("") }
    var subdevice by rememberSaveable { mutableStateOf("") }
    var function by rememberSaveable { mutableStateOf("") }
    var frequency by rememberSaveable { mutableStateOf("38000") }
    var timings by rememberSaveable { mutableStateOf("") }

    val pattern: IRPattern? =
        remember(isRaw, protocol, device, subdevice, function, frequency, timings) {
            if (isRaw) {
                runCatching { generateFrequencyPattern(frequency, timings) }.getOrNull()
            } else {
                val deviceCode = parseCodeNumber(device)
                val functionCode = parseCodeNumber(function)
                val subdeviceCode = if (subdevice.isBlank()) 0 else parseCodeNumber(subdevice)
                if (deviceCode == null || functionCode == null || subdeviceCode == null) {
                    null
                } else {
                    generateProtocolPattern(protocol, deviceCode, subdeviceCode, functionCode)
                }
            }
        }

    AppSheet(Str.addKey(), onDismiss) {
        SheetTextField(name, { name = it.take(24) }, Str.name(), placeholder = "POWER")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            for (suggestion in COMMON_NAMES) {
                SuggestionChip({ name = suggestion }, { Text(suggestion) })
            }
        }
        SegmentedChoice(
            options = listOf(false to Str.byProtocol(), true to Str.rawSignal()),
            selected = isRaw,
            onSelect = { isRaw = it },
        )
        if (isRaw) {
            SheetTextField(
                frequency,
                { input -> frequency = input.filter { it.isDigit() }.take(6) },
                Str.carrierFrequency(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = timings,
                onValueChange = { timings = it.take(MAX_RAW_CHARS) },
                label = { Text(Str.durations()) },
                placeholder = { Text("9000, 4500, 560, 1690 …") },
                minLines = 3,
                maxLines = 6,
                isError = timings.isNotBlank() && pattern == null,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            ProtocolPicker(protocol) { protocol = it }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumberField(Str.device(), device, Modifier.weight(1f)) { device = it }
                NumberField(Str.subdevice(), subdevice, Modifier.weight(1f)) { subdevice = it }
                NumberField(Str.command(), function, Modifier.weight(1f)) { function = it }
            }
            Text(
                Str.codeNumberHint(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuietButton(
                Str.tryIt(),
                { pattern?.let(onTest) },
                enabled = pattern != null,
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(
                Str.add(),
                { pattern?.let { onAdd(name.trim(), it) } },
                enabled = pattern != null && name.isNotBlank(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private const val MAX_RAW_CHARS = 8_000

@Composable
private fun NumberField(
    label: String,
    value: String,
    modifier: Modifier,
    onChange: (String) -> Unit,
) = SheetTextField(
    value,
    { input -> onChange(input.filter { it.isLetterOrDigit() }.take(6)) },
    label,
    modifier,
    isError = value.isNotEmpty() && parseCodeNumber(value) == null,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProtocolPicker(selected: ProtocolOption, onSelect: (ProtocolOption) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(isOpen, { isOpen = it }) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text(Str.protocol()) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(isOpen) },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(isOpen, { isOpen = false }) {
            for (option in ProtocolOption.entries) {
                DropdownMenuItem(
                    text = { Text(option.displayName) },
                    onClick = {
                        onSelect(option)
                        isOpen = false
                    },
                )
            }
        }
    }
}
