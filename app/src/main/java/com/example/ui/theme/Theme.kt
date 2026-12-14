package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class LhseBrandColors(
    val sovereignNavy: Color = SovereignNavy,
    val sovereignNavyDeep: Color = SovereignNavyDeep,
    val sovereignGold: Color = SovereignGold,
    val sovereignGoldBright: Color = SovereignGoldBright,
    val emeraldOperational: Color = EmeraldOperational,
    val amberWarning: Color = AmberWarning,
    val crimsonAlert: Color = CrimsonAlert,
    val sapphireInfo: Color = SapphireInfo
)

val LocalLhseBrandColors = staticCompositionLocalOf { LhseBrandColors() }

private val LhseLightColorScheme = lightColorScheme(
    primary = SovereignNavy,
    onPrimary = Color.White,
    primaryContainer = SovereignNavyContainer,
    onPrimaryContainer = OnSovereignNavyContainer,
    secondary = SovereignGold,
    onSecondary = Color.White,
    secondaryContainer = SovereignGoldContainer,
    onSecondaryContainer = OnSovereignGoldContainer,
    tertiary = EmeraldOperational,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val LhseDarkColorScheme = darkColorScheme(
    primary = SovereignGoldBright,
    onPrimary = SovereignNavyDeep,
    primaryContainer = SovereignNavyLight,
    onPrimaryContainer = Color.White,
    secondary = SovereignNavyContainer,
    onSecondary = SovereignNavyDeep,
    secondaryContainer = Color(0xFF3A2D0B),
    onSecondaryContainer = SovereignGoldContainer,
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF00281E),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = EmeraldContainer,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = CrimsonContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val LhseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LhseSmartOfficeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isLao: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> LhseDarkColorScheme
        else -> LhseLightColorScheme
    }
    val typography = buildAppTypography(isLao = isLao)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Top App Bar uses Sovereign Navy in both themes, so light icons remain legible in status bar
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalLhseBrandColors provides LhseBrandColors()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = LhseShapes,
            content = content
        )
    }
}
