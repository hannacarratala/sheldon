package com.sheldon.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SheldonColorScheme = lightColorScheme(
    primary          = SheldonBlue,
    onPrimary        = SheldonBg,
    secondary        = SheldonGreen,
    onSecondary      = SheldonBg,
    background       = SheldonBg,
    onBackground     = SheldonText,
    surface          = SheldonSurface,
    onSurface        = SheldonText,
    error            = SheldonRed,
    onError          = SheldonBg
)

@Composable
fun SheldonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SheldonColorScheme,
        typography  = SheldonTypography,
        content     = content
    )
}
