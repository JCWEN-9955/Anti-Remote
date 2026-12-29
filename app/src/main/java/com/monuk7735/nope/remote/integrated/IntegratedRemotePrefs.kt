package com.monuk7735.nope.remote.integrated

import android.content.Context
import android.content.SharedPreferences
import com.monuk7735.nope.remote.infrared.PanasonicIrCode
import com.monuk7735.nope.remote.infrared.PanasonicIrCodes
import org.json.JSONArray
import org.json.JSONObject

enum class HdmiSwitchMode(val title: String) {
    DISCRETE_HDMI1("直達碼 HDMI1 (128,4,176)"),
    MACRO_AV_STEPS("循環巨集 (AV → 下 → OK)"),
}

enum class TvReturnAction(val title: String) {
    HOME("電視主頁 Home (128,9,149)"),
    TV_YOUTUBE("電視內建 YouTube (128,9,236)"),
    INPUT_TV_DIGITAL("數位電視 TV (128,2,48)"),
    APPS("電視 Apps (128,9,143)"),
    EXIT("離開 Exit (128,0,211)"),
    INPUT_AV("輸入源 AV (128,0,5)"),
    ;

    fun toIrCode(): PanasonicIrCode = when (this) {
        HOME -> PanasonicIrCodes.HOME
        TV_YOUTUBE -> PanasonicIrCodes.TV_YOUTUBE
        INPUT_TV_DIGITAL -> PanasonicIrCodes.INPUT_TV_DIGITAL
        APPS -> PanasonicIrCodes.APPS
        EXIT -> PanasonicIrCodes.EXIT
        INPUT_AV -> PanasonicIrCodes.INPUT_AV
    }
}

data class AppShortcut(
    val id: String,
    val label: String,
    val appLink: String,
    val isBuiltIn: Boolean = false,
    val iconKey: String = id,
)

data class TvShortcut(val id: String, val codeId: String, val label: String)

data class AppAccountRecord(val signedIn: Boolean = false, val account: String = "")

data class ThemeColorSet(
    val bgHex: String,
    val cardHex: String,
    val textHex: String,
    val accentHex: String,
) {
    companion object {
        val DEFAULT_DARK = ThemeColorSet("#000000", "#161619", "#F2F4F7", "#8AB4F8")
        val DEFAULT_LIGHT = ThemeColorSet("#FFFFFF", "#F1F3F6", "#111827", "#1A66B8")
    }
}

enum class RefreshRateOption(val label: String, val targetHz: Float) {
    DEFAULT("預設", 0f),
    HZ_60("60 幀/秒", 60f),
    HZ_90("90 幀/秒", 90f),
    HZ_120("120 幀/秒", 120f),
    HZ_144("144 幀/秒", 144f),
}

enum class TransportMode {
    WIFI,
    IR,
}

enum class AppLanguage(val code: String, val displayLabel: String) {
    SYSTEM("system", "跟隨系統 / System"),
    ZH_TW("zh-TW", "繁體中文"),
    ZH_CN("zh-CN", "简体中文"),
    EN("en", "English"),
}

