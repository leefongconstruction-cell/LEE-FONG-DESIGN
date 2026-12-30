package com.example.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val subtitle: String,
    val shortBadge: String,
    val promptLanguageName: String
) {
    EN_GB(
        code = "en-GB",
        nativeLabel = "British English",
        subtitle = "Default · United Kingdom spelling",
        shortBadge = "EN",
        promptLanguageName = "British English (use UK spelling such as colour, customise, centre, bespoke)"
    ),
    MS(
        code = "ms-MY",
        nativeLabel = "Bahasa Melayu",
        subtitle = "Bahasa Melayu rasmi (Malaysia)",
        shortBadge = "BM",
        promptLanguageName = "standard Malaysian Bahasa Melayu (formal interior design terminology)"
    ),
    ZH_CN(
        code = "zh-CN",
        nativeLabel = "简体中文",
        subtitle = "Simplified Chinese",
        shortBadge = "简",
        promptLanguageName = "Simplified Chinese (简体中文)"
    ),
    ZH_TW(
        code = "zh-TW",
        nativeLabel = "繁體中文",
        subtitle = "Traditional Chinese",
        shortBadge = "繁",
        promptLanguageName = "Traditional Chinese (繁體中文)"
    );

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN_GB
    }
}

object LanguagePrefs {
    private const val PREFS_NAME = "leefong_home_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    fun load(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.EN_GB.code))
    }

    fun save(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN_GB }
val LocalStrings = staticCompositionLocalOf<AppStrings> { StringsEnGb }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN_GB -> StringsEnGb
    AppLanguage.MS -> StringsMs
    AppLanguage.ZH_CN -> StringsZhCn
    AppLanguage.ZH_TW -> StringsZhTw
}
