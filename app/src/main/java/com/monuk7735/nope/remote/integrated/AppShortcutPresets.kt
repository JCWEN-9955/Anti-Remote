package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.infrared.PanasonicIrCode
import com.monuk7735.nope.remote.infrared.PanasonicIrCodes

enum class ShortcutCategory(val id: String, val label: String) {
    ALL("all", "全部"),
    STREAM("stream", "影音串流"),
    TW("tw", "台灣熱門"),
    MEDIA("media", "媒體庫"),
    MUSIC("music", "音樂"),
}

data class AppPreset(
    val id: String,
    val label: String,
    val appLink: String,
    val iconKey: String,
    val category: ShortcutCategory,
    val loginUrl: String,
    val loginShortUrl: String,
    val loginHint: String,
) {
    fun toShortcut(): AppShortcut = AppShortcut(
        id = id,
        label = label,
        appLink = appLink,
        isBuiltIn = id == "nuvio" || id == "youtube" || id == "spotify" || id == "livetv",
        iconKey = iconKey,
    )
}

data class AppLoginMeta(val loginUrl: String, val loginShortUrl: String, val loginHint: String)

data class ThemePresetOption(val name: String, val colors: ThemeColorSet)

object AppShortcutPresets {
    val ALL_PRESETS: List<AppPreset> = listOf(
        // 影音串流 (9)
        AppPreset(
            id = "nuvio",
            label = "Nuvio",
            appLink = "nuvio://",
            iconKey = "nuvio",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://nuvio.tv/link",
            loginShortUrl = "nuvio.tv/link",
            loginHint = "輸入 Nuvio 電視端配對碼或掃描 QR Code 同步帳號與附加元件",
        ),
        AppPreset(
            id = "youtube",
            label = "YouTube",
            appLink = "https://www.youtube.com",
            iconKey = "youtube",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.youtube.com/activate",
            loginShortUrl = "youtube.com/activate",
            loginHint = "輸入電視畫面顯示的 Google 配對碼登入",
        ),
        AppPreset(
            id = "netflix",
            label = "Netflix",
            appLink = "netflix://",
            iconKey = "netflix",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.netflix.com/tv2",
            loginShortUrl = "netflix.com/tv2",
            loginHint = "輸入電視顯示的 8 碼登入碼",
        ),
        AppPreset(
            id = "disneyplus",
            label = "Disney+",
            appLink = "https://www.disneyplus.com",
            iconKey = "disneyplus",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.disneyplus.com/begin",
            loginShortUrl = "disneyplus.com/begin",
            loginHint = "輸入電視顯示的 8 位數字碼",
        ),
        AppPreset(
            id = "primevideo",
            label = "Prime Video",
            appLink = "https://app.primevideo.com",
            iconKey = "primevideo",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.primevideo.com/mytv",
            loginShortUrl = "primevideo.com/mytv",
            loginHint = "於 Amazon 帳戶註冊此電視裝置",
        ),
        AppPreset(
            id = "appletv",
            label = "Apple TV+",
            appLink = "https://tv.apple.com",
            iconKey = "appletv",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://activate.apple.com",
            loginShortUrl = "activate.apple.com",
            loginHint = "使用 Apple ID 授權電視裝置",
        ),
        AppPreset(
            id = "max",
            label = "Max",
            appLink = "https://play.max.com",
            iconKey = "max",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.hbomax.com/auth/link",
            loginShortUrl = "hbomax.com/auth/link",
            loginHint = "輸入電視螢幕上的 6 碼代碼連結 HBO Max／Max 帳號",
        ),
        AppPreset(
            id = "twitch",
            label = "Twitch",
            appLink = "twitch://home",
            iconKey = "twitch",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.twitch.tv/activate",
            loginShortUrl = "twitch.tv/activate",
            loginHint = "輸入 Twitch 電視配對碼",
        ),
        AppPreset(
            id = "crunchyroll",
            label = "Crunchyroll",
            appLink = "https://www.crunchyroll.com",
            iconKey = "crunchyroll",
            category = ShortcutCategory.STREAM,
            loginUrl = "https://www.crunchyroll.com/activate",
            loginShortUrl = "crunchyroll.com/activate",
            loginHint = "輸入 Crunchyroll 6 碼配對碼",
        ),
        // 台灣熱門 (8)
        AppPreset(
            id = "bilibili",
            label = "Bilibili",
            appLink = "bilibili://",
            iconKey = "bilibili",
            category = ShortcutCategory.TW,
            loginUrl = "https://passport.bilibili.com/login",
            loginShortUrl = "passport.bilibili.com/login",
            loginHint = "登入 Bilibili 帳號或使用手機 App 掃描電視 QR Code",
        ),
        AppPreset(
            id = "bahamut",
            label = "動畫瘋",
            appLink = "https://ani.gamer.com.tw",
            iconKey = "bahamut",
            category = ShortcutCategory.TW,
            loginUrl = "https://user.gamer.com.tw/login.php",
            loginShortUrl = "user.gamer.com.tw/login.php",
            loginHint = "登入巴哈姆特帳號，並以手機掃描電視 QR Code 同步動畫瘋",
        ),
        AppPreset(
            id = "hamivideo",
            label = "Hami Video",
            appLink = "https://hamivideo.hinet.net",
            iconKey = "hamivideo",
            category = ShortcutCategory.TW,
            loginUrl = "https://hamivideo.hinet.net/login.do",
            loginShortUrl = "hamivideo.hinet.net/login.do",
            loginHint = "使用手機門號、中華寬頻 HN 或 MOD 帳號登入 Hami Video",
        ),
        AppPreset(
            id = "linetv",
            label = "LINE TV",
            appLink = "https://www.linetv.tw",
            iconKey = "linetv",
            category = ShortcutCategory.TW,
            loginUrl = "https://www.linetv.tw/login",
            loginShortUrl = "linetv.tw/login",
            loginHint = "登入 LINE TV 帳號，或以手機 LINE TV App 掃描電視 QR Code",
        ),
        AppPreset(
            id = "kktv",
            label = "KKTV",
            appLink = "https://www.kktv.me",
            iconKey = "kktv",
            category = ShortcutCategory.TW,
            loginUrl = "https://www.kktv.me/sunset",
            loginShortUrl = "kktv.me/sunset",
            loginHint = "KKTV 已結束營運並整合至 LINE TV，可檢視官方轉移公告",
        ),
        AppPreset(
            id = "friday",
            label = "friDay 影音",
            appLink = "https://video.friday.tw",
            iconKey = "friday",
            category = ShortcutCategory.TW,
            loginUrl = "https://video.friday.tw",
            loginShortUrl = "video.friday.tw",
            loginHint = "使用遠傳 friDay 影音會員登入，或以手機 App 取得 TV 驗證碼",
        ),
        AppPreset(
            id = "iqiyi",
            label = "愛奇藝",
            appLink = "https://www.iq.com",
            iconKey = "iqiyi",
            category = ShortcutCategory.TW,
            loginUrl = "https://www.iq.com",
            loginShortUrl = "iq.com",
            loginHint = "登入愛奇藝帳號，或以手機愛奇藝 App 掃描電視 QR Code",
        ),
        AppPreset(
            id = "myvideo",
            label = "MyVideo",
            appLink = "https://www.myvideo.net.tw",
            iconKey = "myvideo",
            category = ShortcutCategory.TW,
            loginUrl = "https://www.myvideo.net.tw/login",
            loginShortUrl = "myvideo.net.tw/login",
            loginHint = "登入 MyVideo 會員，或以手機 App 掃描電視 QR Code 綁定",
        ),
        AppPreset(
            id = "livetv",
            label = "第四台",
            appLink = "keycode://KEYCODE_TV",
            iconKey = "livetv",
            category = ShortcutCategory.TW,
            loginUrl = "https://www.homeplus.net.tw",
            loginShortUrl = "homeplus.net.tw",
            loginHint = "透過 Android TV KEYCODE_TV 切換至機上盒有線電視（第四台）直播頻道",
        ),
        // 媒體庫 (5)
        AppPreset(
            id = "stremio",
            label = "Stremio",
            appLink = "stremio://",
            iconKey = "stremio",
            category = ShortcutCategory.MEDIA,
            loginUrl = "https://link.stremio.com",
            loginShortUrl = "link.stremio.com",
            loginHint = "輸入 Stremio 電視連結代碼",
        ),
        AppPreset(
            id = "plex",
            label = "Plex",
            appLink = "plex://",
            iconKey = "plex",
            category = ShortcutCategory.MEDIA,
            loginUrl = "https://plex.tv/link",
            loginShortUrl = "plex.tv/link",
            loginHint = "輸入 Plex 4 碼連結代碼",
        ),
        AppPreset(
            id = "jellyfin",
            label = "Jellyfin",
            appLink = "jellyfin://",
            iconKey = "jellyfin",
            category = ShortcutCategory.MEDIA,
            loginUrl = "https://jellyfin.org/docs/general/server/quick-connect/",
            loginShortUrl = "jellyfin.org/.../quick-connect",
            loginHint = "於自架伺服器啟用 Quick Connect 授權（點此看官方設定指南）",
        ),
        AppPreset(
            id = "kodi",
            label = "Kodi",
            appLink = "kodi://",
            iconKey = "kodi",
            category = ShortcutCategory.MEDIA,
            loginUrl = "https://kodi.tv",
            loginShortUrl = "kodi.tv（本機媒體庫）",
            loginHint = "免官方登入，可記錄本機／SMB 帳號備註",
        ),
        AppPreset(
            id = "smarttube",
            label = "SmartTube",
            appLink = "https://www.youtube.com",
            iconKey = "smarttube",
            category = ShortcutCategory.MEDIA,
            loginUrl = "https://www.youtube.com/activate",
            loginShortUrl = "youtube.com/activate",
            loginHint = "使用 Google 裝置代碼配對 SmartTube",
        ),
        // 音樂 (4)
        AppPreset(
            id = "spotify",
            label = "Spotify",
            appLink = "spotify://",
            iconKey = "spotify",
            category = ShortcutCategory.MUSIC,
            loginUrl = "https://www.spotify.com/pair",
            loginShortUrl = "spotify.com/pair",
            loginHint = "輸入電視畫面顯示的配對碼綁定 Spotify",
        ),
        AppPreset(
            id = "ytmusic",
            label = "YouTube Music",
            appLink = "https://music.youtube.com",
            iconKey = "ytmusic",
            category = ShortcutCategory.MUSIC,
            loginUrl = "https://www.youtube.com/activate",
            loginShortUrl = "youtube.com/activate",
            loginHint = "輸入 Google 裝置代碼登入 YouTube Music",
        ),
        AppPreset(
            id = "applemusic",
            label = "Apple Music",
            appLink = "https://music.apple.com",
            iconKey = "applemusic",
            category = ShortcutCategory.MUSIC,
            loginUrl = "https://activate.apple.com",
            loginShortUrl = "activate.apple.com",
            loginHint = "使用 Apple ID 授權電視端 Apple Music",
        ),
        AppPreset(
            id = "kkbox",
            label = "KKBOX",
            appLink = "kkbox://",
            iconKey = "kkbox",
            category = ShortcutCategory.MUSIC,
            loginUrl = "https://account.kkbox.com",
            loginShortUrl = "account.kkbox.com",
            loginHint = "登入 KKBOX 帳號（KK ID），或以手機 App 掃描電視 QR Code",
        ),
    )

