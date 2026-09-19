package com.example.kiranamate_android_frontend.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.home.components.HomeScreenItemList
import com.example.kiranamate_android_frontend.home.components.HomeScreenTopBar
import com.example.kiranamate_android_frontend.home.components.ShoppingItemCard
import com.example.kiranamate_android_frontend.home.viewmodel.HomeViewModel
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListUiState
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListViewModel
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.DarkSurfaceVar
import com.example.kiranamate_android_frontend.ui.theme.ErrorRed
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.KiraGreenContainer
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import kotlinx.coroutines.launch
import kotlin.math.max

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
                        onAddClick  = { itemListViewModel.cleanForm() }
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

        HomeScreenItemList(
            itemList = filteredItems,
            itemListViewModel = itemListViewModel
        )

        ZigZagModalAnimation(
            isOpen = itemListUiState.isModalOpen,
            onClose = {
                itemListViewModel.isModelClose()

                      },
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
            FloatingActionButton(onClick = { itemListViewModel.isModelOpen() }) {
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
                    AddItemFormSheet(
                        uiState = itemListUiState,
                        viewModel = itemListViewModel,
                        onClose = onClose
                    )
            }
        }

        if (isOpen && !isContentReady || (!isOpen && isRevealing)) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Cart",
                tint = MaterialTheme.colorScheme.primaryContainer,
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
fun AddItemFormSheet(
    uiState: ItemListUiState,
    viewModel: ItemListViewModel,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .imePadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.isAddMode) "Add Items" else "Edit Item",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.formError != null) {
            Text(
                text = uiState.formError,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        CleanFormLabel("Item")
        CleanFormField(
            value = uiState.formName,
            onValueChange = { itemName ->
                viewModel.onFormNameChange(name = itemName)
                            } ,
            placeholder = "Add name of item"
        )

        Spacer(Modifier.height(16.dp))

        CleanFormLabel("Description") // Kept from your old code, styled to match new UI
        CleanFormField(
            value = uiState.formDescription,
            onValueChange = {itemDescription ->
                viewModel.onFormDescriptionChange(description = itemDescription)
            },
            placeholder = "Short note...",
            singleLine = false
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(0.5f)) {
                CleanFormLabel("Quantity")
                CleanFormField(
                    value = uiState.formQuantity,
                    onValueChange = {itemQuality->
                        viewModel.onFormQuantityChange(quantity = itemQuality)
                    },
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                )
            }

            Column(modifier = Modifier.weight(0.4f)) {
                val options =  QuantityTypeEnum.entries
                var expanded by remember { mutableStateOf(false) }
                var selectedOption by remember { mutableStateOf(options[options.size - 1]) }

                CleanFormLabel("Unit")

                Box {
                    // The visual field (matches your existing UI style perfectly)
                    CleanFormField(
                        value = selectedOption.name,
                        onValueChange = {}, // Read-only, updated via dropdown
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = Color.Gray,
                                modifier = Modifier.rotate(if (expanded) 180f else 0f)
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Transparent)
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option.name, color = Color.Black) },
                                onClick = {
                                    selectedOption = option
                                    expanded = false
                                    viewModel.onFormQuantityTypeChange(option.name)
                                }
                            )
                        }
                    }
                }
            }
        }


        Spacer(Modifier.height(16.dp))

        CleanFormLabel("Amount (per item)")
        CleanFormField(
            value = uiState.formPrice,
            onValueChange = {itemPrice ->
                viewModel.onFormPriceChange(price = itemPrice)
            },
            placeholder = "0.00",
            keyboardType = KeyboardType.Decimal,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.CurrencyRupee,
                    contentDescription = "Rupee",
                    tint = MaterialTheme.colorScheme.surface
                )
            }
        )

        Spacer(Modifier.height(24.dp))


        Spacer(modifier = Modifier.weight(1f)) // Push button to bottom


        Button(
            onClick  = { viewModel.submitForm() },
            enabled  = !uiState.isFormSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1A1A1A),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF1A1A1A).copy(alpha = 0.5f)
            )
        ) {
            if (uiState.isFormSubmitting) {
                CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(
                    text = if (uiState.isAddMode) "Continue" else "Update Item",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp)) // Push button to bottom

        Button(
            onClick  = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onError,
                contentColor = Color.White,
            )
        ) {
                Text(
                    text = "Cancel",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
        }

        Spacer(Modifier.height(16.dp))
    }
}


@Composable
fun CleanFormLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.DarkGray,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        ),
        modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
    )
}

@Composable
fun CleanFormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 15.sp
        ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, Color(0xFFE0E0E0)), // Light grey border
                        RoundedCornerShape(12.dp) // Rounded corners matching reference
                    )
                    .background(Color(0xFFFAFAFA), RoundedCornerShape(12.dp)) // Very subtle off-white fill
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.LightGray,
                            fontSize = 15.sp
                        )
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }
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
