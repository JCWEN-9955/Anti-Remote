package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.integrated.ShortcutCategory.MEDIA
import com.monuk7735.nope.remote.integrated.ShortcutCategory.MUSIC
import com.monuk7735.nope.remote.integrated.ShortcutCategory.STREAM
import com.monuk7735.nope.remote.integrated.ShortcutCategory.TW

enum class ShortcutCategory(val label: L) {
    ALL(L("全部", "全部", "All")),
    STREAM(L("影音串流", "影音流媒体", "Streaming")),
    TW(L("台灣熱門", "台湾热门", "Taiwan")),
    MEDIA(L("媒體庫", "媒体库", "Media")),
    MUSIC(L("音樂", "音乐", "Music")),
}

/** How signing in on a TV works for an app. */
enum class LoginHint(val text: L) {
    CODE(
        L(
            "在登入頁輸入電視畫面上的代碼。",
            "在登录页输入电视画面上的代码。",
            "Enter the code shown on your TV on the sign-in page.",
        ),
    ),
    ACCOUNT_OR_QR(
        L(
            "登入你的帳號，或用手機 App 掃描電視上的 QR Code。",
            "登录你的账号，或用手机 App 扫描电视上的二维码。",
            "Sign in to your account, or scan the QR code on your TV with the phone app.",
        ),
    ),
    APPLE(
        L(
            "使用 Apple 帳號授權這台電視。",
            "使用 Apple 账号授权这台电视。",
            "Authorize this TV with your Apple Account.",
        ),
    ),
    QUICK_CONNECT(
        L(
            "在你的伺服器啟用 Quick Connect，再輸入電視上的代碼。",
            "在你的服务器启用 Quick Connect，再输入电视上的代码。",
            "Turn on Quick Connect on your server, then enter the code shown on your TV.",
        ),
    ),
    LOCAL(
        L(
            "不需要登入。你可以在這裡記下本機或 SMB 帳號。",
            "无需登录。你可以在这里记下本机或 SMB 账号。",
            "No sign-in needed. You can note a local or SMB account here.",
        ),
    ),
    CLOSED(
        L(
            "KKTV 已結束營運並併入 LINE TV，可查看官方公告。",
            "KKTV 已结束运营并并入 LINE TV，可查看官方公告。",
            "KKTV has closed and moved to LINE TV. See the official notice.",
        ),
    ),
    LIVE_TV(
        L(
            "切換到機上盒的有線電視直播頻道。",
            "切换到机顶盒的有线电视直播频道。",
            "Switches to the live cable channels of your box.",
        ),
    ),
    CUSTOM(
        L(
            "在瀏覽器開啟登入頁，或記下帳號以便傳送到電視。",
            "在浏览器打开登录页，或记下账号以便发送到电视。",
            "Open the sign-in page, or note an account to send to your TV.",
        ),
    ),
}

data class AppPreset(
    val id: String,
    val label: String,
    val appLink: String,
    val category: ShortcutCategory,
    val loginUrl: String,
    val loginHint: LoginHint,
) {
    val iconKey: String get() = id

    fun toShortcut(): AppShortcut = AppShortcut(
        id = id,
        label = label,
        appLink = appLink,
        isBuiltIn = id in BUILT_IN,
    )

    private companion object {
        val BUILT_IN = setOf("nuvio", "youtube", "spotify", "livetv")
    }
}

/** [url] is null when an app has no sign-in page that can be opened safely. */
data class AppLoginMeta(val url: String?, val hint: L) {
    val displayUrl: String get() = url.orEmpty().removePrefix("https://").removePrefix("www.")
}

data class ThemePresetOption(val name: L, val colors: ThemeColorSet)

object AppShortcutPresets {
    private fun preset(
        id: String,
        label: String,
        link: String,
        category: ShortcutCategory,
        loginUrl: String,
        hint: LoginHint,
    ) = AppPreset(id, label, link, category, loginUrl, hint)

