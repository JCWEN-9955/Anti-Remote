package com.monuk7735.nope.remote.integrated

import java.util.Locale

enum class ResolvedLang {
    ZH_TW,
    ZH_CN,
    EN,
}

fun resolveAppLanguage(language: AppLanguage): ResolvedLang = when (language) {
    AppLanguage.ZH_TW -> ResolvedLang.ZH_TW
    AppLanguage.ZH_CN -> ResolvedLang.ZH_CN
    AppLanguage.EN -> ResolvedLang.EN
    AppLanguage.SYSTEM -> {
        val locale = Locale.getDefault()
        val lang = locale.language.lowercase(Locale.ROOT)
        val country = locale.country.uppercase(Locale.ROOT)
        val script = locale.script.lowercase(Locale.ROOT)
        when {
            lang != "zh" -> ResolvedLang.EN
            script == "hans" || country == "CN" || country == "SG" -> ResolvedLang.ZH_CN
            else -> ResolvedLang.ZH_TW
        }
    }
}

data class RemoteStrings(
    val appTitle: String,
    val boxTab: String,
    val tvTab: String,
    val menu: String,
    val home: String,
    val back: String,
    val tvVol: String,
    val voice: String,
    val search: String,
    val input: String,
    val exit: String,
    val settings: String,
    val appearance: String,
    val themeColor: String,
    val refreshRate: String,
    val language: String,
    val langName: String,
    val connDevices: String,
    val connectedDevices: String,
    val boxBrand: String,
    val tvBrand: String,
    val ipAndAdvanced: String,
    val autoOpen: String,
    val autoOpenSub: String,
    val aboutMore: String,
    val aboutTitle: String,
    val aboutApp: String,
    val darkAmoled: String,
    val lightTheme: String,
    val connected: String,
    val connecting: String,
    val pairTap: String,
    val connFailed: String,
    val offline: String,
    val irCtrl: String,
    val irOnly: String,
    val boxWifiBadge: String,
    val boxIrBadge: String,
    val tvWifiBadge: String,
    val tvIrBadge: String,
    val boxPowerShort: String,
    val tvPowerShort: String,
    val powerMenuTitle: String,
    val boxPower: String,
    val tvPower: String,
    val bothPower: String,
    val cancel: String,
    val close: String,
    val switchedOk: String,
    val boxConnecting: String,
    val boxIrWaking: String,
    val tvIrSwitching: String,
    val tvWifiConnecting: String,
    val mutedToast: String,
    val unmutedToast: String,
    val addBoxShortcut: String,
    val addTvAppShortcut: String,
    val addTvShortcut: String,
    val editShortcuts: String,
    val doneEditing: String,
    val accountDialogSub: String,
    val signedIn: String,
    val notSignedIn: String,
    val currentAccount: String,
    val sendAccountIme: String,
    val switchAccount: String,
    val signOutRecord: String,
    val notSignedInTitle: String,
    val openOfficialLogin: String,
    val saveSignedIn: String,
    val launchTvApp: String,
    val accountPlaceholder: String,
    val accountUpdatePlaceholder: String,
    val accountNote: String,
    val irTvNoImeToast: String,
    val tvWifiNoHostStrip: String,
    val configureIp: String,
    val useIr: String,
    val boxNotPaired: String,
    val boxOffline: String,
    val pair: String,
    val reconnect: String,
    val selectInputTitle: String,
    val chooseLanguageTitle: String,
)

