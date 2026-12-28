package com.example.kiranamate_android_frontend.auth.ui

import android.app.Activity
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.BuildConfig
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.auth.ui.components.AuthErrorCard
import com.example.kiranamate_android_frontend.auth.viewmodel.AuthState
import com.example.kiranamate_android_frontend.auth.viewmodel.AuthViewModel
import com.example.kiranamate_android_frontend.ui.theme.DarkBackground
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.DarkSurfaceVar
import com.example.kiranamate_android_frontend.ui.theme.DividerColor
import com.example.kiranamate_android_frontend.ui.theme.GoogleButtonBg
import com.example.kiranamate_android_frontend.ui.theme.GoogleButtonText
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraGreenContainer
import com.example.kiranamate_android_frontend.ui.theme.KiraOrange
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

private const val TAG = "AuthScreen"

// ─────────────────────────────────────────────────────────────────────────────
// Stateful container — wires ViewModel, Credential Manager, and NavHost events
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AuthScreen(
    onNavigateToHome: (userName: String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ── Credential Manager launcher ───────────────────────────────────────────
    fun launchGoogleSignIn() {
        scope.launch {
            try {
                val googleIdOption = GetSignInWithGoogleOption.Builder(BuildConfig.CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(
                    request = request,
                    context = context as Activity
                )

                val googleIdToken = GoogleIdTokenCredential
                    .createFrom(result.credential.data)
                    .idToken

                viewModel.onGoogleSignInResult(googleIdToken)

            } catch (e: GetCredentialCancellationException) {
                // User dismissed the picker — return silently to Idle
                viewModel.onGoogleSignInCancelled()
            } catch (e: Exception) {
                Log.e(TAG, "Credential Manager error", e)
                viewModel.onGoogleSignInError(e)
            }
        }
    }

    // ── Success dialog ────────────────────────────────────────────────────────
    if (state is AuthState.Success) {
        val isNew = (state as AuthState.Success).isNewUser
        val userName = (state as AuthState.Success).userName
        WelcomeDialog(
            isNewUser = isNew,
            userName = userName,
            onDismiss = {
                viewModel.clearSuccess()
                onNavigateToHome(userName)
            }
        )
    }

    // ── Main Scaffold (no SnackbarHost — errors handled via ErrorCard overlay) ─
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Background content
            AuthContent(
                state = state,
                onGoogleSignInClick = { launchGoogleSignIn() },
                modifier = Modifier.padding(innerPadding)
            )

            // Error overlay — shown on top of everything when state is Error
            if (state is AuthState.Error) {
                AuthErrorCard(
                    error = (state as AuthState.Error).error,
                    onRetry = {
                        viewModel.clearError()
                        launchGoogleSignIn()
                    },
                    onDismiss = { viewModel.clearError() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Stateless UI — pure composable, easy to preview
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AuthContent(
    state: AuthState,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLoading = state is AuthState.Loading

    // Stagger visibility for a polished fade-in-up entry
    var visible by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)           // caps width on tablets/foldables
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            Spacer(Modifier.weight(1f))

            // ── Logo ─────────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600)) + slideInVertically(
                    tween(600, easing = { it }),
                    initialOffsetY = { it / 3 }
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(264.dp),
//                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.kiranamate_logo_800),
                        contentDescription = stringResource(R.string.cd_kiranamate_logo),
                        modifier = Modifier.fillMaxSize(1f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── App Name ─────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700, delayMillis = 100))
            ) {
                val brandPrefix = stringResource(R.string.auth_brand_prefix)
                val brandSuffix = stringResource(R.string.auth_brand_suffix)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = KiraGreen, fontWeight = FontWeight.ExtraBold)) {
                            append(brandPrefix)
                        }
                        withStyle(SpanStyle(color = KiraOrange, fontWeight = FontWeight.ExtraBold)) {
                            append(brandSuffix)
                        }
                    },
                    fontSize = 40.sp,
                    letterSpacing = (-1).sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(10.dp))

            // ── Tagline ───────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700, delayMillis = 200))
            ) {
                Text(
                    text = stringResource(R.string.auth_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = OnDarkMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.weight(1f))

            // ── Divider + Sign-In Button ──────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700, delayMillis = 300))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = DividerColor
                        )
                        Text(
                            text = stringResource(R.string.auth_sign_in_divider),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnDarkMedium
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = DividerColor
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // ── Google Sign-In Button ─────────────────────────────────
                    GoogleSignInButton(
                        isLoading = isLoading,
                        onClick = onGoogleSignInClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(20.dp))

                    // ── Legal notice ──────────────────────────────────────────
                    Text(
                        text = stringResource(R.string.auth_legal_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnDarkMedium.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Google Sign-In Button
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun GoogleSignInButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "buttonScale"
    )

    Button(
        onClick = { onClick.invoke() },
        enabled = !isLoading,
        modifier = modifier
            .height(56.dp)
            .scale(scale)
            .pointerInput(isLoading) {
                detectTapGestures(
                    onPress = {
                        if (!isLoading) {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        }
                    },
                    onTap = {
                        if (!isLoading) onClick()
                    }
                )
            },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoogleButtonBg,
            contentColor = GoogleButtonText,
            disabledContainerColor = GoogleButtonBg.copy(alpha = 0.6f),
            disabledContentColor = GoogleButtonText.copy(alpha = 0.4f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = KiraGreen,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_google_logo),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.auth_google_sign_in),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoogleButtonText
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Welcome / Welcome Back Dialog
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WelcomeDialog(
    isNewUser: Boolean,
    userName: String,
    onDismiss: () -> Unit
) {
    val defaultName = stringResource(R.string.welcome_default_name)
    val firstName = userName.trim().split(" ").firstOrNull().orEmpty().ifBlank { defaultName }
    val accentColor = if (isNewUser) KiraGreen else KiraOrange

    val infiniteTransition = rememberInfiniteTransition(label = "WelcomePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "IconPulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(260)) + scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialScale = 0.88f
            )
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                color = DarkSurface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ── Top Gradient Hero Banner ──────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.18f),
                                        DarkSurface
                                    )
                                )
                            )
                            .padding(top = 28.dp, bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Decorative outer glow ring
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .scale(pulseScale)
                                .background(
                                    color = accentColor.copy(alpha = 0.12f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .background(
                                        color = accentColor.copy(alpha = 0.22f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isNewUser) Icons.Rounded.AutoAwesome else Icons.Rounded.WavingHand,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    // ── Status Pill ───────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .background(
                                color = accentColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isNewUser) R.string.welcome_badge_new else R.string.welcome_badge_returning
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = accentColor
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // ── Personalized Title & Subtitle ─────────────────────────
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(
                                if (isNewUser) R.string.welcome_title_new else R.string.welcome_title_returning,
                                firstName
                            ),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnDarkHigh
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stringResource(
                                if (isNewUser) R.string.welcome_subtitle_new else R.string.welcome_subtitle_returning
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnDarkMedium,
                            textAlign = TextAlign.Center,
                            lineHeight = 21.sp
                        )

                        Spacer(Modifier.height(20.dp))

                        // ── Feature Highlight Rows ────────────────────────────
                        if (isNewUser) {
                            WelcomeHighlightRow(
                                icon = Icons.Rounded.ShoppingBag,
                                title = stringResource(R.string.welcome_feature_personal_title),
                                subtitle = stringResource(R.string.welcome_feature_personal_subtitle),
                                accentColor = KiraGreen
                            )
                            Spacer(Modifier.height(10.dp))
                            WelcomeHighlightRow(
                                icon = Icons.Rounded.Groups,
                                title = stringResource(R.string.welcome_feature_groups_title),
                                subtitle = stringResource(R.string.welcome_feature_groups_subtitle),
                                accentColor = KiraOrange
                            )
                        } else {
                            WelcomeHighlightRow(
                                icon = Icons.Rounded.CheckCircle,
                                title = stringResource(R.string.welcome_feature_synced_title),
                                subtitle = stringResource(R.string.welcome_feature_synced_subtitle),
                                accentColor = KiraGreen
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        // ── Primary CTA Button ────────────────────────────────
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KiraGreen,
                                contentColor = DarkBackground
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isNewUser) R.string.welcome_cta_new else R.string.welcome_cta_returning
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = DarkBackground
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = DarkBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeHighlightRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = DarkSurfaceVar.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = accentColor.copy(alpha = 0.15f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = OnDarkHigh
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnDarkMedium
            )
        }
    }
}