    val DARK_THEME_PRESETS: List<ThemePresetOption> = listOf(
        ThemePresetOption(
            "AMOLED 純黑",
            ThemeColorSet("#000000", "#161619", "#F2F4F7", "#8AB4F8"),
        ),
        ThemePresetOption(
            "曜石炭",
            ThemeColorSet("#0D0F12", "#1C2026", "#E5E9F0", "#9BCAFF"),
        ),
        ThemePresetOption(
            "午夜藍",
            ThemeColorSet("#070D19", "#132238", "#E8F1FF", "#60A5FA"),
        ),
        ThemePresetOption(
            "墨松綠",
            ThemeColorSet("#06120E", "#122822", "#E6F7F1", "#34D399"),
        ),
        ThemePresetOption(
            "暮光紫",
            ThemeColorSet("#0D0916", "#221933", "#F3ECFF", "#C084FC"),
        ),
        ThemePresetOption(
            "暗緋紅",
            ThemeColorSet("#12080A", "#261418", "#FFEBEF", "#FB7185"),
        ),
    )

    val LIGHT_THEME_PRESETS: List<ThemePresetOption> = listOf(
        ThemePresetOption(
            "純白經典",
            ThemeColorSet("#FFFFFF", "#F1F3F6", "#111827", "#3B5998"),
        ),
        ThemePresetOption(
            "霧銀灰",
            ThemeColorSet("#F3F4F6", "#E5E7EB", "#181C22", "#4B5563"),
        ),
        ThemePresetOption(
            "晴空藍",
            ThemeColorSet("#DCE7FF", "#C9DAFF", "#0F1E3D", "#4B63A6"),
        ),
        ThemePresetOption(
            "薰衣草",
            ThemeColorSet("#DFDFEA", "#CFCFE0", "#1F1933", "#5D5D7A"),
        ),
        ThemePresetOption(
            "櫻花粉",
            ThemeColorSet("#EAD0E6", "#DFC0DA", "#331424", "#9E5A8B"),
        ),
        ThemePresetOption(
            "薄荷白",
            ThemeColorSet("#E8F8F0", "#D2EFE0", "#0D2920", "#1F7A5C"),
        ),
    )

