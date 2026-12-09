package com.example

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.ui.screens.SmartOfficeAppShell
import com.example.ui.theme.LhseSmartOfficeTheme
import com.example.util.LocaleThemeManager
import com.example.util.LocalizedContextProvider
import com.example.viewmodel.SmartOfficeViewModel

/**
 * Main entry point for LHSE SMART-OFFICE-COMPLEX.
 * Configures edge-to-edge system bars, attaches persisted Lao/English locale context,
 * provides live Jetpack Compose localization switching, and applies the LHSE Smart Office M3 theme.
 */
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val savedLanguage = LocaleThemeManager.getSavedLanguage(newBase)
        super.attachBaseContext(LocaleThemeManager.wrapContextWithLocale(newBase, savedLanguage))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initial edge-to-edge setup aligned with Sovereign Navy TopAppBar
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val initialLanguage = LocaleThemeManager.getSavedLanguage(this)
        val savedDarkMode = LocaleThemeManager.getSavedDarkMode(this)
        val initialDynamicColor = LocaleThemeManager.getSavedDynamicColor(this)

        setContent {
            val smartOfficeViewModel: SmartOfficeViewModel = viewModel()
            val systemDark = isSystemInDarkTheme()

            // Hydrate saved localization and theme preferences once on Activity startup
            LaunchedEffect(Unit) {
                smartOfficeViewModel.hydratePreferencesOnce(
                    language = initialLanguage,
                    darkMode = savedDarkMode ?: systemDark,
                    useDynamicColor = initialDynamicColor
                )
            }

            val uiState by smartOfficeViewModel.uiState.collectAsStateWithLifecycle()

            // Persist language and theme changes & keep edge-to-edge bar polarity synced
            LaunchedEffect(uiState.language) {
                LocaleThemeManager.saveLanguage(applicationContext, uiState.language)
            }
            LaunchedEffect(uiState.darkMode) {
                LocaleThemeManager.saveDarkMode(applicationContext, uiState.darkMode)
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (uiState.darkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }
            LaunchedEffect(uiState.useDynamicColor) {
                LocaleThemeManager.saveDynamicColor(applicationContext, uiState.useDynamicColor)
            }

            LocalizedContextProvider(language = uiState.language) {
                LhseSmartOfficeTheme(
                    darkTheme = uiState.darkMode,
                    isLao = uiState.language == AppLanguage.LO,
                    dynamicColor = uiState.useDynamicColor
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        SmartOfficeAppShell(vm = smartOfficeViewModel)
                    }
                }
            }
        }
    }
}
