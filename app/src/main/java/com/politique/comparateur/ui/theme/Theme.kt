package com.politique.comparateur.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Clair = lightColorScheme()
private val Sombre = darkColorScheme()

@Composable
fun ComparateurTheme(
    sombre: Boolean = isSystemInDarkTheme(),
    contenu: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (sombre) Sombre else Clair,
        content = contenu
    )
}
