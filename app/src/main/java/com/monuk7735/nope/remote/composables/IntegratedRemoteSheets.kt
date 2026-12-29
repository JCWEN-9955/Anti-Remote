package com.monuk7735.nope.remote.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monuk7735.nope.remote.androidtv.discovery.AndroidTvDiscoveryManager
import com.monuk7735.nope.remote.androidtv.pairing.AndroidTvPairingManager
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.infrared.PanasonicIrCode
import com.monuk7735.nope.remote.infrared.PanasonicIrCodes
import com.monuk7735.nope.remote.integrated.HdmiSwitchMode
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.TvReturnAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MoreControlsBottomSheet(
    settings: IntegratedRemoteSettings,
    hasIrEmitter: Boolean,
    lastIrStatus: String,
    initialSection: Int = 0,
    onDismiss: () -> Unit,
    onSendIr: (PanasonicIrCode) -> Unit,
    onSendBoxKey: (Remotemessage.RemoteKeyCode) -> Unit,
    onWakeBox: () -> Unit,
    onOpenSearchDialog: () -> Unit,
    onUpdateSettings: (IntegratedRemoteSettings) -> Unit,
    onTestFallbackMacro: () -> Unit,
    onOpenAddIrRemote: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSection by remember(initialSection) { mutableIntStateOf(initialSection) }
    val sections = listOf("數字／擴充鍵", "IR 試碼器", "紅外線備援")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sections.forEachIndexed { index, title ->
                    FilterChip(
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        label = { Text(title) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            when (selectedSection) {
                0 -> ExtendedKeysSheetContent(
                    hasIrEmitter = hasIrEmitter,
                    onSendIr = onSendIr,
                    onSendBoxKey = onSendBoxKey,
                    onWakeBox = onWakeBox,
                    onOpenSearchDialog = {
                        onDismiss()
                        onOpenSearchDialog()
                    },
                )
                1 -> IrTesterSheetContent(
                    settings = settings,
                    hasIrEmitter = hasIrEmitter,
                    lastIrStatus = lastIrStatus,
                    onSendIr = onSendIr,
                    onUpdateSettings = onUpdateSettings,
                    onTestFallbackMacro = onTestFallbackMacro,
                )
                2 -> IrBackupSheetContent(
                    onOpenAddIrRemote = {
                        onDismiss()
                        onOpenAddIrRemote()
                    },
                )
            }
        }
    }
}

@Composable
private fun ExtendedKeysSheetContent(
    hasIrEmitter: Boolean,
    onSendIr: (PanasonicIrCode) -> Unit,
    onSendBoxKey: (Remotemessage.RemoteKeyCode) -> Unit,
    onWakeBox: () -> Unit,
    onOpenSearchDialog: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!hasIrEmitter) {
            Text(
                text = "裝置無內建紅外線，電視按鍵僅供預覽。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        SheetSectionLabel("電視直達與功能（IR）")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetKey("HDMI 1", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.HDMI1) }
            SheetKey("HDMI 2", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.HDMI2) }
            SheetKey("HDMI 3", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.HDMI3) }
            SheetKey("HDMI 4", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.HDMI4) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetKey("資訊", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.INFO) }
            SheetKey("睡眠", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.SLEEP) }
            SheetKey("V.Tools", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.VIERA_TOOLS) }
            SheetKey("節目表", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.GUIDE) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetKey("電視 YT", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.TV_YOUTUBE) }
            SheetKey("Netflix", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.TV_NETFLIX) }
            SheetKey("數位 TV", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.INPUT_TV_DIGITAL) }
            SheetKey("Apps", Modifier.weight(1f)) { onSendIr(PanasonicIrCodes.APPS) }
        }

        SheetSectionLabel("色鍵")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetColorKey("紅", Color(0xFFD32F2F), Color.White, Modifier.weight(1f)) {
                onSendIr(PanasonicIrCodes.RED)
            }
            SheetColorKey("綠", Color(0xFF388E3C), Color.White, Modifier.weight(1f)) {
                onSendIr(PanasonicIrCodes.GREEN)
            }
            SheetColorKey("黃", Color(0xFFFBC02D), Color.Black, Modifier.weight(1f)) {
                onSendIr(PanasonicIrCodes.YELLOW)
            }
            SheetColorKey("藍", Color(0xFF1976D2), Color.White, Modifier.weight(1f)) {
                onSendIr(PanasonicIrCodes.BLUE)
            }
        }

        SheetSectionLabel("數字鍵盤")
        val digitRows = listOf(
            listOf(PanasonicIrCodes.DIGIT_1, PanasonicIrCodes.DIGIT_2, PanasonicIrCodes.DIGIT_3),
            listOf(PanasonicIrCodes.DIGIT_4, PanasonicIrCodes.DIGIT_5, PanasonicIrCodes.DIGIT_6),
            listOf(PanasonicIrCodes.DIGIT_7, PanasonicIrCodes.DIGIT_8, PanasonicIrCodes.DIGIT_9),
            listOf(PanasonicIrCodes.INPUT_AV, PanasonicIrCodes.DIGIT_0, PanasonicIrCodes.EXIT),
        )
        digitRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { code ->
                    SheetKey(code.label, Modifier.weight(1f)) { onSendIr(code) }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        SheetSectionLabel("盒子擴充控制（Wi-Fi）")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetIconKey(
                icon = Icons.Outlined.PowerSettingsNew,
                label = "盒子電源",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            ) { onSendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER) }
            SheetIconKey(
                icon = Icons.Outlined.Tv,
                label = "喚醒盒子",
                modifier = Modifier.weight(1f),
            ) { onWakeBox() }
            SheetIconKey(
                icon = Icons.Outlined.Search,
                label = "搜尋輸入",
                modifier = Modifier.weight(1f),
            ) { onOpenSearchDialog() }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetIconKey(
                icon = Icons.Outlined.FastRewind,
                label = "倒轉",
                modifier = Modifier.weight(1f),
            ) { onSendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_REWIND) }
            SheetIconKey(
                icon = Icons.Outlined.PlayArrow,
                label = "播放/暫停",
                modifier = Modifier.weight(1f),
            ) { onSendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_PLAY_PAUSE) }
            SheetIconKey(
                icon = Icons.Outlined.FastForward,
                label = "快轉",
                modifier = Modifier.weight(1f),
            ) { onSendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_MEDIA_FAST_FORWARD) }
        }
    }
}

