package com.example.kiranamate_android_frontend.groupItemList.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListUiState
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListViewModel
import com.example.kiranamate_android_frontend.item.ui.components.AddAndUpdateItemForm
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListUiState
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel
import kotlinx.coroutines.launch
import kotlin.math.max



@Composable
fun GroupZigZagModalAnimation(
    isOpen: Boolean,
    groupItemListUiState: GroupItemListUiState,
    groupItemListViewModel: GroupItemListViewModel,
    onClearModelData : () -> Unit,
    onAnimatingChange: (Boolean) -> Unit,
    onClose: () -> Unit
)
{

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthDp = maxWidth.value
        val maxHeightDp = maxHeight.value

        val modalTopMargin = 16f
        val modalBottomMargin = 16f
        val modalWidth = maxWidth - 32.dp
        val maxModalHeight = max(0f, maxHeightDp - modalTopMargin - modalBottomMargin)

        val cartSize = 58f
        val cartRadius = cartSize / 2f
        val startX = maxWidthDp - 16f - cartRadius
        val endX = 16f + cartRadius

        val cartX = remember { Animatable(0f) }
        // Normalized 0f..1f progress instead of a fixed Y target
        val revealProgress = remember { Animatable(0f) }
        var isFacingLeft by remember { mutableStateOf(true) }
        var isRevealing by remember { mutableStateOf(false) }
        var isContentReady by remember { mutableStateOf(false) }

        LaunchedEffect(isOpen) {
            if (isOpen) {
                onAnimatingChange(true)
                isContentReady = false
                isRevealing = false

                isFacingLeft = false
                cartX.snapTo(maxWidthDp - 40f)
                revealProgress.snapTo(1f) // Start cart near bottom for the exit slide
                cartX.animateTo(maxWidthDp + 100f, tween(300))

                cartX.snapTo(startX)
                revealProgress.snapTo(0f)
                isFacingLeft = true
                isRevealing = true

                // Animate progress 0f -> 1f instead of a stale maxHeightPx
                launch {
                    revealProgress.animateTo(1f, tween(2400, easing = LinearEasing))
                }

                cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
                isFacingLeft = false
                cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
                isFacingLeft = true
                cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
                isFacingLeft = false
                cartX.animateTo(startX, tween(600, easing = EaseInOutSine))

                isContentReady = true
            } else {
                if (isRevealing) {
                    isContentReady = false

                    launch {
                        revealProgress.animateTo(0f, tween(2400, easing = LinearEasing))
                    }

                    isFacingLeft = true
                    cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
                    isFacingLeft = false
                    cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
                    isFacingLeft = true
                    cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
                    isFacingLeft = false
                    cartX.animateTo(startX, tween(600, easing = EaseInOutSine))

                    isRevealing = false

                    cartX.snapTo(maxWidthDp + 100f)
                    revealProgress.snapTo(1f)

                    isFacingLeft = true
                    cartX.animateTo(maxWidthDp - 40f, tween(300))
                    onClearModelData()
                    onAnimatingChange(false)
                }
            }
        }

        if (isRevealing) {
            // Always stays in sync with the live maxHeight
            val currentHeight = (maxModalHeight * revealProgress.value).dp

            Box(
                modifier = Modifier
                    .padding(top = modalTopMargin.dp)
                    .align(Alignment.TopCenter)
                    .width(modalWidth)
                    .height(currentHeight)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AddAndUpdateGroupItemForm(
                    uiState = groupItemListUiState,
                    viewModel = groupItemListViewModel,
                    onClose = onClose
                )
            }
        }

        if ((isOpen && !isContentReady) || (!isOpen && isRevealing)) {
            val currentCartY = modalTopMargin + (maxModalHeight * revealProgress.value)

            Icon(
                painter = painterResource(id = R.drawable.ic_cart_logo),
                contentDescription = "Cart",
                tint = Color.Unspecified,
                modifier = Modifier
                    .graphicsLayer {
                        translationX = (cartX.value - cartRadius).dp.toPx()
                        translationY = (currentCartY - cartSize).dp.toPx()

                        scaleX = if (isFacingLeft) -1f else 1f
                        rotationZ = if (isFacingLeft) 15f else -15f
                    }
                    .size(cartSize.dp)
            )
        }
    }
}

