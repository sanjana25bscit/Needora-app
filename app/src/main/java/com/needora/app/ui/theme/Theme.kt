package com.needora.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val ColorErrorDark = Color(0xFFFF8A80)
private val ColorErrorContainerDark = Color(0xFF4A181A)

private val LightColorScheme = lightColorScheme(
    primary = NeedoraBluePrimary,
    onPrimary = PureWhite,
    primaryContainer = NeedoraBlueContainer,
    onPrimaryContainer = NeedoraOnBlueContainer,
    secondary = NeedoraSkySecondary,
    onSecondary = PureWhite,
    secondaryContainer = NeedoraSkyContainer,
    onSecondaryContainer = NeedoraOnSkyContainer,
    background = CoolCanvasLight,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderLight,
    outlineVariant = CardBorderLight,
    error = AlertCritical,
    onError = PureWhite,
    errorContainer = AlertCriticalBg,
    onErrorContainer = AlertCritical,
)

private val DarkColorScheme = darkColorScheme(
    primary = NeedoraBlueDarkPrimary,
    onPrimary = NeedoraBlueDarkOnPrimary,
    primaryContainer = NeedoraBlueDarkContainer,
    onPrimaryContainer = NeedoraOnBlueDarkContainer,
    secondary = NeedoraSkyDarkSecondary,
    onSecondary = NeedoraBlueDarkOnPrimary,
    secondaryContainer = NeedoraSkyDarkContainer,
    onSecondaryContainer = NeedoraOnSkyDarkContainer,
    background = NavyCanvasDark,
    onBackground = TextPrimaryDark,
    surface = NavySurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavySurfaceMutedDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = NavyBorderDark,
    outlineVariant = NavyBorderDark,
    error = ColorErrorDark,
    onError = NavyCanvasDark,
    errorContainer = ColorErrorContainerDark,
    onErrorContainer = ColorErrorDark,
)

@Composable
fun NeedoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeedoraTypography,
        content = content,
    )
}
