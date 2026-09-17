package com.example.kiranamate_android_frontend.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateInt
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.home.components.HomeScreenTopBar
import com.example.kiranamate_android_frontend.home.components.ShoppingItemCard
import com.example.kiranamate_android_frontend.home.viewmodel.HomeViewModel
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListUiState
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListViewModel
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.ui.theme.DarkBackground
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.DarkSurfaceVar
import com.example.kiranamate_android_frontend.ui.theme.DividerColor
import com.example.kiranamate_android_frontend.ui.theme.ErrorRed
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraGreenContainer
import com.example.kiranamate_android_frontend.ui.theme.OnDarkDisabled
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.time.Duration.Companion.milliseconds

// ─────────────────────────────────────────────────────────────────────────────
// Avatar colour helper
// ─────────────────────────────────────────────────────────────────────────────




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAuth: () -> Unit,
    itemListViewModel: ItemListViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel         = hiltViewModel()
) {
    val uiState       by itemListViewModel.uiState.collectAsStateWithLifecycle()
    val homeAuthState by homeViewModel.state.collectAsStateWithLifecycle()
    val filteredItems by itemListViewModel.filteredItems.collectAsStateWithLifecycle()
    val searchQuery   by itemListViewModel.searchQuery.collectAsStateWithLifecycle()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            containerColor   = DarkSurfaceVar,
            title  = { Text("Remove item?", color = OnDarkHigh) },
            text   = {
                Text(
                    "\"${uiState.pendingDeleteItem?.itemName}\" will be permanently removed.",
                    color = OnDarkMedium
                )
            },
            confirmButton = {
                TextButton(onClick = itemListViewModel::confirmDelete) {
                    Text("Remove", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = itemListViewModel::cancelDelete) {
                    Text("Cancel", color = OnDarkMedium)
                }
            }
        )
    }


    if (uiState.showSheet) {
        ModalBottomSheet(
            onDismissRequest  = itemListViewModel::closeSheet,
            sheetState        = sheetState,
            containerColor    = DarkSurface,
            dragHandle        = {
                BottomSheetDefaults.DragHandle(color = OnDarkDisabled)
            }
        ) {
            ItemFormSheet(
                uiState   = uiState,
                viewModel = itemListViewModel
            )
        }
    }



    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            HomeScreenTopBar(user = "Bhargav" , onLogout = {homeViewModel.logout()})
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
                filteredItems.isEmpty() -> {
                    EmptyPlaceholder(
                        isSearching = searchQuery.isNotBlank(),
                        onAddClick  = { itemListViewModel.openAddSheet() }
                    )
                }
                else -> {

                    AdvancedShoppingScreen(
                        filteredItems = filteredItems,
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
    itemListViewModel: ItemListViewModel
) {
    var isModalOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Heavy List Component (Recomposition isolated)
        ShoppingList(
            filteredItems = filteredItems,
            itemListViewModel = itemListViewModel
        )

        // 2. Zig-Zag Animated Modal Overlay
        ZigZagModalAnimation(
            isOpen = isModalOpen,
            onClose = { isModalOpen = false }
        )

        // 3. Initial FAB
        AnimatedVisibility(
            visible = !isModalOpen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(onClick = { isModalOpen = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    }
}

@Composable
fun ZigZagModalAnimation(isOpen: Boolean, onClose: () -> Unit) {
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
                    .background(Color.Red)
            ) {
                if (isContentReady) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }

        if (isOpen && !isContentReady || (!isOpen && isRevealing)) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Cart",
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .graphicsLayer {
                        // Keep X centered on the path end points
                        translationX = (cartX.value - cartRadius).dp.toPx()
                        // Shift Y entirely above the expanding line so wheels touch the path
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
fun ShoppingList(
    filteredItems: List<Item>,
    itemListViewModel: ItemListViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(filteredItems, key = { it.itemId }) { item ->
            ShoppingItemCard(
                item = item,
                onEditClick = { itemListViewModel.openEditSheet(item) },
                onToggleIsBuy = { itemId, isBuy ->
                    itemListViewModel.toggleIsBuy(itemId = itemId, currentIsBuy = isBuy)
                }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Add / Edit bottom sheet form
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ItemFormSheet(
    uiState: ItemListUiState,
    viewModel: ItemListViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Sheet title
        Text(
            text  = if (uiState.isAddMode) "Add Item" else "Edit Item",
            style = MaterialTheme.typography.titleLarge.copy(
                color = OnDarkHigh, fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text  = if (uiState.isAddMode) "Fill in the item details below"
                    else "Update or remove this item",
            style = MaterialTheme.typography.bodySmall,
            color = OnDarkMedium
        )
        Spacer(Modifier.height(20.dp))

        // Error banner
        if (uiState.formError != null) {
            Text(
                text     = uiState.formError,
                color    = ErrorRed,
                style    = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ErrorRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        // Fields
        FormLabel("Item Name *")
        FormField(uiState.formName, viewModel::onFormNameChange, "e.g. Basmati Rice")

        Spacer(Modifier.height(14.dp))
        FormLabel("Description (Optional)")
        FormField(uiState.formDescription, viewModel::onFormDescriptionChange, "Short note…", maxLines = 3)

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Price (₹) *")
                FormField(uiState.formPrice, viewModel::onFormPriceChange, "0.00", keyboardType = KeyboardType.Decimal)
            }
            Column(modifier = Modifier.weight(1f)) {
                FormLabel("Quantity *")
                FormField(uiState.formQuantity, viewModel::onFormQuantityChange, "0", keyboardType = KeyboardType.Number)
            }
        }

        Spacer(Modifier.height(24.dp))

        // Primary button (Add or Update)
        Button(
            onClick  = viewModel::submitForm,
            enabled  = !uiState.isFormSubmitting,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(
                containerColor         = KiraGreen,
                contentColor           = DarkBackground,
                disabledContainerColor = KiraGreen.copy(alpha = 0.4f),
                disabledContentColor   = DarkBackground.copy(alpha = 0.6f)
            )
        ) {
            if (uiState.isFormSubmitting) {
                CircularProgressIndicator(Modifier.size(20.dp), color = DarkBackground, strokeWidth = 2.dp)
            } else {
                Text(
                    if (uiState.isAddMode) "Add Item" else "Update Item",
                    fontWeight = FontWeight.Bold,
                    style      = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Delete button — only in Edit mode
        if (!uiState.isAddMode) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick  = viewModel::requestDelete,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                border   = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Delete Item", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared form helpers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun FormLabel(text: String) {
    Text(
        text     = text,
        style    = MaterialTheme.typography.labelMedium,
        color    = OnDarkMedium,
        fontWeight = FontWeight.SemiBold,
        modifier   = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
internal fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        placeholder   = { Text(placeholder, color = OnDarkDisabled) },
        maxLines      = maxLines,
        singleLine    = maxLines == 1,
        shape         = RoundedCornerShape(12.dp),
        colors        = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = KiraGreen,
            unfocusedBorderColor    = DividerColor,
            focusedTextColor        = OnDarkHigh,
            unfocusedTextColor      = OnDarkHigh,
            cursorColor             = KiraGreen,
            focusedContainerColor   = DarkSurface,
            unfocusedContainerColor = DarkSurface
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth()
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Placeholders
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyPlaceholder(isSearching: Boolean, onAddClick: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🛒", fontSize = 52.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text  = if (isSearching) "No items found" else "Your list is empty",
                style = MaterialTheme.typography.titleMedium,
                color = OnDarkHigh, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = if (isSearching) "Try a different keyword" else "Tap + Add Item to get started",
                color = OnDarkMedium, style = MaterialTheme.typography.bodySmall
            )
            if (!isSearching) {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onAddClick,
                    shape  = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KiraGreen)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add First Item", fontWeight = FontWeight.SemiBold)
                }
            }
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

// ─────────────────────────────────────────────────────────────────────────────
// Bottom navigation
// ─────────────────────────────────────────────────────────────────────────────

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
