package com.example.kiranamate_android_frontend.ui.theme

import androidx.compose.ui.graphics.Color

// Imported from the M3-generated palette in com.example.compose (Color.kt)
import com.example.compose.backgroundDark
import com.example.compose.errorDark
import com.example.compose.onSurfaceDark
import com.example.compose.onSurfaceVariantDark
import com.example.compose.outlineDark
import com.example.compose.outlineVariantDark
import com.example.compose.primaryContainerDark
import com.example.compose.primaryDark
import com.example.compose.secondaryDark
import com.example.compose.surfaceContainerDark
import com.example.compose.surfaceContainerLowDark
import com.example.compose.surfaceContainerHighDark

// ─────────────────────────────────────────────────────────────────────────────
// KiranaMate semantic colour tokens
// Mapped from the M3-generated dark palette so the whole UI stays consistent.
// ─────────────────────────────────────────────────────────────────────────────

/** Deep dark green-black — page / scaffold background. */
val DarkBackground   = backgroundDark           // 0xFF0F1512

/** Slightly elevated surface — cards, text-fields. */
val DarkSurface      = surfaceContainerLowDark  // 0xFF1A1D16

/** Card menus, dropdown backgrounds. */
val DarkSurfaceVar   = surfaceContainerHighDark // 0xFF282B24

/** Primary brand green — buttons, checkboxes, active states. */
val KiraGreen        = primaryDark              // 0xFF8BD6B6

/** Dimmed green container — nav-bar indicators, tinted backgrounds. */
val KiraGreenContainer = primaryContainerDark   // 0xFF00513B

/** Warm amber accent — greeting emoji, secondary highlights. */
val KiraOrange       = secondaryDark            // 0xFFF3BD6E

// ── Text hierarchy ────────────────────────────────────────────────────────────

/** Primary text — headings, item names, prices. */
val OnDarkHigh     = onSurfaceDark              // 0xFFE2E3D9

/** Secondary text — descriptions, labels. */
val OnDarkMedium   = onSurfaceVariantDark       // 0xFFC5C8BA

/** Disabled / hint text — placeholders, timestamps. */
val OnDarkDisabled = outlineDark                // 0xFF8E9285

// ── Structural ────────────────────────────────────────────────────────────────

/** Dividers, unfocused text-field borders. */
val DividerColor   = outlineVariantDark         // 0xFF44483D

// ── Semantic ─────────────────────────────────────────────────────────────────

/** Error / destructive actions. */
val ErrorRed       = errorDark                  // 0xFFFFB4AB

// ── Google Sign-In ────────────────────────────────────────────────────────────

/** White background for the Google button. */
val GoogleButtonBg   = Color(0xFFFFFFFF)

/** Near-black label text on the Google button. */
val GoogleButtonText = Color(0xFF1F1F1F)