    val ALL_PRESETS: List<AppPreset> = listOf(
        // Stream
        preset("nuvio", "Nuvio", "nuvio://", STREAM, "https://nuvio.tv/link", LoginHint.CODE),
        preset(
            "youtube",
            "YouTube",
            "https://www.youtube.com",
            STREAM,
            "https://www.youtube.com/activate",
            LoginHint.CODE,
        ),
        preset(
            "netflix",
            "Netflix",
            "netflix://",
            STREAM,
            "https://www.netflix.com/tv2",
            LoginHint.CODE,
        ),
        preset(
            "disneyplus",
            "Disney+",
            "https://www.disneyplus.com",
            STREAM,
            "https://www.disneyplus.com/begin",
            LoginHint.CODE,
        ),
        preset(
            "primevideo",
            "Prime Video",
            "https://app.primevideo.com",
            STREAM,
            "https://www.primevideo.com/mytv",
            LoginHint.CODE,
        ),
        preset(
            "appletv",
            "Apple TV+",
            "https://tv.apple.com",
            STREAM,
            "https://activate.apple.com",
            LoginHint.APPLE,
        ),
        preset(
            "max",
            "Max",
            "https://play.max.com",
            STREAM,
            "https://www.hbomax.com/auth/link",
            LoginHint.CODE,
        ),
        preset(
            "twitch",
            "Twitch",
            "twitch://home",
            STREAM,
            "https://www.twitch.tv/activate",
            LoginHint.CODE,
        ),
        preset(
            "crunchyroll",
            "Crunchyroll",
            "https://www.crunchyroll.com",
            STREAM,
            "https://www.crunchyroll.com/activate",
            LoginHint.CODE,
        ),
        // Tw
        preset(
            "bilibili",
            "Bilibili",
            "bilibili://",
            TW,
            "https://passport.bilibili.com/login",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "bahamut",
            "動畫瘋",
            "https://ani.gamer.com.tw",
            TW,
            "https://user.gamer.com.tw/login.php",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "hamivideo",
            "Hami Video",
            "https://hamivideo.hinet.net",
            TW,
            "https://hamivideo.hinet.net/login.do",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "linetv",
            "LINE TV",
            "https://www.linetv.tw",
            TW,
            "https://www.linetv.tw/login",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "kktv",
            "KKTV",
            "https://www.kktv.me",
            TW,
            "https://www.kktv.me/sunset",
            LoginHint.CLOSED,
        ),
        preset(
            "friday",
            "friDay 影音",
            "https://video.friday.tw",
            TW,
            "https://video.friday.tw",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "iqiyi",
            "愛奇藝",
            "https://www.iq.com",
            TW,
            "https://www.iq.com",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "myvideo",
            "MyVideo",
            "https://www.myvideo.net.tw",
            TW,
            "https://www.myvideo.net.tw/login",
            LoginHint.ACCOUNT_OR_QR,
        ),
        preset(
            "livetv",
            "第四台",
            "keycode://KEYCODE_TV",
            TW,
            "https://www.homeplus.net.tw",
            LoginHint.LIVE_TV,
        ),
        // Media
        preset(
            "stremio",
            "Stremio",
            "stremio://",
            MEDIA,
            "https://link.stremio.com",
            LoginHint.CODE,
        ),
        preset("plex", "Plex", "plex://", MEDIA, "https://plex.tv/link", LoginHint.CODE),
        preset(
            "jellyfin",
            "Jellyfin",
            "jellyfin://",
            MEDIA,
            "https://jellyfin.org/docs/general/server/quick-connect/",
            LoginHint.QUICK_CONNECT,
        ),
        preset("kodi", "Kodi", "kodi://", MEDIA, "https://kodi.tv", LoginHint.LOCAL),
        preset(
            "smarttube",
            "SmartTube",
            "https://www.youtube.com",
            MEDIA,
            "https://www.youtube.com/activate",
            LoginHint.CODE,
        ),
        // Music
        preset(
            "spotify",
            "Spotify",
            "spotify://",
            MUSIC,
            "https://www.spotify.com/pair",
            LoginHint.CODE,
        ),
        preset(
            "ytmusic",
            "YouTube Music",
            "https://music.youtube.com",
            MUSIC,
            "https://www.youtube.com/activate",
            LoginHint.CODE,
        ),
        preset(
            "applemusic",
            "Apple Music",
            "https://music.apple.com",
            MUSIC,
            "https://activate.apple.com",
            LoginHint.APPLE,
        ),
        preset(
            "kkbox",
            "KKBOX",
            "kkbox://",
            MUSIC,
            "https://account.kkbox.com",
            LoginHint.ACCOUNT_OR_QR,
        ),
    )

