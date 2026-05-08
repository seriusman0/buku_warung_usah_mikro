package com.bukuwarung.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColors = lightColorScheme(
    primary                = Green900,
    onPrimary              = White,
    primaryContainer       = Green100,
    onPrimaryContainer     = Green900,
    secondary              = Blue700,
    onSecondary            = White,
    secondaryContainer     = Blue100,
    onSecondaryContainer   = Blue900,
    tertiary               = Amber700,
    onTertiary             = White,
    tertiaryContainer      = Amber100,
    onTertiaryContainer    = Color(0xFF3E2723),
    error                  = ErrorRed,
    onError                = White,
    errorContainer         = Color(0xFFFFCDD2),
    onErrorContainer       = ErrorRed,
    background             = Green50,
    onBackground           = Gray900,
    surface                = White,
    onSurface              = Gray900,
    surfaceVariant         = Green100,
    onSurfaceVariant       = Color(0xFF3E4D3F),
    outline                = Gray300,
)

@Composable
fun BukuWarungTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography,
        content = content
    )
}