    val TV_IR_SHORTCUT_CATALOG: List<PanasonicIrCode> = listOf(
        PanasonicIrCodes.HOME,
        PanasonicIrCodes.TV_YOUTUBE,
        PanasonicIrCodes.INPUT_TV_DIGITAL,
        PanasonicIrCodes.APPS,
        PanasonicIrCodes.HDMI1,
        PanasonicIrCodes.HDMI2,
        PanasonicIrCodes.HDMI3,
        PanasonicIrCodes.HDMI4,
        PanasonicIrCodes.TV_NETFLIX,
        PanasonicIrCodes.GUIDE,
        PanasonicIrCodes.VIERA_TOOLS,
        PanasonicIrCodes.INFO,
        PanasonicIrCodes.SLEEP,
        PanasonicIrCodes.INPUT_AV,
        PanasonicIrCodes.EXIT,
    )

    val TV_INPUT_SOURCE_OPTIONS: List<PanasonicIrCode> = listOf(
        PanasonicIrCodes.HDMI1,
        PanasonicIrCodes.HDMI2,
        PanasonicIrCodes.HDMI3,
        PanasonicIrCodes.HDMI4,
        PanasonicIrCodes.INPUT_TV_DIGITAL,
        PanasonicIrCodes.INPUT_AV,
    )

    fun findPresetById(id: String): AppPreset? = ALL_PRESETS.firstOrNull { it.id == id }

    fun findIrCodeById(codeId: String): PanasonicIrCode? =
        PanasonicIrCodes.ALL_COMMON_CODES.firstOrNull { it.id == codeId }

    fun loginMetaFor(shortcut: AppShortcut): AppLoginMeta {
        val preset = findPresetById(shortcut.id)
        if (preset != null) {
            return AppLoginMeta(
                loginUrl = preset.loginUrl,
                loginShortUrl = preset.loginShortUrl,
                loginHint = preset.loginHint,
            )
        }
        val fallbackUrl = if (
            shortcut.appLink.startsWith("http://", ignoreCase = true) ||
            shortcut.appLink.startsWith("https://", ignoreCase = true)
        ) {
            shortcut.appLink
        } else {
            "https://www.google.com"
        }
        return AppLoginMeta(
            loginUrl = fallbackUrl,
            loginShortUrl = shortcut.appLink.ifBlank { "官方登入頁" },
            loginHint = "於瀏覽器開啟「${shortcut.label}」登入頁或記錄帳號方便一鍵輸入至電視",
        )
    }
}
