package com.example.util

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.model.AppLanguage
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

/**
 * Lightweight preference store and Android Locale context helper for LHSE Smart Office.
 * Persists selected language (Lao / English) and theme settings across app launches.
 */
object LocaleThemeManager {
    private const val PREFS_NAME = "lhse_smart_office_prefs"
    private const val KEY_LANGUAGE = "pref_language_code"
    private const val KEY_DARK_MODE = "pref_dark_mode"
    private const val KEY_DYNAMIC_COLOR = "pref_dynamic_color"

    fun getSavedLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return when (saved) {
            "lo" -> AppLanguage.LO
            "en" -> AppLanguage.EN
            else -> if (Locale.getDefault().language == "lo") AppLanguage.LO else AppLanguage.EN
        }
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        val code = if (language == AppLanguage.LO) "lo" else "en"
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, code)
            .apply()
    }

    fun getSavedDarkMode(context: Context): Boolean? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (prefs.contains(KEY_DARK_MODE)) prefs.getBoolean(KEY_DARK_MODE, false) else null
    }

    fun saveDarkMode(context: Context, darkMode: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, darkMode)
            .apply()
    }

    fun getSavedDynamicColor(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
    }

    fun saveDynamicColor(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DYNAMIC_COLOR, enabled)
            .apply()
    }

    fun toLocale(language: AppLanguage): Locale = when (language) {
        AppLanguage.LO -> Locale("lo", "LA")
        AppLanguage.EN -> Locale("en", "US")
    }

    fun wrapContextWithLocale(base: Context, language: AppLanguage): Context {
        val locale = toLocale(language)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}

/**
 * Provides a dynamically localized Android Context & Configuration in Jetpack Compose so both
 * `stringResource(R.string.*)` (values / values-lo) and `BiText` switch instantaneously
 * between Lao and English without recreating the Activity.
 */
@Composable
fun LocalizedContextProvider(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    val localizedContext = remember(language, baseContext) {
        LocaleThemeManager.wrapContextWithLocale(baseContext, language)
    }
    val localizedConfig = remember(language, baseConfig) {
        Configuration(baseConfig).apply {
            setLocale(LocaleThemeManager.toLocale(language))
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        content = content
    )
}