    private fun theme(
        tw: String,
        cn: String,
        en: String,
        background: String,
        card: String,
        text: String,
        accent: String,
    ) = ThemePresetOption(L(tw, cn, en), ThemeColorSet(background, card, text, accent))

    val DARK_THEME_PRESETS: List<ThemePresetOption> = listOf(
        ThemePresetOption(L("墨與象牙", "墨与象牙", "Ink and ivory"), ThemeColorSet.DEFAULT_DARK),
        theme("AMOLED 純黑", "AMOLED 纯黑", "AMOLED black", "#000000", "#161619", "#F2F4F7", "#8AB4F8"),
        theme("曜石炭", "曜石炭", "Obsidian", "#0D0F12", "#1C2026", "#E5E9F0", "#9BCAFF"),
        theme("午夜藍", "午夜蓝", "Midnight blue", "#070D19", "#132238", "#E8F1FF", "#60A5FA"),
        theme("墨松綠", "墨松绿", "Pine green", "#06120E", "#122822", "#E6F7F1", "#34D399"),
        theme("暮光紫", "暮光紫", "Twilight purple", "#0D0916", "#221933", "#F3ECFF", "#C084FC"),
        theme("暗緋紅", "暗绯红", "Dark crimson", "#12080A", "#261418", "#FFEBEF", "#FB7185"),
    )

    val LIGHT_THEME_PRESETS: List<ThemePresetOption> = listOf(
        ThemePresetOption(L("紙與墨", "纸与墨", "Paper and ink"), ThemeColorSet.DEFAULT_LIGHT),
        theme("純白經典", "纯白经典", "Classic white", "#FFFFFF", "#F1F3F6", "#111827", "#3B5998"),
        theme("霧銀灰", "雾银灰", "Silver mist", "#F3F4F6", "#E5E7EB", "#181C22", "#4B5563"),
        theme("晴空藍", "晴空蓝", "Sky blue", "#DCE7FF", "#C9DAFF", "#0F1E3D", "#4B63A6"),
        theme("薰衣草", "薰衣草", "Lavender", "#DFDFEA", "#CFCFE0", "#1F1933", "#5D5D7A"),
        theme("櫻花粉", "樱花粉", "Cherry blossom", "#EAD0E6", "#DFC0DA", "#331424", "#9E5A8B"),
        theme("薄荷白", "薄荷白", "Mint white", "#E8F8F0", "#D2EFE0", "#0D2920", "#1F7A5C"),
    )

    /** Keys offered as shortcuts for a TV that is controlled by infrared. */
    val TV_IR_SHORTCUT_KEYS: List<RemoteKey> = listOf(
        RemoteKey.HOME,
        RemoteKey.TV_YOUTUBE,
        RemoteKey.DIGITAL_TV,
        RemoteKey.APPS,
        RemoteKey.HDMI1,
        RemoteKey.HDMI2,
        RemoteKey.HDMI3,
        RemoteKey.HDMI4,
        RemoteKey.TV_NETFLIX,
        RemoteKey.GUIDE,
        RemoteKey.TOOLS,
        RemoteKey.INFO,
        RemoteKey.SLEEP,
        RemoteKey.INPUT,
        RemoteKey.EXIT,
    )

    val HDMI_INPUTS: List<RemoteKey> =
        listOf(RemoteKey.HDMI1, RemoteKey.HDMI2, RemoteKey.HDMI3, RemoteKey.HDMI4)

    val TV_INPUT_SOURCES: List<RemoteKey> =
        HDMI_INPUTS + listOf(RemoteKey.DIGITAL_TV, RemoteKey.INPUT)

    private val presetsById = ALL_PRESETS.associateBy { it.id }

    fun findPresetById(id: String): AppPreset? = presetsById[id]

    fun loginMetaFor(shortcut: AppShortcut): AppLoginMeta {
        val preset = findPresetById(shortcut.id)
        if (preset != null) return AppLoginMeta(preset.loginUrl, preset.loginHint.text)
        val url = shortcut.appLink.takeIf { AppLinks.isLoginUrlSafe(it) }
        return AppLoginMeta(url, LoginHint.CUSTOM.text)
    }
}
