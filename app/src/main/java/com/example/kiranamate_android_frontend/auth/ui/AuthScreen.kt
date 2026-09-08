package com.example.kiranamate_android_frontend.auth.ui

import android.app.Activity
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.kiranamate_android_frontend.ui.theme.DividerColor
import com.example.kiranamate_android_frontend.ui.theme.GoogleButtonBg
import com.example.kiranamate_android_frontend.ui.theme.GoogleButtonText
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraOrange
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
    onNavigateToHome: () -> Unit,
    // hiltViewModel() replaces viewModel() — Hilt provides AuthRepository automatically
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
        WelcomeDialog(
            isNewUser = isNew,
            onDismiss = {
                viewModel.clearSuccess()
                onNavigateToHome()
            }
        )
    }

    // ── Main Scaffold (no SnackbarHost — errors handled via ErrorCard overlay) ─
    Scaffold(
        containerColor = DarkBackground,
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
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1F12),  // very dark green tint at top
                        DarkBackground      // pure black at bottom
                    )
                )
            ),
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
                        .size(108.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D3D22)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo_placeholder),
                        contentDescription = "Kiranamate logo",
                        modifier = Modifier.size(68.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── App Name ─────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700, delayMillis = 100))
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = KiraGreen, fontWeight = FontWeight.ExtraBold)) {
                            append("Kirana")
                        }
                        withStyle(SpanStyle(color = KiraOrange, fontWeight = FontWeight.ExtraBold)) {
                            append("mate")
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
                    text = "Your neighbourhood store, delivered.",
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
                            text = "  Sign in to continue  ",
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
                        text = "By continuing, you agree to our Terms of Service\nand Privacy Policy.",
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
                    text = "Continue with Google",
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
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A1A),
        titleContentColor = KiraGreen,
        textContentColor = OnDarkMedium,
        title = {
            Text(
                text = if (isNewUser) "Welcome to Kiranamate! 🎉" else "Welcome back! 👋",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = KiraGreen,
                    fontSize = 20.sp
                )
            )
        },
        text = {
            Text(
                text = if (isNewUser)
                    "Your account is all set up. Discover fresh groceries and daily essentials from your neighbourhood store."
                else
                    "Great to see you again! Your cart and orders are ready and waiting.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = KiraGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isNewUser) "Start Shopping" else "Go to Home",
                    color = DarkBackground,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}