enum class TvBrandPreset(
    val displayName: String,
    val protocolLabel: String,
    val description: String,
    val irPrefix: String,
    val supportsWifi: Boolean,
    val isAndroidTv: Boolean,
) {
    PANASONIC(
        "Panasonic（國際牌）",
        "Kaseikyo-48 (37kHz)",
        "My Home Screen / Viera · 含 HDMI 1–4 直達碼",
        "Panasonic",
        supportsWifi = false,
        isAndroidTv = false,
    ),
    SONY(
        "Sony（索尼 Bravia）",
        "Android TV Wi-Fi + SIRC IR",
        "Bravia 支援 Wi-Fi 智慧電視介面與紅外線備援",
        "Sony SIRC",
        supportsWifi = true,
        isAndroidTv = true,
    ),
    SAMSUNG(
        "Samsung（三星）",
        "Samsung32 (38kHz)",
        "Smart TV / QLED 通用紅外線碼組",
        "Samsung32",
        supportsWifi = false,
        isAndroidTv = false,
    ),
    LG(
        "LG（樂金 webOS）",
        "NEC (38kHz)",
        "webOS / OLED 通用紅外線碼組",
        "LG NEC",
        supportsWifi = false,
        isAndroidTv = false,
    ),
    TCL_MI(
        "TCL / 小米 / 海信",
        "Google TV Wi-Fi + NEC IR",
        "Android / Google TV 支援 Wi-Fi 智慧介面與紅外線",
        "NEC",
        supportsWifi = true,
        isAndroidTv = true,
    ),
    TW_LOCAL(
        "BenQ / 奇美 / 聲寶",
        "Android TV Wi-Fi + NEC IR",
        "台灣常見 Android TV / 紅外線電視碼組",
        "TW NEC",
        supportsWifi = true,
        isAndroidTv = true,
    ),
    SHARP(
        "Sharp（夏普）",
        "Android TV Wi-Fi + Sharp IR",
        "AQUOS Android TV 支援 Wi-Fi 與紅外線碼組",
        "Sharp",
        supportsWifi = true,
        isAndroidTv = true,
    ),
    CUSTOM_IR(
        "自訂 / Flipper-IRDB 匯入",
        "Android TV Wi-Fi / 自訂 IR",
        "支援 Wi-Fi 智慧電視或原版 Nope Remote 紅外線碼庫",
        "Custom IR",
        supportsWifi = true,
        isAndroidTv = true,
    ),
}

enum class BoxBrandPreset(
    val displayName: String,
    val shortName: String,
    val isInfraredOnly: Boolean,
    val supportsIr: Boolean,
    val protocolLabel: String,
    val description: String,
) {
    HCA_6010(
        "中嘉 Home+ HCA-6010",
        "中嘉 HCA-6010",
        false,
        true,
        "Android TV Remote v2 (6466/6467)",
        "Wi-Fi 控制 · 支援語音與中文 IME（可切 IR 備援）",
    ),
    GOOGLE_TV(
        "Google TV / Chromecast",
        "Google TV",
        false,
        false,
        "Android TV Remote v2 (mDNS)",
        "Chromecast / Google TV Streamer",
    ),
    SHIELD(
        "NVIDIA Shield TV",
        "Shield TV",
        false,
        false,
        "Android TV Remote v2 (Wi-Fi)",
        "完整方向鍵、媒體與文字輸入",
    ),
    MI_BOX(
        "小米盒子 / 小米電視棒",
        "小米盒子",
        false,
        true,
        "Android TV v2 + IR 備援 (NEC)",
        "Wi-Fi 為主、支援小米紅外線備援",
    ),
    TW_CATV(
        "OVO / 凱擘 A1 / 台灣大寬頻",
        "Android 機上盒",
        false,
        true,
        "Android TV v2 + IR 備援",
        "台灣常見 Android TV 業者機上盒",
    ),
    APPLE_TV(
        "Apple TV（紅外線）",
        "Apple TV",
        true,
        true,
        "Apple IR (NEC 38kHz)",
        "純紅外線控制 · 免 Wi-Fi 配對",
    ),
    MOD(
        "中華電信 MOD",
        "中華電信 MOD",
        true,
        true,
        "MOD IR (38kHz)",
        "純紅外線控制 · 適用傳統機上盒",
    ),
    CUSTOM_BOX(
        "其他 Android TV / 自訂 IR",
        "自訂盒子",
        false,
        true,
        "mDNS 掃描 / 手動 IP / IRDB",
        "通用自訂裝置設定",
    ),
    ;

    val supportsWifi: Boolean get() = !isInfraredOnly
}

enum class UpdateChannel(val label: String) {
    STABLE("穩定版"),
    BETA("Beta 版"),
}