object RemoteI18n {
    private val ZH_TW = RemoteStrings(
        appTitle = "Anti-Remote",
        boxTab = "電視盒子",
        tvTab = "電視",
        menu = "選單",
        home = "首頁",
        back = "返回",
        tvVol = "電視音量",
        voice = "語音輸入",
        search = "打字搜尋",
        input = "輸入源",
        exit = "離開 Exit",
        settings = "設定",
        appearance = "外觀",
        themeColor = "主題顏色",
        refreshRate = "應用程式更新頻率",
        language = "系統語言",
        langName = "繁體中文",
        connDevices = "連線與裝置",
        connectedDevices = "目前連線設備",
        boxBrand = "電視盒子品牌",
        tvBrand = "電視品牌（紅外線／智慧）",
        ipAndAdvanced = "連線 IP、巨集與進階設定",
        autoOpen = "啟動時自動開啟整合遙控",
        autoOpenSub = "跳過原版遙控列表直達雙模式",
        aboutMore = "關於與其他",
        aboutTitle = "關於",
        aboutApp = "關於 Anti-Remote",
        darkAmoled = "深色主題 (AMOLED)",
        lightTheme = "淺色主題",
        connected = "已連線",
        connecting = "連線中",
        pairTap = "點此配對",
        connFailed = "連線失敗",
        offline = "未連線",
        irCtrl = "紅外線控制",
        irOnly = "純紅外線",
        boxWifiBadge = "盒子 Wi-Fi 控制",
        boxIrBadge = "盒子紅外線控制",
        tvWifiBadge = "電視 Wi-Fi 控制",
        tvIrBadge = "電視紅外線控制",
        boxPowerShort = "盒",
        tvPowerShort = "視",
        powerMenuTitle = "電源控制",
        boxPower = "電視盒子電源",
        tvPower = "電視電源",
        bothPower = "同時開關電視＋盒子",
        cancel = "取消",
        close = "關閉",
        switchedOk = "已切換 ✓",
        boxConnecting = "HDMI1 · 連線中…",
        boxIrWaking = "HDMI1 · IR 喚醒中…",
        tvIrSwitching = "IR 切換中…",
        tvWifiConnecting = "Wi-Fi 連線中…",
        mutedToast = "電視已靜音",
        unmutedToast = "已取消靜音",
        addBoxShortcut = "新增盒子 App 快捷",
        addTvAppShortcut = "新增電視 App 快捷",
        addTvShortcut = "新增電視快捷鍵",
        editShortcuts = "編輯快捷鍵",
        doneEditing = "完成編輯",
        accountDialogSub = "帳號與電視登入",
        signedIn = "已登入",
        notSignedIn = "未登入",
        currentAccount = "目前紀錄帳號",
        sendAccountIme = "一鍵傳送帳號到電視 (IME)",
        switchAccount = "切換帳號／配對",
        signOutRecord = "登出紀錄",
        notSignedInTitle = "尚未登入此應用程式",
        openOfficialLogin = "前往官方電視登入／配對頁",
        saveSignedIn = "標記為已登入並儲存帳號",
        launchTvApp = "開啟電視端 App",
        accountPlaceholder = "輸入帳號／Email（選填）",
        accountUpdatePlaceholder = "更新帳號／Email",
        accountNote = "註：因 Android TV 安全沙盒限制，遙控器無法自動讀取第三方 App 登入狀態；" +
            "此頁整合官方配對頁、本機紀錄與一鍵輸入帳號。",
        irTvNoImeToast = "純紅外線電視不支援 IME 文字輸入，請改用官方電視配對頁",
        tvWifiNoHostStrip = "尚未設定智慧電視 IP（可填 IP 連線或改用 IR）",
        configureIp = "設定 IP",
        useIr = "改用 IR",
        boxNotPaired = "盒子尚未配對本手機",
        boxOffline = "盒子目前未連線",
        pair = "配對",
        reconnect = "重連",
        selectInputTitle = "選擇輸入源",
        chooseLanguageTitle = "系統語言",
    )

