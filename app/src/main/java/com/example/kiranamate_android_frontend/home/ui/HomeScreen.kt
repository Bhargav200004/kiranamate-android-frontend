package com.example.kiranamate_android_frontend.home.ui

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.home.components.AddAndUpdateItemForm
import com.example.kiranamate_android_frontend.home.components.HomeScreenItemList
import com.example.kiranamate_android_frontend.home.components.HomeScreenTopBar
import com.example.kiranamate_android_frontend.home.components.placeholder.EmptyListPlaceholder
import com.example.kiranamate_android_frontend.home.viewmodel.HomeViewModel
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListUiState
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListViewModel
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraGreenContainer
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import kotlinx.coroutines.launch
import kotlin.math.max

// ─────────────────────────────────────────────────────────────────────────────
// Avatar colour helper
// ─────────────────────────────────────────────────────────────────────────────




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName : String,
    onNavigateToAuth: () -> Unit,
    itemListViewModel: ItemListViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel         = hiltViewModel()
) {
    val uiState       by itemListViewModel.uiState.collectAsStateWithLifecycle()
    val homeAuthState by homeViewModel.state.collectAsStateWithLifecycle()
    val filteredItems by itemListViewModel.filteredItems.collectAsStateWithLifecycle()
    val searchQuery   by itemListViewModel.searchQuery.collectAsStateWithLifecycle()

    LaunchedEffect(homeAuthState.navigateToAuth) {
        if (homeAuthState.navigateToAuth) {
            homeViewModel.onNavigatedToAuth()
            onNavigateToAuth()
        }
    }


    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            itemListViewModel.onSessionExpiredHandled()
            homeViewModel.handleSessionExpired()
        }
    }


    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = itemListViewModel::cancelDelete,
            shape = RoundedCornerShape(24.dp), // Smooth, modern corners
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                // Circular background for the error icon to make it pop
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete icon",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Remove item?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "\"${uiState.pendingDeleteItem?.itemName ?: "This item"}\" will be permanently removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                // High-emphasis filled button for the primary destructive action
                Button(
                    onClick = itemListViewModel::confirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Remove",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                // Low-emphasis text button for the safe cancel action
                TextButton(
                    onClick = itemListViewModel::cancelDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }



    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
                HomeScreenTopBar(user = userName , onLogout = {homeViewModel.logout()})
        },
        bottomBar = {
//            KiranaBottomNav(
//                onItemsClick   = { /* already on home */ },
//                onAddItemClick = { itemListViewModel.openAddSheet() },
//                selectedIndex  = 0
//            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KiraGreen, strokeWidth = 2.5.dp)
                    }
                }
                uiState.error != null -> {
                    ErrorPlaceholder(
                        message = uiState.error!!,
                        onRetry = { itemListViewModel.clearError(); itemListViewModel.loadItems() }
                    )
                }
                else -> {

                    AdvancedShoppingScreen(
                        filteredItems = filteredItems,
                        itemListUiState = uiState,
                        itemListViewModel = itemListViewModel
                    )

                }
            }
        }
    }
}


@Composable
fun AdvancedShoppingScreen(
    filteredItems: List<Item>,
    itemListUiState: ItemListUiState,
    itemListViewModel: ItemListViewModel
) {

    Box(modifier = Modifier.fillMaxSize()) {

        if (filteredItems.isEmpty()){
            EmptyListPlaceholder()
        }

        HomeScreenItemList(
            itemList = filteredItems,
            itemListViewModel = itemListViewModel
        )

        ZigZagModalAnimation(
            isOpen = itemListUiState.isModalOpen,
            onClose = { itemListViewModel.isModelClose() },
            onClearModelData = { itemListViewModel.cleanForm()},
            itemListUiState   = itemListUiState,
            itemListViewModel = itemListViewModel
        )

        // 3. Initial FAB
        AnimatedVisibility(
            visible = !itemListUiState.isModalOpen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = { itemListViewModel.isModelOpen() },
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
                ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    }
}

@Composable
fun ZigZagModalAnimation(
    isOpen: Boolean,
    itemListUiState : ItemListUiState,
    itemListViewModel : ItemListViewModel,
    onClearModelData : () -> Unit,
    onClose: () -> Unit
)
{

    val context = LocalContext.current

    val soundPool = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    val rollingSoundId = remember {
        soundPool.load(context, R.raw.cart_rolling_sound, 1)
    }

    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }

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

                val streamId = soundPool.play(rollingSoundId, 1f, 1f, 1, -1, 1f)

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

                soundPool.stop(streamId)

                isContentReady = true

            } else {
                if (isRevealing) {
                    isContentReady = false

                    val streamId = soundPool.play(rollingSoundId, 1f, 1f, 1, -1, 1f)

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

                    soundPool.stop(streamId)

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
                    AddAndUpdateItemForm(
                        uiState = itemListUiState,
                        viewModel = itemListViewModel,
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



@Composable
private fun ErrorPlaceholder(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text("⚠️", fontSize = 40.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text      = message,
                color     = OnDarkMedium,
                style     = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onRetry) {
                Text("Retry", color = KiraGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


@Composable
fun KiranaBottomNav(
    onItemsClick: () -> Unit,
    onAddItemClick: () -> Unit,
    selectedIndex: Int = 0
) {
    NavigationBar(containerColor = DarkSurface, tonalElevation = 0.dp) {
        NavigationBarItem(
            selected = selectedIndex == 0,
            onClick  = onItemsClick,
            icon     = { Icon(Icons.Default.Home, contentDescription = "Items") },
            label    = { Text("Items", fontSize = 11.sp) },
            colors   = NavigationBarItemDefaults.colors(
                selectedIconColor   = KiraGreen,
                selectedTextColor   = KiraGreen,
                unselectedIconColor = OnDarkMedium,
                unselectedTextColor = OnDarkMedium,
                indicatorColor      = KiraGreenContainer
            )
        )
        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick  = onAddItemClick,
            icon     = { Icon(Icons.Default.Add, contentDescription = "Add Item") },
            label    = { Text("Add Item", fontSize = 11.sp) },
            colors   = NavigationBarItemDefaults.colors(
                selectedIconColor   = KiraGreen,
                selectedTextColor   = KiraGreen,
                unselectedIconColor = OnDarkMedium,
                unselectedTextColor = OnDarkMedium,
                indicatorColor      = KiraGreenContainer
            )
        )
    }
}
