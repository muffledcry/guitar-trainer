package com.muffledcry.guitartrainer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun GuitarTrainerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Strictly use our zero-blue warm acoustic palette (never inject wallpaper blues)
    val colorScheme = if (darkTheme) DarkGuitarColorScheme else LightGuitarColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GuitarTrainerTypography,
        shapes = GuitarTrainerShapes,
        content = content,
    )
}