    private val ZH_CN = RemoteStrings(
        appTitle = "Anti-Remote",
        boxTab = "电视盒子",
        tvTab = "电视",
        menu = "菜单",
        home = "主页",
        back = "返回",
        tvVol = "电视音量",
        voice = "语音输入",
        search = "打字搜索",
        input = "输入源",
        exit = "退出 Exit",
        settings = "设置",
        appearance = "外观",
        themeColor = "主题颜色",
        refreshRate = "应用刷新率",
        language = "系统语言",
        langName = "简体中文",
        connDevices = "连接与设备",
        connectedDevices = "当前连接设备",
        boxBrand = "电视盒子品牌",
        tvBrand = "电视品牌（红外／智能）",
        ipAndAdvanced = "连接 IP、宏与高级设置",
        autoOpen = "启动时自动打开整合遥控",
        autoOpenSub = "跳过原版遥控列表直达双模式",
        aboutMore = "关于与其他",
        aboutTitle = "关于",
        aboutApp = "关于 Anti-Remote",
        darkAmoled = "深色主题 (AMOLED)",
        lightTheme = "浅色主题",
        connected = "已连接",
        connecting = "连接中",
        pairTap = "点此配对",
        connFailed = "连接失败",
        offline = "未连接",
        irCtrl = "红外控制",
        irOnly = "纯红外线",
        boxWifiBadge = "盒子 Wi-Fi 控制",
        boxIrBadge = "盒子红外控制",
        tvWifiBadge = "电视 Wi-Fi 控制",
        tvIrBadge = "电视红外控制",
        boxPowerShort = "盒",
        tvPowerShort = "视",
        powerMenuTitle = "电源控制",
        boxPower = "电视盒子电源",
        tvPower = "电视电源",
        bothPower = "同时开关电视＋盒子",
        cancel = "取消",
        close = "关闭",
        switchedOk = "已切换 ✓",
        boxConnecting = "HDMI1 · 连接中…",
        boxIrWaking = "HDMI1 · IR 唤醒中…",
        tvIrSwitching = "IR 切换中…",
        tvWifiConnecting = "Wi-Fi 连接中…",
        mutedToast = "电视已静音",
        unmutedToast = "已取消静音",
        addBoxShortcut = "新增盒子应用快捷",
        addTvAppShortcut = "新增电视应用快捷",
        addTvShortcut = "新增电视快捷键",
        editShortcuts = "编辑快捷键",
        doneEditing = "完成编辑",
        accountDialogSub = "账号与电视登录",
        signedIn = "已登录",
        notSignedIn = "未登录",
        currentAccount = "当前记录账号",
        sendAccountIme = "一键发送账号到电视 (IME)",
        switchAccount = "切换账号／配对",
        signOutRecord = "退出记录",
        notSignedInTitle = "尚未登录此应用",
        openOfficialLogin = "前往官方电视登录／配对页",
        saveSignedIn = "标记为已登录并保存账号",
        launchTvApp = "打开电视端应用",
        accountPlaceholder = "输入账号／Email（选填）",
        accountUpdatePlaceholder = "更新账号／Email",
        accountNote = "注：受限于 Android TV 安全沙盒，遥控器无法自动读取第三方应用登录状态；" +
            "此页整合官方配对页、本地记录与一键输入账号。",
        irTvNoImeToast = "纯红外线电视不支持 IME 文字输入，请改用官方电视配对页",
        tvWifiNoHostStrip = "尚未设置智能电视 IP（可填 IP 连接或改用 IR）",
        configureIp = "设置 IP",
        useIr = "改用 IR",
        boxNotPaired = "盒子尚未配对本手机",
        boxOffline = "盒子当前未连接",
        pair = "配对",
        reconnect = "重连",
        selectInputTitle = "选择输入源",
        chooseLanguageTitle = "系统语言",
    )

