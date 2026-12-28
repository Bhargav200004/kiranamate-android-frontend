package com.example.kiranamate_android_frontend.home.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.R

data class NavItem(val title: String, val icon: ImageVector)

@Composable
fun BottomAnimatedSlidingCartBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0,
    onItemSelected: (Int) -> Unit
) {
    val items = listOf(
        NavItem(stringResource(R.string.nav_personal), Icons.Default.Person),
        NavItem(stringResource(R.string.nav_group), Icons.Default.Groups),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(100.dp)
            .background(Color.Unspecified)

    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val itemWidthPx = widthPx / items.size

        val animatedOffset by animateFloatAsState(
            targetValue = (selectedIndex * itemWidthPx) + (itemWidthPx / 2),
            animationSpec = spring(
                dampingRatio = 0.6f,
                stiffness = Spring.StiffnessLow
            ), label = "CartSlideAnimation"
        )

        val isDarkTheme = isSystemInDarkTheme()

//        MaterialTheme.colorScheme.primaryContainer

        val barColor = if (isDarkTheme) Color(0xFF008152) else Color(0xFFE8FCA8)

        val shadowColor = if (isDarkTheme) Color.Black.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.08f)

        // 1. Base Bar with Smooth, Sweeping U-Curve
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .align(Alignment.BottomCenter)

        ) {
            val path = Path().apply {
                val cornerRadius = 50f
                val cutoutRadius = 140f // Widened for a smooth sweep rather than a sharp pinch
                val cutoutDepth = 80f

                moveTo(0f, cornerRadius)
                quadraticTo(0f, 0f, cornerRadius, 0f)

                lineTo(animatedOffset - cutoutRadius, 0f)

                // Recalibrated control points for a smooth organic drop
                cubicTo(
                    animatedOffset - cutoutRadius * 0.5f, 0f,
                    animatedOffset - cutoutRadius * 0.6f, cutoutDepth,
                    animatedOffset, cutoutDepth
                )
                cubicTo(
                    animatedOffset + cutoutRadius * 0.6f, cutoutDepth,
                    animatedOffset + cutoutRadius * 0.5f, 0f,
                    animatedOffset + cutoutRadius, 0f
                )

                lineTo(size.width - cornerRadius, 0f)
                quadraticTo(size.width, 0f, size.width, cornerRadius)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            // Soft shadow layer
            drawPath(
                path = path,
                color = shadowColor,
            )
            // Main white body
            drawPath(
                path = path,
                color = barColor
            )
        }

        // 2. Navigation Touch Targets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex

                val iconAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 0f else 1f,
                    animationSpec = tween(300), label = "IconAlpha"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 0.5f else 1f,
                    animationSpec = tween(300), label = "IconScale"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onItemSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.height(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    alpha = iconAlpha
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }

        val density = LocalDensity.current
        // 3. Floating Trapezoid Cart with Soft Corners
        CartIndicator(
            icon = items[selectedIndex].icon,
            modifier = Modifier.offset{
                IntOffset(
                    x = (animatedOffset - with(density) { 36.dp.toPx() }).toInt(),
                    y = with(density) { 10.dp.roundToPx() }
                )
            }
        )
    }
}

@Composable
fun CartIndicator(icon: ImageVector, modifier: Modifier = Modifier) {
    // 1. Initialize Paint objects with the corner effect
    val cartPaint = remember {
        Paint().apply {
            color = Color(
                0xFFE9CC6E
            )
            isAntiAlias = true
            pathEffect = PathEffect.cornerPathEffect(18f) // Smooths the sharp edges
        }
    }

    val shadowPaint = remember {
        Paint().apply {
            color = Color.Black.copy(alpha = 0.15f)
            isAntiAlias = true
            pathEffect = PathEffect.cornerPathEffect(18f)
        }
    }

    Column(
        modifier = modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Softened Trapezoid Canvas
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(28.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val path = Path().apply {
                    val inset = size.width * 0.22f
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width - inset, size.height)
                    lineTo(inset, size.height)
                    close()
                }

                // 2. Use drawIntoCanvas to apply the custom Paint

                drawIntoCanvas { canvas ->
                    // Drop shadow for the cart body
                    canvas.save()
                    canvas.translate(0f, 4f) // Offset shadow slightly down
                    canvas.drawPath(path, shadowPaint)
                    canvas.restore()

                    // Main white cart body with rounded corners
                    canvas.drawPath(path, cartPaint)
                }
            }

            Crossfade(
                targetState = icon,
                animationSpec = tween(durationMillis = 350),
                modifier = Modifier.padding(2.dp),
                label = "CartIconTransition"
            ) { currentIcon ->
                Icon(
                    imageVector = currentIcon,
                    contentDescription = stringResource(R.string.cd_active_screen),
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.surface
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.width(36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Wheel()
            Wheel()
        }
    }
}

@Composable
fun Wheel() {
    Box(
        modifier = Modifier
            .size(12.dp)
            .background(Color(0xFF4A4A4A), CircleShape) // Softer grey than harsh black
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .background(Color.White, CircleShape)
        )
    }
}