data class IntegratedRemoteSettings(
    val boxHost: String = IntegratedRemotePrefs.DEFAULT_BOX_HOST,
    val boxName: String = IntegratedRemotePrefs.DEFAULT_BOX_NAME,
    val tvHost: String = "",
    val hdmiSwitchMode: HdmiSwitchMode = HdmiSwitchMode.DISCRETE_HDMI1,
    val tvReturnAction: TvReturnAction = TvReturnAction.HOME,
    val macroAvDownSteps: Int = 1,
    val macroStepDelayMs: Long = 450L,
    val macroLaunchDelayMs: Long = 350L,
    val volumeKeysControlTvIr: Boolean = true,
    val shortcuts: List<AppShortcut> = IntegratedRemotePrefs.DEFAULT_SHORTCUTS,
    val tvShortcuts: List<TvShortcut> = IntegratedRemotePrefs.DEFAULT_TV_SHORTCUTS,
    val tvSmartShortcuts: List<AppShortcut> = IntegratedRemotePrefs.DEFAULT_TV_SMART_SHORTCUTS,
    val appAccounts: Map<String, AppAccountRecord> = emptyMap(),
    val useDarkTheme: Boolean = true,
    val darkColors: ThemeColorSet = ThemeColorSet.DEFAULT_DARK,
    val lightColors: ThemeColorSet = ThemeColorSet.DEFAULT_LIGHT,
    val refreshRate: RefreshRateOption = RefreshRateOption.DEFAULT,
    val autoOpenIntegrated: Boolean = false,
    val tvBrand: TvBrandPreset = TvBrandPreset.PANASONIC,
    val boxBrand: BoxBrandPreset = BoxBrandPreset.GOOGLE_TV,
    val boxTransport: TransportMode = TransportMode.WIFI,
    val tvTransport: TransportMode = TransportMode.IR,
    val appLanguage: AppLanguage = AppLanguage.ZH_TW,
    val updateChannel: UpdateChannel = UpdateChannel.STABLE,
    val selectedTvInputCodeId: String = "hdmi1",
)

object IntegratedRemotePrefs {
    private const val PREF_NAME = "integrated_remote_prefs"
    private const val KEY_BOX_HOST = "box_host"
    private const val KEY_BOX_NAME = "box_name"
    private const val KEY_TV_HOST = "tv_host"
    private const val KEY_HDMI_MODE = "hdmi_switch_mode"
    private const val KEY_TV_RETURN_ACTION = "tv_return_action"
    private const val KEY_MACRO_AV_DOWN_STEPS = "macro_av_down_steps"
    private const val KEY_MACRO_STEP_DELAY_MS = "macro_step_delay_ms"
    private const val KEY_MACRO_LAUNCH_DELAY_MS = "macro_launch_delay_ms"
    private const val KEY_VOLUME_KEYS_TV_IR = "volume_keys_control_tv_ir"
    private const val KEY_SHORTCUTS_JSON = "custom_shortcuts_json"
    private const val KEY_TV_SHORTCUTS_JSON = "tv_shortcuts_json"
    private const val KEY_TV_SMART_SHORTCUTS_JSON = "tv_smart_shortcuts_json"
    private const val KEY_APP_ACCOUNTS_JSON = "app_accounts_json"
    private const val KEY_USE_DARK_THEME = "use_dark_theme"
    private const val KEY_DARK_COLORS_JSON = "dark_theme_colors_json"
    private const val KEY_LIGHT_COLORS_JSON = "light_theme_colors_json"
    private const val KEY_REFRESH_RATE = "refresh_rate_option"
    private const val KEY_AUTO_OPEN_INTEGRATED = "auto_open_integrated"
    private const val KEY_TV_BRAND = "tv_brand_preset"
    private const val KEY_BOX_BRAND = "box_brand_preset"
    private const val KEY_BOX_TRANSPORT = "box_transport_mode"
    private const val KEY_TV_TRANSPORT = "tv_transport_mode"
    private const val KEY_APP_LANGUAGE = "app_language"
    private const val KEY_UPDATE_CHANNEL = "update_channel"
    private const val KEY_SELECTED_TV_INPUT = "selected_tv_input_code_id"
    private const val KEY_MIGRATED_LIVETV_SHORTCUT = "migrated_livetv_shortcut_v1"

