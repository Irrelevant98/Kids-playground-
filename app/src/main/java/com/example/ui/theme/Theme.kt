package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun MyApplicationTheme(
    appTheme: AppThemeId = AppThemeId.ELECTRIC_SKY,
    content: @Composable () -> Unit,
) {
    val colorScheme = colorSchemeFor(appTheme)
    val isDark = appTheme == AppThemeId.MIDNIGHT_STUDIO

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PlaygroundTypography,
        shapes = PlaygroundShapes,
        content = content,
    )
}
