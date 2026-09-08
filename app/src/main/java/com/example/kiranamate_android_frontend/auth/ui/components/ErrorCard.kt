package com.example.kiranamate_android_frontend.auth.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.auth.viewmodel.AuthError
import com.example.kiranamate_android_frontend.ui.theme.DarkBackground
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.ErrorRed
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraOrange
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium

/**
 * Full-screen graceful error overlay shown when [AuthError] is emitted.
 *
 * - [AuthError.NetworkUnavailable]  → 📡 "No internet connection"
 * - [AuthError.ServerUnreachable]   → 🔌 "Can't reach the server"
 * - [AuthError.Unknown]             → ⚠️  Generic message with detail text
 * - [AuthError.Cancelled]           → Nothing rendered (caller should not show this)
 */
@Composable
fun AuthErrorCard(
    error: AuthError,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (emoji, title, subtitle) = when (error) {
        is AuthError.NetworkUnavailable -> Triple(
            "📡",
            "No Internet Connection",
            "Please check your Wi-Fi or mobile data and try again."
        )
        is AuthError.ServerUnreachable -> Triple(
            "🔌",
            "Server Unreachable",
            "We couldn't connect to Kiranamate's servers. Please try again in a moment."
        )
        is AuthError.Unknown -> Triple(
            "⚠️",
            "Something Went Wrong",
            error.message
        )
        is AuthError.Cancelled -> return // Cancelled is silent — render nothing
    }

    // Scrim behind the card
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(300)) + scaleIn(tween(300), initialScale = 0.92f),
            exit  = fadeOut(tween(200)) + scaleOut(tween(200))
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .fillMaxWidth()
                    .background(
                        color = DarkSurface,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // ── Icon circle ───────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            color = when (error) {
                                is AuthError.NetworkUnavailable -> KiraOrange.copy(alpha = 0.15f)
                                is AuthError.ServerUnreachable  -> ErrorRed.copy(alpha = 0.15f)
                                else                            -> OnDarkMedium.copy(alpha = 0.10f)
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 36.sp
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Title ─────────────────────────────────────────────────────
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnDarkHigh
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                // ── Subtitle ──────────────────────────────────────────────────
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkMedium,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(28.dp))

                // ── Retry button ──────────────────────────────────────────────
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KiraGreen,
                        contentColor = DarkBackground
                    )
                ) {
                    Text(
                        text = "Try Again",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                // ── Dismiss text button ───────────────────────────────────────
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Dismiss",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnDarkMedium
                    )
                }
            }
        }
    }
}