@Composable
private fun IrTesterSheetContent(
    settings: IntegratedRemoteSettings,
    hasIrEmitter: Boolean,
    lastIrStatus: String,
    onSendIr: (PanasonicIrCode) -> Unit,
    onUpdateSettings: (IntegratedRemoteSettings) -> Unit,
    onTestFallbackMacro: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 8.dp),
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${settings.tvBrand.displayName} 紅外線試碼器",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (hasIrEmitter) {
                            "最後狀態：$lastIrStatus"
                        } else {
                            "目前無紅外線發射器；請在小米 14T Pro 實機測試。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        items(PanasonicIrCodes.TESTER_CODES, key = { it.id }) { code ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = code.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = code.specText(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(onClick = { onSendIr(code) }) {
                        Text("發射")
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "HDMI1 循環巨集備援測試",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "若直達碼無效，可改用 AV → 按下 N 次 → OK。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("按「下」次數：${settings.macroAvDownSteps}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            macroAvDownSteps =
                                            (settings.macroAvDownSteps - 1).coerceAtLeast(0),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) { Text("－") }
                            OutlinedButton(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            macroAvDownSteps =
                                            (settings.macroAvDownSteps + 1).coerceAtMost(10),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) { Text("＋") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("步驟延遲：${settings.macroStepDelayMs} ms")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            macroStepDelayMs =
                                            (settings.macroStepDelayMs - 100L).coerceAtLeast(100L),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) { Text("-100") }
                            OutlinedButton(
                                onClick = {
                                    onUpdateSettings(
                                        settings.copy(
                                            macroStepDelayMs =
                                            (settings.macroStepDelayMs + 100L).coerceAtMost(2000L),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) { Text("+100") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onTestFallbackMacro,
                            modifier = Modifier.weight(1f),
                        ) { Text("測試循環巨集") }
                        OutlinedButton(
                            onClick = {
                                onUpdateSettings(
                                    settings.copy(hdmiSwitchMode = HdmiSwitchMode.MACRO_AV_STEPS),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("設為預設模式") }
                    }
                }
            }
        }
    }
}

