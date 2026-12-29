package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.infrared.RemoteKey

/** How the TV is switched to the box. */
enum class HdmiSwitchMode { DISCRETE_HDMI1, MACRO_AV_STEPS }

/** What the TV receives when the user switches back to it. */
enum class TvReturnAction(val key: RemoteKey) {
    HOME(RemoteKey.HOME),
    TV_YOUTUBE(RemoteKey.TV_YOUTUBE),
    INPUT_TV_DIGITAL(RemoteKey.DIGITAL_TV),
    APPS(RemoteKey.APPS),
    EXIT(RemoteKey.EXIT),
    INPUT_AV(RemoteKey.INPUT),
}

data class AppShortcut(
    val id: String,
    val label: String,
    val appLink: String,
    val isBuiltIn: Boolean = false,
    val iconKey: String = id,
) {
    val isLiveTv: Boolean get() = id == "livetv" || iconKey == "livetv"
}

data class TvShortcut(val id: String, val codeId: String, val label: String)

data class AppAccountRecord(val signedIn: Boolean = false, val account: String = "")

data class ThemeColorSet(
    val bgHex: String,
    val cardHex: String,
    val textHex: String,
    val accentHex: String,
) {
    companion object {
        val DEFAULT_DARK = ThemeColorSet("#000000", "#18181A", "#F4F2EC", "#F1ECDF")
        val DEFAULT_LIGHT = ThemeColorSet("#FFFFFF", "#F2F1ED", "#17171A", "#1D1D21")
    }
}

enum class RefreshRateOption(val targetHz: Float) {
    DEFAULT(0f),
    HZ_60(60f),
    HZ_90(90f),
    HZ_120(120f),
    HZ_144(144f),
}

enum class TransportMode { WIFI, IR }

enum class AppLanguage { SYSTEM, ZH_TW, ZH_CN, EN }

enum class UpdateChannel { STABLE, BETA }

data class IntegratedRemoteSettings(
    val boxHost: String = "",
    val boxName: String = IntegratedRemotePrefs.DEFAULT_BOX_NAME,
    val tvHost: String = "",
    val hdmiSwitchMode: HdmiSwitchMode = HdmiSwitchMode.DISCRETE_HDMI1,
    val tvReturnAction: TvReturnAction = TvReturnAction.HOME,
    val macroAvDownSteps: Int = 1,
    val macroStepDelayMs: Long = 450L,
    val macroLaunchDelayMs: Long = 350L,
    /** Volume keys of the phone: true controls the TV, false the box. */
    val volumeKeysControlTvIr: Boolean = true,
    val shortcuts: List<AppShortcut> = IntegratedRemotePrefs.DEFAULT_SHORTCUTS,
    val tvShortcuts: List<TvShortcut> = IntegratedRemotePrefs.DEFAULT_TV_SHORTCUTS,
    val tvSmartShortcuts: List<AppShortcut> = IntegratedRemotePrefs.DEFAULT_TV_SMART_SHORTCUTS,
    val appAccounts: Map<String, AppAccountRecord> = emptyMap(),
    val useDarkTheme: Boolean = true,
    /** Overrides [useDarkTheme] with the setting of the system. */
    val followSystemTheme: Boolean = false,
    /** Takes the colors from the wallpaper instead of [darkColors] and [lightColors]. */
    val useDynamicColors: Boolean = false,
    val darkColors: ThemeColorSet = ThemeColorSet.DEFAULT_DARK,
    val lightColors: ThemeColorSet = ThemeColorSet.DEFAULT_LIGHT,
    val refreshRate: RefreshRateOption = RefreshRateOption.DEFAULT,
    /** Not used any more. Kept so that the stored value survives a downgrade. */
    val autoOpenIntegrated: Boolean = false,
    val tvBrand: TvBrandPreset = TvBrandPreset.PANASONIC,
    val boxBrand: BoxBrandPreset = BoxBrandPreset.GOOGLE_TV,
    val boxTransport: TransportMode = TransportMode.WIFI,
    val tvTransport: TransportMode = TransportMode.IR,
    /** Remotes from the IR library that replace the built-in codes, or 0. */
    val boxIrRemoteId: Int = 0,
    val tvIrRemoteId: Int = 0,
    /** The TV input the box is plugged into. */
    val boxInputCodeId: String = RemoteKey.HDMI1.id,
    val appLanguage: AppLanguage = AppLanguage.ZH_TW,
    val updateChannel: UpdateChannel = UpdateChannel.STABLE,
    val selectedTvInputCodeId: String = RemoteKey.HDMI1.id,
) {
    val boxUsesWifi: Boolean
        get() = boxBrand.supportsWifi && boxTransport == TransportMode.WIFI

    val tvUsesWifi: Boolean
        get() = tvBrand.supportsWifi && tvTransport == TransportMode.WIFI
}