    const val DEFAULT_BOX_HOST = ""
    const val DEFAULT_BOX_NAME = "Google TV"

    val LIVETV_SHORTCUT = AppShortcut(
        id = "livetv",
        label = "第四台",
        appLink = "keycode://KEYCODE_TV",
        isBuiltIn = true,
        iconKey = "livetv",
    )

    val DEFAULT_SHORTCUTS = listOf(
        AppShortcut(
            id = "nuvio",
            label = "Nuvio",
            appLink = "nuvio://",
            isBuiltIn = true,
            iconKey = "nuvio",
        ),
        AppShortcut(
            id = "youtube",
            label = "YouTube",
            appLink = "https://www.youtube.com",
            isBuiltIn = true,
            iconKey = "youtube",
        ),
        AppShortcut(
            id = "spotify",
            label = "Spotify",
            appLink = "spotify://",
            isBuiltIn = true,
            iconKey = "spotify",
        ),
        LIVETV_SHORTCUT,
    )

    val DEFAULT_TV_SHORTCUTS = listOf(
        TvShortcut(id = "t1", codeId = "home", label = "電視主頁"),
        TvShortcut(id = "t2", codeId = "tv_youtube", label = "電視 YouTube"),
        TvShortcut(id = "t3", codeId = "input_tv_digital", label = "數位 TV"),
        TvShortcut(id = "t4", codeId = "apps", label = "電視 Apps"),
    )