@Composable
private fun IrBackupSheetContent(onOpenAddIrRemote: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "盒子紅外線備援（Wi-Fi 斷線時）",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "可使用 Flipper-IRDB 與自訂 IR 遙控管理功能，在無網路時透過紅外線操控裝置。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onOpenAddIrRemote,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("新增 IR 遙控") }
        }
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SheetKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(46.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SheetColorKey(
    label: String,
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.9f),
        contentColor = contentColor,
        modifier = modifier.height(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SheetIconKey(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(54.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun PairingPinDialog(
    boxHost: String,
    isLoading: Boolean,
    activeSession: AndroidTvPairingManager.ActivePairingSession?,
    pairingPin: String,
    pairingError: String?,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("與盒子配對（$boxHost）") },
        text = {
            Column {
                if (isLoading && activeSession == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("正在連線至盒子 6467 配對埠...")
                    }
                } else {
                    Text(
                        text = "請輸入電視畫面上顯示的 6 碼配對碼（0-9、A-F）：",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pairingPin,
                        onValueChange = {
                            if (it.length <= 6) {
                                onPinChange(
                                    it.uppercase().filter { ch ->
                                        ch in '0'..'9' || ch in 'A'..'F'
                                    },
                                )
                            }
                        },
                        label = { Text("6 碼配對碼") },
                        placeholder = { Text("例如 1A2B3C") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        isError = pairingError != null,
                    )
                    if (pairingError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = pairingError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (activeSession != null) {
                Button(
                    onClick = onSubmit,
                    enabled = pairingPin.length == 6 && !isLoading,
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("確認配對")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
internal fun VoiceTextSearchDialog(
    text: String,
    activeImeLabel: String?,
    currentAppPackage: String? = null,
    onTextChange: (String) -> Unit,
    onLaunchVoice: () -> Unit,
    onSearchNuvio: () -> Unit,
    onSearchYouTube: () -> Unit,
    onSearchSpotify: () -> Unit,
    onSendBackspace: () -> Unit = {},
    onSendIme: () -> Unit,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val hasImeFocus = !activeImeLabel.isNullOrEmpty()
    val isNuvio = currentAppPackage?.contains("nuvio", ignoreCase = true) == true
    val isYouTube = currentAppPackage?.contains("youtube", ignoreCase = true) == true
    val isSpotify = currentAppPackage?.contains("spotify", ignoreCase = true) == true
    val statusText = when {
        isNuvio && hasImeFocus ->
            "已偵測到 Nuvio 輸入框焦點：輸入關鍵字後按「搜 Nuvio」即可送出並搜尋"
        isNuvio ->
            "已偵測到 Nuvio：點「Nuvio 搜尋」可一鍵跳搜尋頁並自動填入搜尋"
        hasImeFocus -> "已偵測到輸入框焦點，可直接送出文字或按麥克風語音輸入"
        isYouTube ->
            "已偵測到 YouTube TV：輸入關鍵字後按「搜 YouTube」或鍵盤搜尋鍵即可直達結果"
        isSpotify ->
            "已偵測到 Spotify TV：輸入關鍵字後按「搜 Spotify」或鍵盤搜尋鍵即可直達結果"
        else ->
            "輸入關鍵字（或按右側麥克風語音填入），" +
                "可一鍵搜 Nuvio／YouTube／Spotify 或送出文字"
    }
    val hasQuery = text.isNotBlank()
    val confirmLabel = when {
        isNuvio -> "搜 Nuvio"
        isYouTube -> "搜 YouTube"
        isSpotify -> "搜 Spotify"
        else -> "送出文字 (IME)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("打字／搜尋") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hasImeFocus) {
                        Color(0xFF4CAF50).copy(alpha = 0.14f)
                    } else if (isYouTube || isSpotify || isNuvio) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasImeFocus) {
                            Color(0xFF2E7D32)
                        } else if (isYouTube || isSpotify || isNuvio) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text("輸入片名或關鍵字...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (text.isNotBlank()) onSendIme()
                        },
                    ),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (text.isNotEmpty()) {
                                IconButton(onClick = { onTextChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "清空文字",
                                    )
                                }
                            }
                            IconButton(onClick = onLaunchVoice) {
                                Icon(Icons.Outlined.Mic, contentDescription = "語音填入文字")
                            }
                        }
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalButton(
                        onClick = onSearchNuvio,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (hasQuery) "搜 Nuvio" else "Nuvio 搜尋",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            if (text.isBlank()) {
                                focusRequester.requestFocus()
                            }
                            onSearchYouTube()
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "搜 YouTube",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FilledTonalButton(
                        onClick = onSearchSpotify,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (hasQuery) "搜 Spotify" else "Spotify 搜尋",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = onSendBackspace,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                            contentDescription = "刪除鍵",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("刪字 ⌫", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onSendIme) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("關閉") }
        },
    )
}

@Composable
internal fun AddShortcutDialog(
    onDismiss: () -> Unit,
    onAdd: (label: String, appLink: String) -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var appLink by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新增 App 快捷鍵") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "點擊快捷鍵時會自動先切電視至 HDMI1，再透過 Wi-Fi 開啟該 App。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("顯示名稱") },
                    placeholder = { Text("例如 YouTube Music") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = appLink,
                    onValueChange = { appLink = it },
                    label = { Text("Deep Link URI") },
                    placeholder = { Text("例如 https://music.youtube.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(label.trim(), appLink.trim()) },
                enabled = label.trim().isNotEmpty() && appLink.trim().isNotEmpty(),
            ) { Text("新增") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
internal fun IntegratedSettingsDialog(
    currentSettings: IntegratedRemoteSettings,
    onDismiss: () -> Unit,
    onSave: (IntegratedRemoteSettings) -> Unit,
    onForceRepair: () -> Unit,
) {
    val context = LocalContext.current
    var boxHost by remember { mutableStateOf(currentSettings.boxHost) }
    var boxName by remember { mutableStateOf(currentSettings.boxName) }
    var tvHost by remember { mutableStateOf(currentSettings.tvHost) }
    var hdmiMode by remember { mutableStateOf(currentSettings.hdmiSwitchMode) }
    var tvReturnAction by remember { mutableStateOf(currentSettings.tvReturnAction) }
    var launchDelayText by remember {
        mutableStateOf(currentSettings.macroLaunchDelayMs.toString())
    }
    var stepDelayText by remember { mutableStateOf(currentSettings.macroStepDelayMs.toString()) }
    var avDownStepsText by remember { mutableStateOf(currentSettings.macroAvDownSteps.toString()) }
    var volumeKeysTvIr by remember { mutableStateOf(currentSettings.volumeKeysControlTvIr) }

    val discoveryManager = remember(context) { AndroidTvDiscoveryManager(context) }
    val discovered by discoveryManager.discoveredDevices.collectAsState()
    val isDiscovering by discoveryManager.isDiscovering.collectAsState()

    DisposableEffect(discoveryManager) {
        onDispose { discoveryManager.stopDiscovery() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("整合遙控設定") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = boxHost,
                    onValueChange = {
                        boxHost = it.filter { ch -> ch.isLetterOrDigit() || ch == '.' || ch == '-' }
                    },
                    label = { Text("盒子 IP 位址") },
                    placeholder = { Text("例如 192.168.1.100") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = boxName,
                    onValueChange = { boxName = it },
                    label = { Text("盒子名稱") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (currentSettings.tvBrand.supportsWifi) {
                    OutlinedTextField(
                        value = tvHost,
                        onValueChange = {
                            tvHost = it.filter { ch ->
                                ch.isLetterOrDigit() || ch == '.' || ch == '-'
                            }
                        },
                        label = { Text("智慧電視 IP（Android / Google TV 選填）") },
                        placeholder = { Text("例如 192.168.1.101") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedButton(
                    onClick = { discoveryManager.rescan() },
                    enabled = !isDiscovering,
                ) {
                    if (isDiscovering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("搜尋中...")
                    } else {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("掃描區網盒子 (mDNS)")
                    }
                }
                if (discovered.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        discovered.forEach { dev ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        boxHost = dev.host
                                        boxName = dev.name
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 8.dp,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            dev.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(dev.host, style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (boxHost == dev.host) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text(
                    text = "切換到 HDMI1 模式",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                HdmiSwitchMode.entries.forEach { mode ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { hdmiMode = mode },
                    ) {
                        RadioButton(selected = hdmiMode == mode, onClick = { hdmiMode = mode })
                        Text(mode.title, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = avDownStepsText,
                        onValueChange = { avDownStepsText = it.filter(Char::isDigit) },
                        label = { Text("AV 後下幾次") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = stepDelayText,
                        onValueChange = { stepDelayText = it.filter(Char::isDigit) },
                        label = { Text("巨集間隔(ms)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = launchDelayText,
                    onValueChange = { launchDelayText = it.filter(Char::isDigit) },
                    label = { Text("切 HDMI1 後開 App 延遲 (ms)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                HorizontalDivider()
                Text(
                    text = "「切回電視」按鍵碼",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                TvReturnAction.entries.forEach { action ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { tvReturnAction = action },
                    ) {
                        RadioButton(
                            selected = tvReturnAction == action,
                            onClick = { tvReturnAction = action },
                        )
                        Text(action.title, style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "手機實體音量鍵控電視 IR",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "關閉則改控盒子 Wi-Fi 音量",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = volumeKeysTvIr,
                        onCheckedChange = { volumeKeysTvIr = it },
                    )
                }

                OutlinedButton(
                    onClick = onForceRepair,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("手動重新配對盒子 (6 碼 PIN)") }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val launchDelay = launchDelayText.toLongOrNull()?.coerceIn(0L, 5000L)
                        ?: currentSettings.macroLaunchDelayMs
                    val stepDelay = stepDelayText.toLongOrNull()?.coerceIn(100L, 3000L)
                        ?: currentSettings.macroStepDelayMs
                    val downSteps = avDownStepsText.toIntOrNull()?.coerceIn(0, 10)
                        ?: currentSettings.macroAvDownSteps
                    onSave(
                        currentSettings.copy(
                            boxHost = boxHost.trim().ifEmpty {
                                IntegratedRemotePrefs.DEFAULT_BOX_HOST
                            },
                            boxName = boxName.trim().ifEmpty {
                                IntegratedRemotePrefs.DEFAULT_BOX_NAME
                            },
                            tvHost = tvHost.trim(),
                            hdmiSwitchMode = hdmiMode,
                            tvReturnAction = tvReturnAction,
                            macroAvDownSteps = downSteps,
                            macroStepDelayMs = stepDelay,
                            macroLaunchDelayMs = launchDelay,
                            volumeKeysControlTvIr = volumeKeysTvIr,
                        ),
                    )
                },
            ) { Text("儲存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
internal fun LiveTvShortcutConfigDialog(
    currentAppLink: String,
    currentBoxApp: String?,
    onTestAction: (String) -> Unit,
    onSaveAction: (appLink: String, label: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val presets = listOf(
        "keycode://KEYCODE_TV" to "Live TV (KEYCODE_TV)",
        "keycode://KEYCODE_GUIDE" to "節目表 (KEYCODE_GUIDE)",
        "keycode://KEYCODE_LAST_CHANNEL" to "回上台 (LAST_CHANNEL)",
        "keycode://KEYCODE_TV_INPUT" to "電視訊號源 (TV_INPUT)",
        "keycode://KEYCODE_HOME" to "盒子首頁 (KEYCODE_HOME)",
        "ir://INPUT_TV_DIGITAL" to "電視數位台 (TV IR)",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("第四台快捷鍵設定") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "目前綁定：$currentAppLink",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "目前盒子前景 App：${currentBoxApp ?: "尚未偵測"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "提示：先用實體遙控器開一次第四台，即可在此偵測套件並一鍵綁定。",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (!currentBoxApp.isNullOrBlank()) {
                    val marketUri = "market://launch?id=$currentBoxApp"
                    FilledTonalButton(
                        onClick = {
                            onTestAction(marketUri)
                            onSaveAction(marketUri, currentBoxApp)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "一鍵綁定目前前景 App（$currentBoxApp）",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                presets.forEach { (link, label) ->
                    val selected = currentAppLink == link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (selected) "✓ $label" else label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { onTestAction(link) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) { Text("試按", style = MaterialTheme.typography.labelSmall) }
                        FilledTonalButton(
                            onClick = { onSaveAction(link, label) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) { Text("設為預設", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("關閉") }
        },
    )
}
