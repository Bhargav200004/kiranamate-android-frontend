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
import kotlinx.coroutines.launch
import kotlin.math.max

@Composable
fun GroupZigZagModalAnimation(
    isOpen: Boolean,
    groupItemListUiState: GroupItemListUiState,
    groupItemListViewModel: GroupItemListViewModel,
    onClearModelData : () -> Unit,
    onClose: () -> Unit
)
{

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthPx = maxWidth.value
        val maxHeightPx = maxHeight.value

        val modalTopMargin = 16f
        val modalBottomMargin = 16f
        val modalWidth = maxWidth - 32.dp

        val cartSize = 58f // Full size of the cart icon
        val cartRadius = cartSize / 2f
        val startX = maxWidthPx - 16f - cartRadius
        val endX = 16f + cartRadius

        val cartX = remember { Animatable(0f) }
        val cartY = remember { Animatable(0f) }
        var isFacingLeft by remember { mutableStateOf(true) }
        var isRevealing by remember { mutableStateOf(false) }
        var isContentReady by remember { mutableStateOf(false) }

        LaunchedEffect(isOpen) {
            if (isOpen) {
                isContentReady = false
                isRevealing = false

                isFacingLeft = false
                cartX.snapTo(maxWidthPx - 40f)
                cartY.snapTo(maxHeightPx - 40f)
                cartX.animateTo(maxWidthPx + 100f, tween(300))

                cartX.snapTo(startX)
                cartY.snapTo(modalTopMargin)
                isFacingLeft = true
                isRevealing = true


                val finalY = maxHeightPx - modalBottomMargin
                launch {
                    cartY.animateTo(finalY, tween(2400, easing = LinearEasing))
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
                        cartY.animateTo(modalTopMargin, tween(2400, easing = LinearEasing))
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

                    cartX.snapTo(maxWidthPx + 100f)
                    cartY.snapTo(maxHeightPx - 40f)

                    isFacingLeft = true
                    cartX.animateTo(maxWidthPx - 40f, tween(300))
                    onClearModelData()
                }
            }
        }

        if (isRevealing) {
            val currentHeight = max(0f, cartY.value - modalTopMargin).dp

            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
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



        if (isOpen && !isContentReady || (!isOpen && isRevealing)) {
            Icon(
                painter = painterResource(id = R.drawable.ic_cart_logo),
                contentDescription = "Cart",
                tint = Color.Unspecified,
                modifier = Modifier
                    .graphicsLayer {
                        translationX = (cartX.value - cartRadius).dp.toPx()
                        translationY = (cartY.value - cartSize).dp.toPx()

                        scaleX = if (isFacingLeft) -1f else 1f
                        rotationZ = if (isFacingLeft) 15f else -15f
                    }
                    .size(cartSize.dp)
            )
        }
    }
}