    val DEFAULT_TV_SMART_SHORTCUTS = listOf(
        AppShortcut(
            id = "youtube",
            label = "YouTube",
            appLink = "https://www.youtube.com",
            isBuiltIn = true,
            iconKey = "youtube",
        ),
        AppShortcut(
            id = "netflix",
            label = "Netflix",
            appLink = "netflix://",
            isBuiltIn = false,
            iconKey = "netflix",
        ),
        AppShortcut(
            id = "disneyplus",
            label = "Disney+",
            appLink = "https://www.disneyplus.com",
            isBuiltIn = false,
            iconKey = "disneyplus",
        ),
        AppShortcut(
            id = "spotify",
            label = "Spotify",
            appLink = "spotify://",
            isBuiltIn = true,
            iconKey = "spotify",
        ),
    )

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): IntegratedRemoteSettings {
        val sp = prefs(context)
        val host = sp.getString(KEY_BOX_HOST, DEFAULT_BOX_HOST)?.trim().orEmpty()
        val name = sp.getString(KEY_BOX_NAME, DEFAULT_BOX_NAME)?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: DEFAULT_BOX_NAME
        val tvHost = sp.getString(KEY_TV_HOST, "")?.trim().orEmpty()
        val modeName = sp.getString(KEY_HDMI_MODE, HdmiSwitchMode.DISCRETE_HDMI1.name)
        val mode = HdmiSwitchMode.entries.firstOrNull { it.name == modeName }
            ?: HdmiSwitchMode.DISCRETE_HDMI1
        val returnName = sp.getString(KEY_TV_RETURN_ACTION, TvReturnAction.HOME.name)
        val returnAction = TvReturnAction.entries.firstOrNull { it.name == returnName }
            ?: TvReturnAction.HOME
        val steps = sp.getInt(KEY_MACRO_AV_DOWN_STEPS, 1).coerceIn(0, 10)
        val stepDelay = sp.getLong(KEY_MACRO_STEP_DELAY_MS, 450L).coerceIn(100L, 3000L)
        val launchDelay = sp.getLong(KEY_MACRO_LAUNCH_DELAY_MS, 350L).coerceIn(0L, 5000L)
        val volumeTvIr = sp.getBoolean(KEY_VOLUME_KEYS_TV_IR, true)
        val decodedShortcuts = decodeShortcuts(
            sp.getString(KEY_SHORTCUTS_JSON, null),
            DEFAULT_SHORTCUTS,
        )
        val shortcuts = if (
            sp.contains(KEY_SHORTCUTS_JSON) &&
            !sp.getBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, false)
        ) {
            if (decodedShortcuts.none { it.id == "livetv" }) {
                val migrated = decodedShortcuts + LIVETV_SHORTCUT
                sp.edit()
                    .putString(KEY_SHORTCUTS_JSON, encodeShortcuts(migrated))
                    .putBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, true)
                    .apply()
                migrated
            } else {
                sp.edit().putBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, true).apply()
                decodedShortcuts
            }
        } else {
            decodedShortcuts
        }
        val tvShortcuts = decodeTvShortcuts(sp.getString(KEY_TV_SHORTCUTS_JSON, null))
        val tvSmartShortcuts = decodeShortcuts(
            sp.getString(KEY_TV_SMART_SHORTCUTS_JSON, null),
            DEFAULT_TV_SMART_SHORTCUTS,
        )
        val appAccounts = decodeAppAccounts(sp.getString(KEY_APP_ACCOUNTS_JSON, null))
        val useDarkTheme = sp.getBoolean(KEY_USE_DARK_THEME, true)
        val darkColors = decodeThemeColors(
            sp.getString(KEY_DARK_COLORS_JSON, null),
            ThemeColorSet.DEFAULT_DARK,
        )
        val lightColors = decodeThemeColors(
            sp.getString(KEY_LIGHT_COLORS_JSON, null),
            ThemeColorSet.DEFAULT_LIGHT,
        )
        val refreshName = sp.getString(KEY_REFRESH_RATE, RefreshRateOption.DEFAULT.name)
        val refreshRate = RefreshRateOption.entries.firstOrNull { it.name == refreshName }
            ?: RefreshRateOption.DEFAULT
        val autoOpen = sp.getBoolean(KEY_AUTO_OPEN_INTEGRATED, false)
        val tvBrandName = sp.getString(KEY_TV_BRAND, TvBrandPreset.PANASONIC.name)
        val tvBrand = TvBrandPreset.entries.firstOrNull { it.name == tvBrandName }
            ?: TvBrandPreset.PANASONIC
        val boxBrandName = sp.getString(KEY_BOX_BRAND, BoxBrandPreset.GOOGLE_TV.name)
        val boxBrand = BoxBrandPreset.entries.firstOrNull { it.name == boxBrandName }
            ?: BoxBrandPreset.GOOGLE_TV
        val defaultBoxTransport = if (boxBrand.supportsWifi) {
            TransportMode.WIFI
        } else {
            TransportMode.IR
        }
        val boxTransportName = sp.getString(KEY_BOX_TRANSPORT, defaultBoxTransport.name)
        val boxTransport = TransportMode.entries.firstOrNull { it.name == boxTransportName }
            ?.let { if (!boxBrand.supportsWifi) TransportMode.IR else it }
            ?: defaultBoxTransport
        val defaultTvTransport = if (tvBrand.supportsWifi) {
            TransportMode.WIFI
        } else {
            TransportMode.IR
        }
        val tvTransportName = sp.getString(KEY_TV_TRANSPORT, defaultTvTransport.name)
        val tvTransport = TransportMode.entries.firstOrNull { it.name == tvTransportName }
            ?.let { if (!tvBrand.supportsWifi) TransportMode.IR else it }
            ?: defaultTvTransport
        val appLanguageName = sp.getString(KEY_APP_LANGUAGE, AppLanguage.ZH_TW.name)
        val appLanguage = AppLanguage.entries.firstOrNull { it.name == appLanguageName }
            ?: AppLanguage.ZH_TW
        val updateChannelName = sp.getString(KEY_UPDATE_CHANNEL, UpdateChannel.STABLE.name)
        val updateChannel = UpdateChannel.entries.firstOrNull { it.name == updateChannelName }
            ?: UpdateChannel.STABLE
        val selectedTvInput = sp.getString(KEY_SELECTED_TV_INPUT, "hdmi1")?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "hdmi1"

        return IntegratedRemoteSettings(
            boxHost = host,
            boxName = name,
            tvHost = tvHost,
            hdmiSwitchMode = mode,
            tvReturnAction = returnAction,
            macroAvDownSteps = steps,
            macroStepDelayMs = stepDelay,
            macroLaunchDelayMs = launchDelay,
            volumeKeysControlTvIr = volumeTvIr,
            shortcuts = shortcuts,
            tvShortcuts = tvShortcuts,
            tvSmartShortcuts = tvSmartShortcuts,
            appAccounts = appAccounts,
            useDarkTheme = useDarkTheme,
            darkColors = darkColors,
            lightColors = lightColors,
            refreshRate = refreshRate,
            autoOpenIntegrated = autoOpen,
            tvBrand = tvBrand,
            boxBrand = boxBrand,
            boxTransport = boxTransport,
            tvTransport = tvTransport,
            appLanguage = appLanguage,
            updateChannel = updateChannel,
            selectedTvInputCodeId = selectedTvInput,
        )
    }

    fun save(context: Context, settings: IntegratedRemoteSettings) {
        prefs(context).edit()
            .putString(KEY_BOX_HOST, settings.boxHost.trim())
            .putString(KEY_BOX_NAME, settings.boxName.trim().ifEmpty { DEFAULT_BOX_NAME })
            .putString(KEY_TV_HOST, settings.tvHost.trim())
            .putString(KEY_HDMI_MODE, settings.hdmiSwitchMode.name)
            .putString(KEY_TV_RETURN_ACTION, settings.tvReturnAction.name)
            .putInt(KEY_MACRO_AV_DOWN_STEPS, settings.macroAvDownSteps.coerceIn(0, 10))
            .putLong(KEY_MACRO_STEP_DELAY_MS, settings.macroStepDelayMs.coerceIn(100L, 3000L))
            .putLong(KEY_MACRO_LAUNCH_DELAY_MS, settings.macroLaunchDelayMs.coerceIn(0L, 5000L))
            .putBoolean(KEY_VOLUME_KEYS_TV_IR, settings.volumeKeysControlTvIr)
            .putString(KEY_SHORTCUTS_JSON, encodeShortcuts(settings.shortcuts))
            .putBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, true)
            .putString(KEY_TV_SHORTCUTS_JSON, encodeTvShortcuts(settings.tvShortcuts))
            .putString(KEY_TV_SMART_SHORTCUTS_JSON, encodeShortcuts(settings.tvSmartShortcuts))
            .putString(KEY_APP_ACCOUNTS_JSON, encodeAppAccounts(settings.appAccounts))
            .putBoolean(KEY_USE_DARK_THEME, settings.useDarkTheme)
            .putString(KEY_DARK_COLORS_JSON, encodeThemeColors(settings.darkColors))
            .putString(KEY_LIGHT_COLORS_JSON, encodeThemeColors(settings.lightColors))
            .putString(KEY_REFRESH_RATE, settings.refreshRate.name)
            .putBoolean(KEY_AUTO_OPEN_INTEGRATED, settings.autoOpenIntegrated)
            .putString(KEY_TV_BRAND, settings.tvBrand.name)
            .putString(KEY_BOX_BRAND, settings.boxBrand.name)
            .putString(KEY_BOX_TRANSPORT, settings.boxTransport.name)
            .putString(KEY_TV_TRANSPORT, settings.tvTransport.name)
            .putString(KEY_APP_LANGUAGE, settings.appLanguage.name)
            .putString(KEY_UPDATE_CHANNEL, settings.updateChannel.name)
            .putString(KEY_SELECTED_TV_INPUT, settings.selectedTvInputCodeId)
            .apply()
    }

    private fun decodeShortcuts(jsonStr: String?, fallback: List<AppShortcut>): List<AppShortcut> {
        if (jsonStr.isNullOrBlank()) return fallback
        return try {
            val arr = JSONArray(jsonStr)
            val result = mutableListOf<AppShortcut>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id").trim()
                val label = obj.optString("label").trim()
                val link = obj.optString("appLink").trim()
                val isBuiltIn = obj.optBoolean("isBuiltIn", false)
                val iconKey = obj.optString("iconKey").trim().ifEmpty { id }
                if (id.isNotEmpty() && label.isNotEmpty() && link.isNotEmpty()) {
                    result.add(
                        AppShortcut(
                            id = id,
                            label = label,
                            appLink = link,
                            isBuiltIn = isBuiltIn,
                            iconKey = iconKey,
                        ),
                    )
                }
            }
            if (result.isEmpty()) fallback else result
        } catch (_: Exception) {
            fallback
        }
    }

    private fun encodeShortcuts(shortcuts: List<AppShortcut>): String {
        val arr = JSONArray()
        for (item in shortcuts) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("label", item.label)
                    put("appLink", item.appLink)
                    put("isBuiltIn", item.isBuiltIn)
                    put("iconKey", item.iconKey)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeTvShortcuts(jsonStr: String?): List<TvShortcut> {
        if (jsonStr == null) return DEFAULT_TV_SHORTCUTS
        if (jsonStr.isBlank()) return DEFAULT_TV_SHORTCUTS
        return try {
            val arr = JSONArray(jsonStr)
            val result = mutableListOf<TvShortcut>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id").trim()
                val codeId = obj.optString("codeId").trim()
                val label = obj.optString("label").trim()
                if (id.isNotEmpty() && codeId.isNotEmpty() && label.isNotEmpty()) {
                    result.add(TvShortcut(id = id, codeId = codeId, label = label))
                }
            }
            result
        } catch (_: Exception) {
            DEFAULT_TV_SHORTCUTS
        }
    }

    private fun encodeTvShortcuts(shortcuts: List<TvShortcut>): String {
        val arr = JSONArray()
        for (item in shortcuts) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("codeId", item.codeId)
                    put("label", item.label)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeAppAccounts(jsonStr: String?): Map<String, AppAccountRecord> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONObject(jsonStr)
            val map = mutableMapOf<String, AppAccountRecord>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val obj = root.optJSONObject(k) ?: continue
                map[k] = AppAccountRecord(
                    signedIn = obj.optBoolean("signedIn", false),
                    account = obj.optString("account", "").trim(),
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeAppAccounts(accounts: Map<String, AppAccountRecord>): String {
        val root = JSONObject()
        accounts.forEach { (id, record) ->
            root.put(
                id,
                JSONObject().apply {
                    put("signedIn", record.signedIn)
                    put("account", record.account)
                },
            )
        }
        return root.toString()
    }

    private fun decodeThemeColors(jsonStr: String?, fallback: ThemeColorSet): ThemeColorSet {
        if (jsonStr.isNullOrBlank()) return fallback
        return try {
            val obj = JSONObject(jsonStr)
            ThemeColorSet(
                bgHex = normalizeHexOrNull(obj.optString("bgHex")) ?: fallback.bgHex,
                cardHex = normalizeHexOrNull(obj.optString("cardHex")) ?: fallback.cardHex,
                textHex = normalizeHexOrNull(obj.optString("textHex")) ?: fallback.textHex,
                accentHex = normalizeHexOrNull(obj.optString("accentHex")) ?: fallback.accentHex,
            )
        } catch (_: Exception) {
            fallback
        }
    }

    private fun encodeThemeColors(colors: ThemeColorSet): String = JSONObject().apply {
        put("bgHex", colors.bgHex)
        put("cardHex", colors.cardHex)
        put("textHex", colors.textHex)
        put("accentHex", colors.accentHex)
    }.toString()

    fun normalizeHexOrNull(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val clean = raw.trim().removePrefix("#")
        val full = when (clean.length) {
            3 -> clean.map { "$it$it" }.joinToString("")
            6 -> clean
            else -> return null
        }
        return if (full.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            "#${full.uppercase()}"
        } else {
            null
        }
    }
}
