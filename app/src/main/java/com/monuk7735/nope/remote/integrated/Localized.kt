package com.monuk7735.nope.remote.integrated

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class ResolvedLang { ZH_TW, ZH_CN, EN }

fun resolveAppLanguage(language: AppLanguage, locale: Locale = Locale.getDefault()): ResolvedLang =
    when (language) {
        AppLanguage.ZH_TW -> ResolvedLang.ZH_TW
        AppLanguage.ZH_CN -> ResolvedLang.ZH_CN
        AppLanguage.EN -> ResolvedLang.EN
        AppLanguage.SYSTEM -> when {
            locale.language != "zh" -> ResolvedLang.EN
            locale.script == "Hans" || locale.country == "CN" || locale.country == "SG" ->
                ResolvedLang.ZH_CN
            else -> ResolvedLang.ZH_TW
        }
    }

/** The language chosen in the app, which may differ from the one of the system. */
val LocalAppLang = staticCompositionLocalOf { ResolvedLang.ZH_TW }

/** One text in every supported language. `%s` marks the places for arguments, in order. */
data class L(val tw: String, val cn: String, val en: String) {

    fun of(lang: ResolvedLang, vararg args: Any): String {
        val template = when (lang) {
            ResolvedLang.ZH_TW -> tw
            ResolvedLang.ZH_CN -> cn
            ResolvedLang.EN -> en
        }
        // Not String.format: arguments are user data and may contain percent signs.
        return args.fold(template) { text, arg -> text.replaceFirst("%s", arg.toString()) }
    }

    @Composable
    operator fun invoke(vararg args: Any): String = of(LocalAppLang.current, *args)

    companion object {
        /** For names that are the same everywhere. */
        fun same(text: String) = L(text, text, text)
    }
}