    private val EN = RemoteStrings(
        appTitle = "Anti-Remote",
        boxTab = "TV Box",
        tvTab = "TV",
        menu = "Menu",
        home = "Home",
        back = "Back",
        tvVol = "TV Vol",
        voice = "Voice",
        search = "Search",
        input = "Input",
        exit = "Exit",
        settings = "Settings",
        appearance = "Appearance",
        themeColor = "Theme Color",
        refreshRate = "Refresh Rate",
        language = "Language",
        langName = "English",
        connDevices = "Connection & Devices",
        connectedDevices = "Connected Devices",
        boxBrand = "TV Box Brand",
        tvBrand = "TV Brand (IR / Smart)",
        ipAndAdvanced = "IP, Macros & Advanced",
        autoOpen = "Auto-open Remote on Launch",
        autoOpenSub = "Skip device list and launch dual-mode",
        aboutMore = "About & More",
        aboutTitle = "About",
        aboutApp = "About Anti-Remote",
        darkAmoled = "Dark (AMOLED)",
        lightTheme = "Light",
        connected = "Connected",
        connecting = "Connecting",
        pairTap = "Tap to Pair",
        connFailed = "Failed",
        offline = "Offline",
        irCtrl = "Infrared",
        irOnly = "IR Only",
        boxWifiBadge = "Box Wi-Fi",
        boxIrBadge = "Box IR",
        tvWifiBadge = "TV Wi-Fi",
        tvIrBadge = "TV IR",
        boxPowerShort = "BOX",
        tvPowerShort = "TV",
        powerMenuTitle = "Power Control",
        boxPower = "TV Box Power",
        tvPower = "TV Power",
        bothPower = "Toggle TV + Box",
        cancel = "Cancel",
        close = "Close",
        switchedOk = "Switched ✓",
        boxConnecting = "HDMI1 · Linking…",
        boxIrWaking = "HDMI1 · IR Wake…",
        tvIrSwitching = "IR Switching…",
        tvWifiConnecting = "Wi-Fi Linking…",
        mutedToast = "TV Muted",
        unmutedToast = "TV Unmuted",
        addBoxShortcut = "Add Box App Shortcut",
        addTvAppShortcut = "Add TV App Shortcut",
        addTvShortcut = "Add TV Shortcut",
        editShortcuts = "Edit shortcuts",
        doneEditing = "Done editing",
        accountDialogSub = "Account & TV Login",
        signedIn = "Signed in",
        notSignedIn = "Not signed in",
        currentAccount = "Saved account",
        sendAccountIme = "Send account to TV (IME)",
        switchAccount = "Switch account / Pair",
        signOutRecord = "Clear record",
        notSignedInTitle = "Not signed in yet",
        openOfficialLogin = "Open official TV login / pairing page",
        saveSignedIn = "Mark signed in & save account",
        launchTvApp = "Open TV App",
        accountPlaceholder = "Account / Email (optional)",
        accountUpdatePlaceholder = "Update account / Email",
        accountNote = "Note: Due to Android TV sandbox restrictions, the remote cannot auto-read " +
            "third-party sign-in status; use the official TV pairing page or one-tap IME input.",
        irTvNoImeToast = "IR-only TV does not support IME text input; " +
            "use the official TV login page",
        tvWifiNoHostStrip = "Smart TV IP not set (configure IP or switch to IR)",
        configureIp = "Set IP",
        useIr = "Use IR",
        boxNotPaired = "TV Box not paired yet",
        boxOffline = "TV Box offline",
        pair = "Pair",
        reconnect = "Reconnect",
        selectInputTitle = "Select Input Source",
        chooseLanguageTitle = "Language",
    )

    fun strings(lang: ResolvedLang): RemoteStrings = when (lang) {
        ResolvedLang.ZH_TW -> ZH_TW
        ResolvedLang.ZH_CN -> ZH_CN
        ResolvedLang.EN -> EN
    }

    private val TV_SHORTCUT_LABELS: Map<String, Triple<String, String, String>> = mapOf(
        "home" to Triple("電視主頁", "电视主页", "TV Home"),
        "tv_youtube" to Triple("電視 YouTube", "电视 YouTube", "YouTube"),
        "tv_netflix" to Triple("Netflix", "Netflix", "Netflix"),
        "input_tv_digital" to Triple("數位 TV", "数字电视", "Digital TV"),
        "apps" to Triple("電視 Apps", "电视应用", "TV Apps"),
        "hdmi1" to Triple("HDMI 1", "HDMI 1", "HDMI 1"),
        "hdmi2" to Triple("HDMI 2", "HDMI 2", "HDMI 2"),
        "hdmi3" to Triple("HDMI 3", "HDMI 3", "HDMI 3"),
        "hdmi4" to Triple("HDMI 4", "HDMI 4", "HDMI 4"),
        "guide" to Triple("節目表", "节目表", "Guide"),
        "viera_tools" to Triple("V.Tools", "V.Tools", "V.Tools"),
        "info" to Triple("資訊", "信息", "Info"),
        "sleep" to Triple("睡眠定時", "睡眠定时", "Sleep"),
        "input_av" to Triple("輸入源 AV", "输入源 AV", "Input AV"),
        "exit" to Triple("離開 Exit", "退出 Exit", "Exit"),
    )

