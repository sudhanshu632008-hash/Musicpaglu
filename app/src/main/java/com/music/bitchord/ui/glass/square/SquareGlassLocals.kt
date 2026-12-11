package com.music.bitchord.ui.glass.square

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Theme inputs that Square's glass renderer normally receives from SquareTheme. */
internal val LocalInkOverride = staticCompositionLocalOf<Color?> { null }
internal val LocalLightTheme = staticCompositionLocalOf { false }

/** Provide host-app theme values around Square glass components. */
@Composable
fun SquareGlassThemeLocals(
    lightTheme: Boolean = !isSystemInDarkTheme(),
    inkOverride: Color? = null,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLightTheme provides lightTheme,
        LocalInkOverride provides inkOverride,
        content = content,
    )
}
