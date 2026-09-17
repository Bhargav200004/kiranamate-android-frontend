package com.example.kiranamate_android_frontend.home.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateInt
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AddItemScreen(modifier: Modifier = Modifier , toggle : Boolean) {
    val transition = updateTransition(
        targetState = toggle,
        label = null
    )
    val borderRadius by transition.animateInt(
        label = "Border radius animation",
        transitionSpec = {
            tween(
                durationMillis = 1000,
                easing = EaseOutCubic
            )
        },
        targetValueByState = { targetToggle ->
            if (targetToggle) 0 else 50
        }
    )
    val size by transition.animateDp(
        label = "Size animation",
        transitionSpec = {
            tween(
                durationMillis = 1000,
                easing = EaseOutCubic
            )
        },
        targetValueByState = { targetToggle ->
            if (targetToggle) 400.dp else 200.dp
        }
    )
    val color by transition.animateColor(
        label = "Size animation",
        transitionSpec = {
            tween(
                durationMillis = 1000,
                easing = EaseOutCubic
            )
        },
        targetValueByState = { targetToggle ->
            if (targetToggle) Color.Red else Color.Blue
        }
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(borderRadius))
                .background(color)
        )
    }
}