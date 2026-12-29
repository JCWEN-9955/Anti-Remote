package com.monuk7735.nope.remote

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.monuk7735.nope.remote.integrated.AppAccountRecord
import com.monuk7735.nope.remote.integrated.AppLanguage
import com.monuk7735.nope.remote.integrated.AppShortcut
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.BoxBrandPreset
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.RefreshRateOption
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.integrated.ThemeColorSet
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.integrated.TvBrandPreset
import com.monuk7735.nope.remote.integrated.TvShortcut
import com.monuk7735.nope.remote.integrated.UpdateChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IntegratedRemotePrefsTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("integrated_remote_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun defaultSettingsMatchAmoledAndFinalizedBrands() {
        val defaults = IntegratedRemotePrefs.load(context)
        assertTrue(defaults.useDarkTheme)
        assertEquals("", defaults.boxHost)
        assertEquals("#000000", defaults.darkColors.bgHex)
        assertEquals("#FFFFFF", defaults.lightColors.bgHex)
        assertEquals(4, defaults.shortcuts.size)
        assertEquals(
            listOf("nuvio", "youtube", "spotify", "livetv"),
            defaults.shortcuts.map { it.id },
        )
        assertEquals(4, defaults.tvShortcuts.size)
        assertEquals(TvBrandPreset.PANASONIC, defaults.tvBrand)
        assertEquals(BoxBrandPreset.GOOGLE_TV, defaults.boxBrand)
        assertEquals(TransportMode.WIFI, defaults.boxTransport)
        assertEquals(TransportMode.IR, defaults.tvTransport)
        assertEquals(AppLanguage.ZH_TW, defaults.appLanguage)
        assertEquals(4, defaults.tvSmartShortcuts.size)
        assertFalse(defaults.tvBrand.isAndroidTv)
        assertTrue(TvBrandPreset.SONY.isAndroidTv)
        assertEquals(RefreshRateOption.DEFAULT, defaults.refreshRate)
        assertEquals(UpdateChannel.STABLE, defaults.updateChannel)
        assertFalse(defaults.autoOpenIntegrated)
    }

    @Test
    fun saveAndLoadRoundTripPreservesAllNewFields() {
        val custom = IntegratedRemotePrefs.load(context).copy(
            tvHost = "192.168.1.100",
            shortcuts = listOf(
                AppShortcut("nuvio", "Nuvio", "nuvio://", true, "nuvio"),
                AppShortcut(
                    "disneyplus",
                    "Disney+",
                    "https://www.disneyplus.com",
                    false,
                    "disneyplus",
                ),
            ),
            tvShortcuts = listOf(
                TvShortcut("t1", "hdmi2", "PS5"),
                TvShortcut("t2", "tv_youtube", "YouTube"),
            ),
            tvSmartShortcuts = listOf(
                AppShortcut("youtube", "YouTube", "https://www.youtube.com", true, "youtube"),
                AppShortcut("netflix", "Netflix", "netflix://", false, "netflix"),
            ),
            appAccounts = mapOf(
                "youtube" to AppAccountRecord(signedIn = true, account = "user@example.com"),
                "nuvio" to AppAccountRecord(signedIn = false, account = ""),
            ),
            useDarkTheme = false,
            darkColors = ThemeColorSet("#05070A", "#141A24", "#E5EEFF", "#38BDF8"),
            lightColors = ThemeColorSet("#DCE7FF", "#C9DAFF", "#0F1E3D", "#4B63A6"),
            refreshRate = RefreshRateOption.HZ_144,
            autoOpenIntegrated = true,
            tvBrand = TvBrandPreset.SONY,
            boxBrand = BoxBrandPreset.MOD,
            boxTransport = TransportMode.IR,
            tvTransport = TransportMode.WIFI,
            appLanguage = AppLanguage.EN,
            updateChannel = UpdateChannel.BETA,
            selectedTvInputCodeId = "hdmi2",
        )

        IntegratedRemotePrefs.save(context, custom)
        val loaded = IntegratedRemotePrefs.load(context)

        assertEquals("192.168.1.100", loaded.tvHost)
        assertEquals(listOf("nuvio", "disneyplus"), loaded.shortcuts.map { it.id })
        assertEquals(listOf("PS5", "YouTube"), loaded.tvShortcuts.map { it.label })
        assertEquals(listOf("youtube", "netflix"), loaded.tvSmartShortcuts.map { it.id })
        assertEquals(true, loaded.appAccounts["youtube"]?.signedIn)
        assertEquals("user@example.com", loaded.appAccounts["youtube"]?.account)
        assertEquals(false, loaded.appAccounts["nuvio"]?.signedIn)
        assertFalse(loaded.useDarkTheme)
        assertEquals("#05070A", loaded.darkColors.bgHex)
        assertEquals("#DCE7FF", loaded.lightColors.bgHex)
        assertEquals(RefreshRateOption.HZ_144, loaded.refreshRate)
        assertTrue(loaded.autoOpenIntegrated)
        assertEquals(TvBrandPreset.SONY, loaded.tvBrand)
        assertEquals(BoxBrandPreset.MOD, loaded.boxBrand)
        assertEquals(TransportMode.IR, loaded.boxTransport)
        assertEquals(TransportMode.WIFI, loaded.tvTransport)
        assertEquals(AppLanguage.EN, loaded.appLanguage)
        assertEquals(UpdateChannel.BETA, loaded.updateChannel)
        assertEquals("hdmi2", loaded.selectedTvInputCodeId)
    }

    @Test
    fun i18nLocalizesDefaultShortcutsAndPreservesCustomNames() {
        val homeTw = TvShortcut("t1", "home", "電視主頁")
        val custom = TvShortcut("t9", "hdmi2", "PS5 Pro")
        assertEquals("TV Home", RemoteI18n.localizedTvShortcutLabel(homeTw, ResolvedLang.EN))
        assertEquals("电视主页", RemoteI18n.localizedTvShortcutLabel(homeTw, ResolvedLang.ZH_CN))
        assertEquals("PS5 Pro", RemoteI18n.localizedTvShortcutLabel(custom, ResolvedLang.EN))
        assertEquals(
            "AniGamer",
            RemoteI18n.localizedBoxPillLabel("bahamut", "動畫瘋", ResolvedLang.EN),
        )
        assertEquals("爱奇艺", RemoteI18n.localizedBoxPillLabel("iqiyi", "愛奇藝", ResolvedLang.ZH_CN))
        assertEquals("Cable TV", RemoteI18n.localizedBoxPillLabel("livetv", "第四台", ResolvedLang.EN))
        assertEquals("Anti-Remote", RemoteI18n.strings(ResolvedLang.ZH_TW).appTitle)
        assertEquals("Anti-Remote", RemoteI18n.strings(ResolvedLang.ZH_CN).appTitle)
        assertEquals("Anti-Remote", RemoteI18n.strings(ResolvedLang.EN).appTitle)
    }

    @Test
    fun upgradesLegacyShortcutsWithLiveTvOnceAndAllowsDeletion() {
        val sp = context.getSharedPreferences("integrated_remote_prefs", Context.MODE_PRIVATE)
        val legacyJson = """[{"id":"nuvio","label":"Nuvio","appLink":"nuvio://",""" +
            """"isBuiltIn":true,"iconKey":"nuvio"}]"""
        sp.edit().putString("custom_shortcuts_json", legacyJson).commit()

        val migrated = IntegratedRemotePrefs.load(context)
        assertEquals(listOf("nuvio", "livetv"), migrated.shortcuts.map { it.id })

        // Deleting livetv afterwards must persist across reloads
        val afterDelete = migrated.copy(
            shortcuts = migrated.shortcuts.filterNot {
                it.id == "livetv"
            },
        )
        IntegratedRemotePrefs.save(context, afterDelete)
        val reloaded = IntegratedRemotePrefs.load(context)
        assertEquals(listOf("nuvio"), reloaded.shortcuts.map { it.id })
    }

    @Test
    fun allTwentySevenPresetsHaveUniqueIdsAndValidLinks() {
        val presets = AppShortcutPresets.ALL_PRESETS
        assertEquals(27, presets.size)
        assertEquals(27, presets.map { it.id }.toSet().size)
        presets.forEach { preset ->
            assertTrue("Empty appLink for ${preset.id}", preset.appLink.isNotBlank())
            assertTrue("Empty loginUrl for ${preset.id}", preset.loginUrl.startsWith("https://"))
            assertTrue("Empty label for ${preset.id}", preset.label.isNotBlank())
        }
    }
}
