package com.hastakala.shop.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavController

val LocalNavController = staticCompositionLocalOf<NavController> {
    error("No NavController provided")
}

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTerracotta,
    onPrimary = TextOnPrimary,
    primaryContainer = PrimaryTerracottaSurface,
    onPrimaryContainer = PrimaryTerracotta,
    secondary = AccentSage,
    onSecondary = TextOnPrimary,
    secondaryContainer = AccentSageSurface,
    onSecondaryContainer = AccentSage,
    tertiary = SecondaryGold,
    onTertiary = TextPrimary,
    tertiaryContainer = SecondaryGoldSurface,
    onTertiaryContainer = SecondaryGold,
    background = BackgroundLinen,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundLinen,
    onSurfaceVariant = TextSecondary,
    error = AlertBrick,
    onError = TextOnPrimary,
    errorContainer = AlertBrickSurface,
    onErrorContainer = AlertBrick,
    outline = DividerColor
)

private val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = PrimaryTerracottaDarkTheme,
    onPrimary = Color.Black,
    primaryContainer = PrimaryTerracotta,
    onPrimaryContainer = Color.White,
    secondary = AccentSage,
    onSecondary = Color.White,
    secondaryContainer = SurfaceCarbon,
    onSecondaryContainer = Color.White,
    background = BackgroundCarbon,
    onBackground = TextPrimaryDark,
    surface = CardCarbon,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceCarbon,
    onSurfaceVariant = TextSecondaryDark,
    error = AlertBrick,
    onError = Color.White,
    errorContainer = AlertBrickSurface,
    outline = DividerCarbon
)

@Composable
fun HastaKalaShopTheme(
    themeMode: Int = 0, // 0: System, 1: Light, 2: Dark
    content: @Composable () -> Unit
) {
    val darkTheme = false // Force light theme as per user request
    
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PrimaryTerracottaDark.toArgb()
            window.navigationBarColor = BackgroundLinen.toArgb()

            val controller = WindowCompat.getInsetsController(window, view)
            WindowCompat.setDecorFitsSystemWindows(window, false)

            // Force icons based on light theme
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}