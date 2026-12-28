package com.example.kiranamate_android_frontend.auth.ui


import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Transparent router composable for the Splash destination.
 *
 * The [viewModel] is passed in from [MainActivity] (via AppNavigation) so that
 * both [MainActivity.setKeepOnScreenCondition] and this composable share the
 * EXACT same instance — preventing the double-call bug that occurred when
 * hiltViewModel() created a second instance scoped to the NavBackStackEntry.
 */
@Composable
fun SplashScreen() {
    KiranamateSplashScreen()
}

@Composable
fun KiranamateSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        var isStartAnimation by remember { mutableStateOf(false) }

        // 1. Cart moves left
        val animatedMoveCart by animateDpAsState(
            targetValue = if (isStartAnimation) (-100).dp else 0.dp,
            animationSpec = tween(KiranamateAnimSpec.ANIM_DURATION),
            label = "CartMove"
        )

        // 2. Text moves right to dynamically clear space and balance the composition
        val animatedMoveText by animateDpAsState(
            targetValue = if (isStartAnimation) 50.dp else 0.dp,
            animationSpec = tween(KiranamateAnimSpec.ANIM_DURATION),
            label = "TextMove"
        )

        val animatedScaleCart by animateFloatAsState(
            targetValue = if (isStartAnimation) 1.5f else 0.8f,
            animationSpec = tween(KiranamateAnimSpec.ANIM_DURATION),
            label = "CartScale"
        )

        LaunchedEffect(key1 = true) {
            while (true) {
                isStartAnimation = true
                delay((KiranamateAnimSpec.ANIM_DURATION.toLong() + 700).milliseconds)
                isStartAnimation = false
                delay((KiranamateAnimSpec.ANIM_DURATION.toLong() + 800).milliseconds)
            }
        }

        // Animated Text Group
        KiranamateTextLoader(
            modifier = Modifier.offset(x = animatedMoveText),
            isStartAnimation = isStartAnimation
        )

        // Animated Cart Logo
        Icon(
            painter = painterResource(id = R.drawable.ic_cart_logo),
            contentDescription = stringResource(R.string.cd_kiranamate_cart_logo),
            tint = Color.Unspecified,
            modifier = Modifier
                .offset(x = animatedMoveCart)
                .scale(animatedScaleCart)
                .size(64.dp)
        )
    }
}

@Composable
private fun KiranamateTextLoader(modifier: Modifier, isStartAnimation: Boolean) {
    val brandName = stringResource(R.string.brand_name)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        brandName.forEachIndexed { index, char ->
            // Divisor increased slightly so the fade wave finishes before the movement stops
            val delay = index * (KiranamateAnimSpec.ANIM_DURATION / (brandName.length + 2))
            AnimatedLetter(
                letter = char.toString(),
                isVisible = isStartAnimation,
                delay = delay
            )
        }
    }
}

@Composable
private fun AnimatedLetter(letter: String, isVisible: Boolean, delay: Int) {
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = KiranamateAnimSpec.ANIM_DURATION / 2,
            delayMillis = delay
        ),
        label = "LetterAlpha"
    )

    Text(
        text = letter,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.headlineLarge.copy(
            color = Color.White,
            letterSpacing = 2.sp
        ),
        modifier = Modifier.alpha(animatedAlpha)
    )
}

object KiranamateAnimSpec {
    const val ANIM_DURATION = 1600
}
