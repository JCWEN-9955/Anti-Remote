package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.infrared.RemoteKey

/** Names of keys and shortcuts. Names the user typed are never translated. */
object RemoteI18n {
    private val KEY_LABELS: Map<RemoteKey, L> = mapOf(
        RemoteKey.HOME to L("電視主頁", "电视主页", "TV Home"),
        RemoteKey.TV_YOUTUBE to L("電視 YouTube", "电视 YouTube", "YouTube"),
        RemoteKey.TV_NETFLIX to L.same("Netflix"),
        RemoteKey.DIGITAL_TV to L("數位 TV", "数字电视", "Digital TV"),
        RemoteKey.APPS to L("電視 Apps", "电视应用", "TV Apps"),
        RemoteKey.HDMI1 to L.same("HDMI 1"),
        RemoteKey.HDMI2 to L.same("HDMI 2"),
        RemoteKey.HDMI3 to L.same("HDMI 3"),
        RemoteKey.HDMI4 to L.same("HDMI 4"),
        RemoteKey.GUIDE to L("節目表", "节目表", "Guide"),
        RemoteKey.TOOLS to L("工具選單", "工具菜单", "Tools"),
        RemoteKey.INFO to L("資訊", "信息", "Info"),
        RemoteKey.SLEEP to L("睡眠定時", "睡眠定时", "Sleep"),
        RemoteKey.INPUT to L("輸入源", "输入源", "Input"),
        RemoteKey.EXIT to L("離開", "退出", "Exit"),
        RemoteKey.POWER to L("電源", "电源", "Power"),
        RemoteKey.POWER_ON to L("開機", "开机", "Power on"),
        RemoteKey.POWER_OFF to L("關機", "关机", "Power off"),
        RemoteKey.UP to L("上", "上", "Up"),
        RemoteKey.DOWN to L("下", "下", "Down"),
        RemoteKey.LEFT to L("左", "左", "Left"),
        RemoteKey.RIGHT to L("右", "右", "Right"),
        RemoteKey.OK to L.same("OK"),
        RemoteKey.BACK to L("返回", "返回", "Back"),
        RemoteKey.MENU to L("選單", "菜单", "Menu"),
        RemoteKey.VOLUME_UP to L("音量＋", "音量＋", "Volume up"),
        RemoteKey.VOLUME_DOWN to L("音量－", "音量－", "Volume down"),
        RemoteKey.MUTE to L("靜音", "静音", "Mute"),
        RemoteKey.CHANNEL_UP to L("頻道＋", "频道＋", "Channel up"),
        RemoteKey.CHANNEL_DOWN to L("頻道－", "频道－", "Channel down"),
        RemoteKey.RED to L("紅", "红", "Red"),
        RemoteKey.GREEN to L("綠", "绿", "Green"),
        RemoteKey.YELLOW to L("黃", "黄", "Yellow"),
        RemoteKey.BLUE to L("藍", "蓝", "Blue"),
        RemoteKey.PLAY_PAUSE to L("播放／暫停", "播放／暂停", "Play / pause"),
        RemoteKey.REWIND to L("倒轉", "快退", "Rewind"),
        RemoteKey.FAST_FORWARD to L("快轉", "快进", "Fast forward"),
    )

    /** Default names written by earlier versions. */
    private val LEGACY_DEFAULTS: Map<RemoteKey, Set<String>> = mapOf(
        RemoteKey.HOME to setOf("電視主頁 Home", "電視主頁 (Home)"),
        RemoteKey.DIGITAL_TV to setOf("數位電視 TV", "數位電視 (TV)"),
        RemoteKey.TV_YOUTUBE to setOf("電視內建 YouTube"),
        RemoteKey.TV_NETFLIX to setOf("電視 Netflix"),
        RemoteKey.INFO to setOf("資訊 Info"),
        RemoteKey.GUIDE to setOf("節目表 Guide", "節目表 (Guide)"),
        RemoteKey.TOOLS to setOf("V.Tools", "VIERA Tools"),
        RemoteKey.SLEEP to setOf("睡眠"),
        RemoteKey.INPUT to setOf("輸入源 AV", "输入源 AV", "Input AV", "輸入源 (AV)"),
        RemoteKey.EXIT to setOf("離開 Exit", "退出 Exit"),
    )

    private val PILL_LABELS: Map<String, L> = mapOf(
        "bahamut" to L("動畫瘋", "动画疯", "AniGamer"),
        "iqiyi" to L("愛奇藝", "爱奇艺", "iQIYI"),
        "friday" to L("friDay 影音", "friDay 影音", "friDay Video"),
        "livetv" to L("第四台", "有线电视", "Cable TV"),
    )

    /** Keys that only Wi-Fi TVs have. */
    private val WIFI_KEY_LABELS: Map<String, L> = mapOf(
        "KEYCODE_TV_POWER" to L("電視電源", "电视电源", "TV power"),
        "KEYCODE_SETTINGS" to L("設定", "设置", "Settings"),
        "KEYCODE_APP_SWITCH" to L("最近的 App", "最近的应用", "Recent apps"),
        "KEYCODE_MEDIA_PLAY" to L("播放", "播放", "Play"),
        "KEYCODE_MEDIA_PAUSE" to L("暫停", "暂停", "Pause"),
        "KEYCODE_MEDIA_STOP" to L("停止", "停止", "Stop"),
        "KEYCODE_MEDIA_PREVIOUS" to L("上一個", "上一个", "Previous"),
        "KEYCODE_MEDIA_NEXT" to L("下一個", "下一个", "Next"),
        "KEYCODE_VOICE_ASSIST" to L("語音助理", "语音助手", "Assistant"),
        "KEYCODE_SEARCH" to L("搜尋", "搜索", "Search"),
        "KEYCODE_CAPTIONS" to L("字幕", "字幕", "Captions"),
        "ACTION_KEYBOARD" to L("打字", "打字", "Type"),
    )

    fun wifiKeyLabel(keyCodeName: String): L? = WIFI_KEY_LABELS[keyCodeName]

    fun keyLabel(key: RemoteKey): L = KEY_LABELS[key] ?: L.same(key.id.removePrefix("digit_"))

    fun localizedTvShortcutLabel(shortcut: TvShortcut, lang: ResolvedLang): String {
        val key = RemoteKey.fromId(shortcut.codeId) ?: return shortcut.label
        val label = keyLabel(key)
        val isDefault = shortcut.label in setOf(label.tw, label.cn, label.en) ||
            shortcut.label in LEGACY_DEFAULTS[key].orEmpty()
        return if (isDefault) label.of(lang) else shortcut.label
    }

    fun localizedBoxPillLabel(iconKey: String, fallback: String, lang: ResolvedLang): String =
        PILL_LABELS[iconKey]?.of(lang) ?: fallback
}
