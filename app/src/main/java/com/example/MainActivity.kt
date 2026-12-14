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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CloudBackupRetentionRepository
import com.example.data.CloudRbacSecurityRepository
import com.example.data.CloudflareEdgeRepository
import com.example.data.LhseCloudRepository
import com.example.model.AppLanguage
import com.example.ui.screens.GoogleAuthGateScreen
import com.example.ui.screens.SmartOfficeAppShell
import com.example.ui.screens.authStateFlow
import com.example.ui.screens.signOutFromGoogle
import com.example.ui.theme.LhseSmartOfficeTheme
import com.example.util.DailyBackupWorkScheduler
import com.example.util.LocaleThemeManager
import com.example.util.LocalizedContextProvider
import com.example.util.NetworkConnectivityMonitor
import com.example.util.configureAppCheck
import com.example.viewmodel.SmartOfficeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * Main entry point for LHSE SMART-OFFICE-COMPLEX.
 * Gates the authenticated enterprise workspace behind Firebase Google Sign-In via Jetpack
 * Credential Manager and instantiates a per-user UID-keyed ViewModel backed by the provisioned
 * named Cloud Firestore database (`R.string.firestore_database_id`).
 */
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val savedLanguage = LocaleThemeManager.getSavedLanguage(newBase)
        super.attachBaseContext(LocaleThemeManager.wrapContextWithLocale(newBase, savedLanguage))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        // Initial edge-to-edge setup aligned with Sovereign Navy TopAppBar
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val initialLanguage = LocaleThemeManager.getSavedLanguage(this)
        val savedDarkMode = LocaleThemeManager.getSavedDarkMode(this)
        val initialDynamicColor = LocaleThemeManager.getSavedDynamicColor(this)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val activityScope = rememberCoroutineScope()
            var preAuthLanguage by remember { mutableStateOf(initialLanguage) }
            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            val signedInUser = currentUser
            if (signedInUser == null) {
                LocalizedContextProvider(language = preAuthLanguage) {
                    LhseSmartOfficeTheme(
                        darkTheme = savedDarkMode ?: systemDark,
                        isLao = preAuthLanguage == AppLanguage.LO,
                        dynamicColor = initialDynamicColor
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            GoogleAuthGateScreen(
                                language = preAuthLanguage,
                                onToggleLanguage = {
                                    val next = if (preAuthLanguage == AppLanguage.EN) AppLanguage.LO else AppLanguage.EN
                                    preAuthLanguage = next
                                    LocaleThemeManager.saveLanguage(applicationContext, next)
                                }
                            )
                        }
                    }
                }
            } else {
                val uid = signedInUser.uid
                key(uid) {
                    val smartOfficeViewModel: SmartOfficeViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(
                                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                                )
                                val db = FirebaseFirestore.getInstance(
                                    app.getString(R.string.firestore_database_id)
                                )
                                SmartOfficeViewModel(
                                    cloudRepository = LhseCloudRepository(db),
                                    currentUserId = uid,
                                    signedInDisplayName = signedInUser.displayName,
                                    signedInEmail = signedInUser.email,
                                    networkMonitor = NetworkConnectivityMonitor(app),
                                    backupRepository = CloudBackupRetentionRepository(db),
                                    backupScheduler = DailyBackupWorkScheduler(app),
                                    rbacSecurityRepository = CloudRbacSecurityRepository(db),
                                    cloudflareEdgeRepository = CloudflareEdgeRepository()
                                )
                            }
                        }
                    )

                    // Hydrate saved localization and theme preferences once on Activity startup
                    LaunchedEffect(uid) {
                        smartOfficeViewModel.hydratePreferencesOnce(
                            language = preAuthLanguage,
                            darkMode = savedDarkMode ?: systemDark,
                            useDynamicColor = initialDynamicColor
                        )
                    }

                    val uiState by smartOfficeViewModel.uiState.collectAsStateWithLifecycle()

                    // Persist language and theme changes & keep edge-to-edge bar polarity synced
                    LaunchedEffect(uiState.language) {
                        preAuthLanguage = uiState.language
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
                                SmartOfficeAppShell(
                                    vm = smartOfficeViewModel,
                                    onSignOut = {
                                        activityScope.launch {
                                            smartOfficeViewModel.recordAuthSignOutEvent()
                                            signOutFromGoogle(this@MainActivity)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
