package com.example.kiranamate_android_frontend.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.kiranamate_android_frontend.R

// ─────────────────────────────────────────────────────────────────────────────
// Google Fonts provider  (certs declared in res/values/font_certs.xml)
// ─────────────────────────────────────────────────────────────────────────────

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

// ─────────────────────────────────────────────────────────────────────────────
// Font families — Plus Jakarta Sans for both display & body
// ─────────────────────────────────────────────────────────────────────────────

val bodyFontFamily = FontFamily(
    Font(
        googleFont    = GoogleFont("Plus Jakarta Sans"),
        fontProvider  = provider
    )
)

val displayFontFamily = FontFamily(
    Font(
        googleFont    = GoogleFont("Plus Jakarta Sans"),
        fontProvider  = provider
    )
)

// ─────────────────────────────────────────────────────────────────────────────
// Typography — every text style uses Plus Jakarta Sans
// ─────────────────────────────────────────────────────────────────────────────

private val baseline = Typography()

val AppTypography = Typography(
    displayLarge  = baseline.displayLarge.copy(fontFamily  = displayFontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = displayFontFamily),
    displaySmall  = baseline.displaySmall.copy(fontFamily  = displayFontFamily),
    headlineLarge  = baseline.headlineLarge.copy(fontFamily  = displayFontFamily),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = displayFontFamily),
    headlineSmall  = baseline.headlineSmall.copy(fontFamily  = displayFontFamily),
    titleLarge  = baseline.titleLarge.copy(fontFamily  = displayFontFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = displayFontFamily),
    titleSmall  = baseline.titleSmall.copy(fontFamily  = displayFontFamily),
    bodyLarge  = baseline.bodyLarge.copy(fontFamily  = bodyFontFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = bodyFontFamily),
    bodySmall  = baseline.bodySmall.copy(fontFamily  = bodyFontFamily),
    labelLarge  = baseline.labelLarge.copy(fontFamily  = bodyFontFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = bodyFontFamily),
    labelSmall  = baseline.labelSmall.copy(fontFamily  = bodyFontFamily),
)
