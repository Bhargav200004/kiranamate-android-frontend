package com.kiranamate.app.network.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kiranamate.app.R
import com.kiranamate.app.ui.theme.DarkBackground
import com.kiranamate.app.ui.theme.DarkSurface
import com.kiranamate.app.ui.theme.ErrorRed
import com.kiranamate.app.ui.theme.KiraGreen
import com.kiranamate.app.ui.theme.KiraOrange
import com.kiranamate.app.ui.theme.OnDarkHigh
import com.kiranamate.app.ui.theme.OnDarkMedium
import kotlinx.coroutines.delay

private const val AUTO_RETRY_INTERVAL_MS = 5_000L
private const val MAX_AUTO_RETRIES = 10

/**
 * Full-screen overlay with two prioritized states:
 * 1. [isNetworkOffline] -> "No Internet Connection" (shown first whenever device
 *    Wi-Fi/mobile data is off; dismisses automatically when network returns).
 * 2. [isServerOffline]  -> "Server Unavailable" (shown when device has network
 *    but backend is unreachable; auto-retries up to [MAX_AUTO_RETRIES] times).
 */
@Composable
fun ServerOfflineOverlay(
    isNetworkOffline: Boolean,
    isServerOffline: Boolean,
    isChecking: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVisible = isNetworkOffline || isServerOffline
    val shouldAutoRetryServer = !isNetworkOffline && isServerOffline
    var autoRetryCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(shouldAutoRetryServer) {
        if (!shouldAutoRetryServer) {
            autoRetryCount = 0
            return@LaunchedEffect
        }
        autoRetryCount = 0
        repeat(MAX_AUTO_RETRIES) { attempt ->
            delay(AUTO_RETRY_INTERVAL_MS)
            autoRetryCount = attempt + 1
            onRetry()
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.94f),
        exit = fadeOut(tween(200)) + scaleOut(tween(200)),
        modifier = modifier
    ) {
        val icon = if (isNetworkOffline) Icons.Outlined.WifiOff else Icons.Outlined.CloudOff
        val iconTint = if (isNetworkOffline) KiraOrange else ErrorRed
        val iconDesc = stringResource(
            if (isNetworkOffline) R.string.cd_network_offline else R.string.cd_server_offline
        )
        val title = stringResource(
            if (isNetworkOffline) R.string.network_offline_title else R.string.server_offline_title
        )
        val subtitle = when {
            isNetworkOffline -> stringResource(R.string.network_offline_subtitle)
            autoRetryCount >= MAX_AUTO_RETRIES -> stringResource(R.string.server_offline_subtitle_exhausted)
            else -> stringResource(
                R.string.server_offline_subtitle_retrying,
                autoRetryCount,
                MAX_AUTO_RETRIES
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground.copy(alpha = 0.94f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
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
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            color = iconTint.copy(alpha = 0.15f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconDesc,
                        tint = iconTint,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnDarkHigh
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onRetry,
                    enabled = !isChecking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KiraGreen,
                        contentColor = DarkBackground,
                        disabledContainerColor = KiraGreen.copy(alpha = 0.5f),
                        disabledContentColor = DarkBackground
                    )
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = DarkBackground,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.action_try_again),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
