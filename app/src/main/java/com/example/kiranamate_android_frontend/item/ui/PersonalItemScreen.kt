package com.example.kiranamate_android_frontend.item.ui

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.home.components.placeholder.EmptyListPlaceholder
import com.example.kiranamate_android_frontend.item.ui.components.AddAndUpdateItemForm
import com.example.kiranamate_android_frontend.item.ui.components.ItemList
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListUiState
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel
import kotlinx.coroutines.launch
import kotlin.math.max

@Composable
fun PersonalItemScreen(
    itemListUiState: ItemListUiState,
    itemListViewModel: ItemListViewModel
) {
    var isModalAnimating by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 55.dp)
        ) {
            if (itemListUiState.items.isEmpty()) {
                EmptyListPlaceholder()
            } else {
                ItemList(
                    groupedItems = itemListUiState.groupedItem,
                    itemListViewModel = itemListViewModel,
                    itemListUiState = itemListUiState
                )
            }
        }

        // 2. Modal always has full height, so it won't jump when closing
        ZigZagModalAnimation(
            isOpen = itemListUiState.isModalOpen,
            onClose = { itemListViewModel.isModelClose() },
            onClearModelData = { itemListViewModel.cleanForm() },
            onAnimatingChange = { isModalAnimating = it },
            itemListUiState = itemListUiState,
            itemListViewModel = itemListViewModel
        )

        // 3. Keep FAB hidden until both isModalOpen and the closing animation are done
        AnimatedVisibility(
            visible = !itemListUiState.isModalOpen && !isModalAnimating,
            modifier = Modifier
                .navigationBarsPadding()
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 81.dp) // 55.dp + 26.dp
        ) {
            FloatingActionButton(
                onClick = { itemListViewModel.isModelOpen() },
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.action_add_item))
            }
        }
    }
}

@Composable
fun ZigZagModalAnimation(
    isOpen: Boolean,
    itemListUiState: ItemListUiState,
    itemListViewModel: ItemListViewModel,
    onClearModelData: () -> Unit,
    onAnimatingChange: (Boolean) -> Unit,
    onClose: () -> Unit
) {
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
                AddAndUpdateItemForm(
                    uiState = itemListUiState,
                    viewModel = itemListViewModel,
                    onClose = onClose
                )
            }
        }

        if ((isOpen && !isContentReady) || (!isOpen && isRevealing)) {
            val currentCartY = modalTopMargin + (maxModalHeight * revealProgress.value)

            Icon(
                painter = painterResource(id = R.drawable.ic_cart_logo),
                contentDescription = stringResource(R.string.cd_cart),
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

//@Composable
//fun ZigZagModalAnimation(
//    isOpen: Boolean,
//    itemListUiState : ItemListUiState,
//    itemListViewModel : ItemListViewModel,
//    onClearModelData : () -> Unit,
//    onClose: () -> Unit
//)
//{
//
//    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
//        val maxWidthPx = maxWidth.value
//        val maxHeightPx = maxHeight.value
//
//        val modalTopMargin = 16f
//        val modalBottomMargin = 16f
//        val modalWidth = maxWidth - 32.dp
//
//        val cartSize = 58f // Full size of the cart icon
//        val cartRadius = cartSize / 2f
//        val startX = maxWidthPx - 16f - cartRadius
//        val endX = 16f + cartRadius
//
//        val cartX = remember { Animatable(0f) }
//        val cartY = remember { Animatable(0f) }
//        var isFacingLeft by remember { mutableStateOf(true) }
//        var isRevealing by remember { mutableStateOf(false) }
//        var isContentReady by remember { mutableStateOf(false) }
//
//        LaunchedEffect(isOpen) {
//            if (isOpen) {
//                isContentReady = false
//                isRevealing = false
//
//                isFacingLeft = false
//                cartX.snapTo(maxWidthPx - 40f)
//                cartY.snapTo(maxHeightPx - 40f)
//                cartX.animateTo(maxWidthPx + 100f, tween(300))
//
//                cartX.snapTo(startX)
//                cartY.snapTo(modalTopMargin)
//                isFacingLeft = true
//                isRevealing = true
//
//
//                val finalY = maxHeightPx - modalBottomMargin
//                launch {
//                    cartY.animateTo(finalY, tween(2400, easing = LinearEasing))
//                }
//
//                cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
//
//                isFacingLeft = false
//                cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
//
//                isFacingLeft = true
//                cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
//
//                isFacingLeft = false
//                cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
//
//
//                isContentReady = true
//
//            } else {
//                if (isRevealing) {
//                    isContentReady = false
//
//
//                    launch {
//                        cartY.animateTo(modalTopMargin, tween(2400, easing = LinearEasing))
//                    }
//
//                    isFacingLeft = true
//                    cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
//
//                    isFacingLeft = false
//                    cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
//
//                    isFacingLeft = true
//                    cartX.animateTo(endX, tween(600, easing = EaseInOutSine))
//
//                    isFacingLeft = false
//                    cartX.animateTo(startX, tween(600, easing = EaseInOutSine))
//
//
//                    isRevealing = false
//
//                    cartX.snapTo(maxWidthPx + 100f)
//                    cartY.snapTo(maxHeightPx - 40f)
//
//                    isFacingLeft = true
//                    cartX.animateTo(maxWidthPx - 40f, tween(300))
//                    onClearModelData()
//                }
//            }
//        }
//
//        if (isRevealing) {
//            val currentHeight = max(0f, cartY.value - modalTopMargin).dp
//
//            Box(
//                modifier = Modifier
//                    .padding(top = 16.dp)
//                    .align(Alignment.TopCenter)
//                    .width(modalWidth)
//                    .height(currentHeight)
//                    .clip(RoundedCornerShape(16.dp))
//
//            ) {
//                AddAndUpdateItemForm(
//                    uiState = itemListUiState,
//                    viewModel = itemListViewModel,
//                    onClose = onClose
//                )
//            }
//        }
//
//
//
//        if (isOpen && !isContentReady || (!isOpen && isRevealing)) {
//            Icon(
//                painter = painterResource(id = R.drawable.ic_cart_logo),
//                contentDescription = "Cart",
//                tint = Color.Unspecified,
//                modifier = Modifier
//                    .graphicsLayer {
//                        translationX = (cartX.value - cartRadius).dp.toPx()
//                        translationY = (cartY.value - cartSize).dp.toPx()
//
//                        scaleX = if (isFacingLeft) -1f else 1f
//                        rotationZ = if (isFacingLeft) 15f else -15f
//                    }
//                    .size(cartSize.dp)
//            )
//        }
//    }
//}