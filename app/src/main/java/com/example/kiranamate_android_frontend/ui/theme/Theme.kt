package com.example.kiranamate_android_frontend.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.example.compose.backgroundDark
import com.example.compose.errorContainerDark
import com.example.compose.errorDark
import com.example.compose.inversePrimaryDark
import com.example.compose.inverseOnSurfaceDark
import com.example.compose.inverseSurfaceDark
import com.example.compose.onBackgroundDark
import com.example.compose.onErrorContainerDark
import com.example.compose.onErrorDark
import com.example.compose.onPrimaryContainerDark
import com.example.compose.onPrimaryDark
import com.example.compose.onSecondaryContainerDark
import com.example.compose.onSecondaryDark
import com.example.compose.onSurfaceDark
import com.example.compose.onSurfaceVariantDark
import com.example.compose.onTertiaryContainerDark
import com.example.compose.onTertiaryDark
import com.example.compose.outlineDark
import com.example.compose.outlineVariantDark
import com.example.compose.primaryContainerDark
import com.example.compose.primaryDark
import com.example.compose.scrimDark
import com.example.compose.secondaryContainerDark
import com.example.compose.secondaryDark
import com.example.compose.surfaceBrightDark
import com.example.compose.surfaceContainerDark
import com.example.compose.surfaceContainerHighDark
import com.example.compose.surfaceContainerHighestDark
import com.example.compose.surfaceContainerLowDark
import com.example.compose.surfaceContainerLowestDark
import com.example.compose.surfaceDark
import com.example.compose.surfaceDimDark
import com.example.compose.surfaceVariantDark
import com.example.compose.tertiaryContainerDark
import com.example.compose.tertiaryDark

// ─────────────────────────────────────────────────────────────────────────────
// Dark-only color scheme — KiranaMate is a dark-first app
// ─────────────────────────────────────────────────────────────────────────────

private val darkScheme = darkColorScheme(
    primary                  = primaryDark,
    onPrimary                = onPrimaryDark,
    primaryContainer         = primaryContainerDark,
    onPrimaryContainer       = onPrimaryContainerDark,
    secondary                = secondaryDark,
    onSecondary              = onSecondaryDark,
    secondaryContainer       = secondaryContainerDark,
    onSecondaryContainer     = onSecondaryContainerDark,
    tertiary                 = tertiaryDark,
    onTertiary               = onTertiaryDark,
    tertiaryContainer        = tertiaryContainerDark,
    onTertiaryContainer      = onTertiaryContainerDark,
    error                    = errorDark,
    onError                  = onErrorDark,
    errorContainer           = errorContainerDark,
    onErrorContainer         = onErrorContainerDark,
    background               = backgroundDark,
    onBackground             = onBackgroundDark,
    surface                  = surfaceDark,
    onSurface                = onSurfaceDark,
    surfaceVariant           = surfaceVariantDark,
    onSurfaceVariant         = onSurfaceVariantDark,
    outline                  = outlineDark,
    outlineVariant           = outlineVariantDark,
    scrim                    = scrimDark,
    inverseSurface           = inverseSurfaceDark,
    inverseOnSurface         = inverseOnSurfaceDark,
    inversePrimary           = inversePrimaryDark,
    surfaceDim               = surfaceDimDark,
    surfaceBright            = surfaceBrightDark,
    surfaceContainerLowest   = surfaceContainerLowestDark,
    surfaceContainerLow      = surfaceContainerLowDark,
    surfaceContainer         = surfaceContainerDark,
    surfaceContainerHigh     = surfaceContainerHighDark,
    surfaceContainerHighest  = surfaceContainerHighestDark,
)

// ─────────────────────────────────────────────────────────────────────────────
// App theme — always dark, Plus Jakarta Sans typography
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun Kiranamate_android_frontendTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = darkScheme,
        typography  = AppTypography,   // defined in Type.kt (Plus Jakarta Sans)
        content     = content
    )
}
