package com.monuk7735.nope.remote.integrated

import android.content.Context
import android.content.SharedPreferences
import com.monuk7735.nope.remote.infrared.RemoteKey
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads and writes [IntegratedRemoteSettings]. Keys and value formats are shared with every
 * released version, so existing setups survive an update. App code should use [SettingsStore].
 */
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
    private const val KEY_FOLLOW_SYSTEM_THEME = "follow_system_theme"
    private const val KEY_DYNAMIC_COLORS = "use_dynamic_colors"
    private const val KEY_DARK_COLORS_JSON = "dark_theme_colors_json"
    private const val KEY_LIGHT_COLORS_JSON = "light_theme_colors_json"
    private const val KEY_REFRESH_RATE = "refresh_rate_option"
    private const val KEY_AUTO_OPEN_INTEGRATED = "auto_open_integrated"
    private const val KEY_TV_BRAND = "tv_brand_preset"
    private const val KEY_BOX_BRAND = "box_brand_preset"
    private const val KEY_BOX_TRANSPORT = "box_transport_mode"
    private const val KEY_TV_TRANSPORT = "tv_transport_mode"
    private const val KEY_BOX_IR_REMOTE = "box_ir_remote_id"
    private const val KEY_TV_IR_REMOTE = "tv_ir_remote_id"
    private const val KEY_BOX_INPUT = "box_input_code_id"
    private const val KEY_APP_LANGUAGE = "app_language"
    private const val KEY_UPDATE_CHANNEL = "update_channel"
    private const val KEY_SELECTED_TV_INPUT = "selected_tv_input_code_id"
    private const val KEY_MIGRATED_LIVETV_SHORTCUT = "migrated_livetv_shortcut_v1"

    const val DEFAULT_BOX_NAME = "Google TV"

    val MACRO_STEPS_RANGE = 0..10
    val MACRO_STEP_DELAY_RANGE = 100L..3000L
    val MACRO_LAUNCH_DELAY_RANGE = 0L..5000L

    val LIVETV_SHORTCUT = AppShortcut("livetv", "第四台", "keycode://KEYCODE_TV", isBuiltIn = true)

    val DEFAULT_SHORTCUTS = listOf(
        AppShortcut("nuvio", "Nuvio", "nuvio://", isBuiltIn = true),
        AppShortcut("youtube", "YouTube", "https://www.youtube.com", isBuiltIn = true),
        AppShortcut("spotify", "Spotify", "spotify://", isBuiltIn = true),
        LIVETV_SHORTCUT,
    )

    val DEFAULT_TV_SHORTCUTS = listOf(
        TvShortcut("t1", "home", "電視主頁"),
        TvShortcut("t2", "tv_youtube", "電視 YouTube"),
        TvShortcut("t3", "input_tv_digital", "數位 TV"),
        TvShortcut("t4", "apps", "電視 Apps"),
    )

    val DEFAULT_TV_SMART_SHORTCUTS = listOf(
        AppShortcut("youtube", "YouTube", "https://www.youtube.com", isBuiltIn = true),
        AppShortcut("netflix", "Netflix", "netflix://"),
        AppShortcut("disneyplus", "Disney+", "https://www.disneyplus.com"),
        AppShortcut("spotify", "Spotify", "spotify://", isBuiltIn = true),
    )

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): IntegratedRemoteSettings {
        val sp = prefs(context)
        val defaults = IntegratedRemoteSettings()
        val tvBrand = sp.enum(KEY_TV_BRAND, defaults.tvBrand)
        val boxBrand = sp.enum(KEY_BOX_BRAND, defaults.boxBrand)

        return IntegratedRemoteSettings(
            boxHost = sp.text(KEY_BOX_HOST),
            boxName = sp.text(KEY_BOX_NAME).ifEmpty { DEFAULT_BOX_NAME },
            tvHost = sp.text(KEY_TV_HOST),
            hdmiSwitchMode = sp.enum(KEY_HDMI_MODE, defaults.hdmiSwitchMode),
            tvReturnAction = sp.enum(KEY_TV_RETURN_ACTION, defaults.tvReturnAction),
            macroAvDownSteps = sp.getInt(KEY_MACRO_AV_DOWN_STEPS, defaults.macroAvDownSteps)
                .coerceIn(MACRO_STEPS_RANGE),
            macroStepDelayMs = sp.getLong(KEY_MACRO_STEP_DELAY_MS, defaults.macroStepDelayMs)
                .coerceIn(MACRO_STEP_DELAY_RANGE),
            macroLaunchDelayMs = sp.getLong(KEY_MACRO_LAUNCH_DELAY_MS, defaults.macroLaunchDelayMs)
                .coerceIn(MACRO_LAUNCH_DELAY_RANGE),
            volumeKeysControlTvIr = sp.getBoolean(KEY_VOLUME_KEYS_TV_IR, true),
            shortcuts = loadBoxShortcuts(sp),
            tvShortcuts = decodeTvShortcuts(sp.getString(KEY_TV_SHORTCUTS_JSON, null)),
            tvSmartShortcuts = decodeShortcuts(
                sp.getString(KEY_TV_SMART_SHORTCUTS_JSON, null),
                DEFAULT_TV_SMART_SHORTCUTS,
            ),
            appAccounts = decodeAppAccounts(sp.getString(KEY_APP_ACCOUNTS_JSON, null)),
            useDarkTheme = sp.getBoolean(KEY_USE_DARK_THEME, defaults.useDarkTheme),
            followSystemTheme = sp.getBoolean(KEY_FOLLOW_SYSTEM_THEME, false),
            useDynamicColors = sp.getBoolean(KEY_DYNAMIC_COLORS, false),
            darkColors = decodeThemeColors(
                sp.getString(KEY_DARK_COLORS_JSON, null),
                ThemeColorSet.DEFAULT_DARK,
            ),
            lightColors = decodeThemeColors(
                sp.getString(KEY_LIGHT_COLORS_JSON, null),
                ThemeColorSet.DEFAULT_LIGHT,
            ),
            refreshRate = sp.enum(KEY_REFRESH_RATE, defaults.refreshRate),
            autoOpenIntegrated = sp.getBoolean(KEY_AUTO_OPEN_INTEGRATED, false),
            tvBrand = tvBrand,
            boxBrand = boxBrand,
            boxTransport = transport(sp, KEY_BOX_TRANSPORT, boxBrand.supportsWifi),
            tvTransport = transport(sp, KEY_TV_TRANSPORT, tvBrand.supportsWifi),
            boxIrRemoteId = sp.getInt(KEY_BOX_IR_REMOTE, 0),
            tvIrRemoteId = sp.getInt(KEY_TV_IR_REMOTE, 0),
            boxInputCodeId = sp.text(KEY_BOX_INPUT).ifEmpty { RemoteKey.HDMI1.id },
            appLanguage = sp.enum(KEY_APP_LANGUAGE, defaults.appLanguage),
            updateChannel = sp.enum(KEY_UPDATE_CHANNEL, defaults.updateChannel),
            selectedTvInputCodeId = sp.text(KEY_SELECTED_TV_INPUT).ifEmpty { RemoteKey.HDMI1.id },
        )
    }

    fun save(context: Context, settings: IntegratedRemoteSettings) {
        prefs(context).edit()
            .putString(KEY_BOX_HOST, settings.boxHost.trim())
            .putString(KEY_BOX_NAME, settings.boxName.trim().ifEmpty { DEFAULT_BOX_NAME })
            .putString(KEY_TV_HOST, settings.tvHost.trim())
            .putString(KEY_HDMI_MODE, settings.hdmiSwitchMode.name)
            .putString(KEY_TV_RETURN_ACTION, settings.tvReturnAction.name)
            .putInt(KEY_MACRO_AV_DOWN_STEPS, settings.macroAvDownSteps.coerceIn(MACRO_STEPS_RANGE))
            .putLong(
                KEY_MACRO_STEP_DELAY_MS,
                settings.macroStepDelayMs.coerceIn(MACRO_STEP_DELAY_RANGE),
            )
            .putLong(
                KEY_MACRO_LAUNCH_DELAY_MS,
                settings.macroLaunchDelayMs.coerceIn(MACRO_LAUNCH_DELAY_RANGE),
            )
            .putBoolean(KEY_VOLUME_KEYS_TV_IR, settings.volumeKeysControlTvIr)
            .putString(KEY_SHORTCUTS_JSON, encodeShortcuts(settings.shortcuts))
            .putBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, true)
            .putString(KEY_TV_SHORTCUTS_JSON, encodeTvShortcuts(settings.tvShortcuts))
            .putString(KEY_TV_SMART_SHORTCUTS_JSON, encodeShortcuts(settings.tvSmartShortcuts))
            .putString(KEY_APP_ACCOUNTS_JSON, encodeAppAccounts(settings.appAccounts))
            .putBoolean(KEY_USE_DARK_THEME, settings.useDarkTheme)
            .putBoolean(KEY_FOLLOW_SYSTEM_THEME, settings.followSystemTheme)
            .putBoolean(KEY_DYNAMIC_COLORS, settings.useDynamicColors)
            .putString(KEY_DARK_COLORS_JSON, encodeThemeColors(settings.darkColors))
            .putString(KEY_LIGHT_COLORS_JSON, encodeThemeColors(settings.lightColors))
            .putString(KEY_REFRESH_RATE, settings.refreshRate.name)
            .putBoolean(KEY_AUTO_OPEN_INTEGRATED, settings.autoOpenIntegrated)
            .putString(KEY_TV_BRAND, settings.tvBrand.name)
            .putString(KEY_BOX_BRAND, settings.boxBrand.name)
            .putString(KEY_BOX_TRANSPORT, settings.boxTransport.name)
            .putString(KEY_TV_TRANSPORT, settings.tvTransport.name)
            .putInt(KEY_BOX_IR_REMOTE, settings.boxIrRemoteId)
            .putInt(KEY_TV_IR_REMOTE, settings.tvIrRemoteId)
            .putString(KEY_BOX_INPUT, settings.boxInputCodeId)
            .putString(KEY_APP_LANGUAGE, settings.appLanguage.name)
            .putString(KEY_UPDATE_CHANNEL, settings.updateChannel.name)
            .putString(KEY_SELECTED_TV_INPUT, settings.selectedTvInputCodeId)
            .apply()
    }

    private fun SharedPreferences.text(key: String): String = getString(key, null)?.trim().orEmpty()

    private inline fun <reified T : Enum<T>> SharedPreferences.enum(key: String, default: T): T {
        val name = getString(key, null) ?: return default
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }

    private fun transport(sp: SharedPreferences, key: String, supportsWifi: Boolean) =
        if (supportsWifi) sp.enum(key, TransportMode.WIFI) else TransportMode.IR

    /** Adds the live TV shortcut once to setups from before it existed. */
    private fun loadBoxShortcuts(sp: SharedPreferences): List<AppShortcut> {
        val shortcuts = decodeShortcuts(sp.getString(KEY_SHORTCUTS_JSON, null), DEFAULT_SHORTCUTS)
        val isMigrated = !sp.contains(KEY_SHORTCUTS_JSON) ||
            sp.getBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, false)
        if (isMigrated) return shortcuts

        val migrated = if (shortcuts.any { it.id == LIVETV_SHORTCUT.id }) {
            shortcuts
        } else {
            shortcuts + LIVETV_SHORTCUT
        }
        sp.edit()
            .putString(KEY_SHORTCUTS_JSON, encodeShortcuts(migrated))
            .putBoolean(KEY_MIGRATED_LIVETV_SHORTCUT, true)
            .apply()
        return migrated
    }

    private inline fun <T : Any> decodeList(json: String, decode: (JSONObject) -> T?): List<T>? =
        runCatching {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { decode(array.getJSONObject(it)) }
        }.getOrNull()

    private fun decodeShortcuts(json: String?, fallback: List<AppShortcut>): List<AppShortcut> {
        if (json.isNullOrBlank()) return fallback
        return decodeList(json) { item ->
            val id = item.optString("id").trim()
            val label = item.optString("label").trim()
            val link = item.optString("appLink").trim()
            if (id.isEmpty() || label.isEmpty() || link.isEmpty()) {
                null
            } else {
                AppShortcut(
                    id = id,
                    label = label,
                    appLink = link,
                    isBuiltIn = item.optBoolean("isBuiltIn", false),
                    iconKey = item.optString("iconKey").trim().ifEmpty { id },
                )
            }
        }?.distinctBy { it.id } ?: fallback
    }

    private fun encodeShortcuts(shortcuts: List<AppShortcut>): String = JSONArray(
        shortcuts.map {
            JSONObject()
                .put("id", it.id)
                .put("label", it.label)
                .put("appLink", it.appLink)
                .put("isBuiltIn", it.isBuiltIn)
                .put("iconKey", it.iconKey)
        },
    ).toString()

    private fun decodeTvShortcuts(json: String?): List<TvShortcut> {
        if (json.isNullOrBlank()) return DEFAULT_TV_SHORTCUTS
        return decodeList(json) { item ->
            val id = item.optString("id").trim()
            val codeId = item.optString("codeId").trim()
            val label = item.optString("label").trim()
            if (id.isEmpty() || codeId.isEmpty() || label.isEmpty()) {
                null
            } else {
                TvShortcut(id, codeId, label)
            }
        }?.distinctBy { it.id } ?: DEFAULT_TV_SHORTCUTS
    }

    private fun encodeTvShortcuts(shortcuts: List<TvShortcut>): String = JSONArray(
        shortcuts.map {
            JSONObject().put("id", it.id).put("codeId", it.codeId).put("label", it.label)
        },
    ).toString()

    private fun decodeAppAccounts(json: String?): Map<String, AppAccountRecord> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(json)
            buildMap {
                for (key in root.keys()) {
                    val record = root.optJSONObject(key) ?: continue
                    put(
                        key,
                        AppAccountRecord(
                            signedIn = record.optBoolean("signedIn", false),
                            account = record.optString("account").trim(),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeAppAccounts(accounts: Map<String, AppAccountRecord>): String =
        JSONObject().apply {
            accounts.forEach { (id, record) ->
                put(
                    id,
                    JSONObject().put("signedIn", record.signedIn).put("account", record.account),
                )
            }
        }.toString()

    private fun decodeThemeColors(json: String?, fallback: ThemeColorSet): ThemeColorSet {
        if (json.isNullOrBlank()) return fallback
        return runCatching {
            val item = JSONObject(json)
            fun color(name: String, default: String) =
                normalizeHexOrNull(item.optString(name)) ?: default
            ThemeColorSet(
                bgHex = color("bgHex", fallback.bgHex),
                cardHex = color("cardHex", fallback.cardHex),
                textHex = color("textHex", fallback.textHex),
                accentHex = color("accentHex", fallback.accentHex),
            )
        }.getOrDefault(fallback)
    }

    private fun encodeThemeColors(colors: ThemeColorSet): String = JSONObject()
        .put("bgHex", colors.bgHex)
        .put("cardHex", colors.cardHex)
        .put("textHex", colors.textHex)
        .put("accentHex", colors.accentHex)
        .toString()

    /** Returns `#RRGGBB` in upper case, or null when [raw] is not a color. */
    fun normalizeHexOrNull(raw: String?): String? {
        val digits = raw?.trim()?.removePrefix("#") ?: return null
        val full = if (digits.length == 3) digits.map { "$it$it" }.joinToString("") else digits
        val isValid = full.length == 6 &&
            full.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
        return if (isValid) "#${full.uppercase()}" else null
    }
}
