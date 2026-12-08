package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeoCamColorScheme = darkColorScheme(
    primary = NeonCityGreen,
    onPrimary = DeepCityNight,
    primaryContainer = Color(0xFF0F3D19),
    onPrimaryContainer = ChromeSilver,
    secondary = CyberEmerald,
    onSecondary = DeepCityNight,
    secondaryContainer = CyberPanelElevated,
    onSecondaryContainer = ElectricMint,
    tertiary = AcidLime,
    onTertiary = DeepCityNight,
    background = DeepCityNight,
    onBackground = ChromeSilver,
    surface = NightForest,
    onSurface = ChromeSilver,
    surfaceVariant = CyberPanel,
    onSurfaceVariant = MutedJade,
    outline = GridLineGreen,
    outlineVariant = Color(0xFF153620),
    error = ErrorNeonRed,
    onError = Color.White
)

@Composable
fun NeoCamTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(it, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = NeoCamColorScheme,
        typography = Typography,
        content = content
    )
}