    fun localizedTvShortcutLabel(shortcut: TvShortcut, lang: ResolvedLang): String {
        val entry = TV_SHORTCUT_LABELS[shortcut.codeId] ?: return shortcut.label
        val isDefaultLabel = shortcut.label == entry.first ||
            shortcut.label == entry.second ||
            shortcut.label == entry.third ||
            (shortcut.codeId == "home" && shortcut.label == "電視主頁 Home") ||
            (shortcut.codeId == "input_tv_digital" && shortcut.label == "數位電視 TV") ||
            (shortcut.codeId == "tv_youtube" && shortcut.label == "電視內建 YouTube") ||
            (shortcut.codeId == "info" && shortcut.label == "資訊 Info") ||
            (shortcut.codeId == "guide" && shortcut.label == "節目表 Guide")
        if (!isDefaultLabel) return shortcut.label
        return when (lang) {
            ResolvedLang.ZH_TW -> entry.first
            ResolvedLang.ZH_CN -> entry.second
            ResolvedLang.EN -> entry.third
        }
    }

    fun localizedTvCodeLabel(codeId: String, fallback: String, lang: ResolvedLang): String {
        val entry = TV_SHORTCUT_LABELS[codeId] ?: return fallback
        return when (lang) {
            ResolvedLang.ZH_TW -> entry.first
            ResolvedLang.ZH_CN -> entry.second
            ResolvedLang.EN -> entry.third
        }
    }

    fun localizedBoxPillLabel(iconKey: String, fallback: String, lang: ResolvedLang): String =
        when (iconKey) {
            "bahamut" -> when (lang) {
                ResolvedLang.ZH_TW -> "動畫瘋"
                ResolvedLang.ZH_CN -> "动画疯"
                ResolvedLang.EN -> "AniGamer"
            }
            "iqiyi" -> when (lang) {
                ResolvedLang.ZH_TW -> "愛奇藝"
                ResolvedLang.ZH_CN -> "爱奇艺"
                ResolvedLang.EN -> "iQIYI"
            }
            "friday" -> when (lang) {
                ResolvedLang.ZH_TW -> "friDay 影音"
                ResolvedLang.ZH_CN -> "friDay 影音"
                ResolvedLang.EN -> "friDay Video"
            }
            "livetv" -> when (lang) {
                ResolvedLang.ZH_TW -> "第四台"
                ResolvedLang.ZH_CN -> "有线电视"
                ResolvedLang.EN -> "Cable TV"
            }
            else -> fallback
        }

    fun localizedCategoryLabel(category: ShortcutCategory, lang: ResolvedLang): String =
        when (category) {
            ShortcutCategory.ALL -> when (lang) {
                ResolvedLang.ZH_TW -> "全部"
                ResolvedLang.ZH_CN -> "全部"
                ResolvedLang.EN -> "All"
            }
            ShortcutCategory.STREAM -> when (lang) {
                ResolvedLang.ZH_TW -> "影音串流"
                ResolvedLang.ZH_CN -> "影音流媒体"
                ResolvedLang.EN -> "Streaming"
            }
            ShortcutCategory.TW -> when (lang) {
                ResolvedLang.ZH_TW -> "台灣熱門"
                ResolvedLang.ZH_CN -> "台湾热门"
                ResolvedLang.EN -> "Taiwan"
            }
            ShortcutCategory.MEDIA -> when (lang) {
                ResolvedLang.ZH_TW -> "媒體庫"
                ResolvedLang.ZH_CN -> "媒体库"
                ResolvedLang.EN -> "Media"
            }
            ShortcutCategory.MUSIC -> when (lang) {
                ResolvedLang.ZH_TW -> "音樂"
                ResolvedLang.ZH_CN -> "音乐"
                ResolvedLang.EN -> "Music"
            }
        }
}
