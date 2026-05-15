package com.logiflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

// ─── LogiFlow Dark Color Scheme ───────────────────────────────────────────────
private val LogiFlowDarkColors = darkColorScheme(
    // Primary
    primary             = Blue500,
    onPrimary           = White,
    primaryContainer    = Color(0xFF1E3A5F),
    onPrimaryContainer  = Blue300,

    // Secondary
    secondary           = Cyan500,
    onSecondary         = Navy900,
    secondaryContainer  = Color(0xFF0C3340),
    onSecondaryContainer = Cyan200,

    // Tertiary
    tertiary            = Violet500,
    onTertiary          = White,
    tertiaryContainer   = Color(0xFF2D1E4E),
    onTertiaryContainer = Violet400,

    // Background & Surface
    background          = Navy900,
    onBackground        = Gray100,
    surface             = Navy800,
    onSurface           = Gray100,
    surfaceVariant      = Navy700,
    onSurfaceVariant    = Gray400,

    // Inverse (for snackbars, tooltips)
    inverseSurface      = Gray200,
    inverseOnSurface    = Navy900,
    inversePrimary      = Blue600,

    // Error
    error               = Rose500,
    onError             = White,
    errorContainer      = Color(0xFF3B0A0A),
    onErrorContainer    = Rose400,

    // Outline
    outline             = Navy600,
    outlineVariant      = Navy700,

    // Scrim
    scrim               = Color(0x80000000),
)

@Composable
fun LogiFlowTheme(
    content: @Composable () -> Unit
) {
    // Make status bar and nav bar match our dark bg
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Navy900,
            darkIcons = false
        )
    }

    MaterialTheme(
        colorScheme = LogiFlowDarkColors,
        typography  = LogiFlowTypography,
        content     = content
    )
}
