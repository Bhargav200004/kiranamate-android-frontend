package com.example.kiranamate_android_frontend.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.kiranamate_android_frontend.ui.theme.KiraOrange
import com.example.kiranamate_android_frontend.ui.theme.OnDarkDisabled
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import kotlin.math.abs

// ─────────────────────────────────────────────────────────────────────────────
// Avatar colour helper
// ─────────────────────────────────────────────────────────────────────────────

private val avatarPalette = listOf(
    Color(0xFF2ECC71), Color(0xFFFF8C00), Color(0xFF3498DB),
    Color(0xFF9B59B6), Color(0xFF1ABC9C), Color(0xFFE67E22)
)
private fun avatarColor(name: String) =
    avatarPalette[abs(name.hashCode()) % avatarPalette.size]

// ─────────────────────────────────────────────────────────────────────────────
// Screen
// Two ViewModels, each single-responsibility:
//   • ItemListViewModel  → ItemRepository  (list, search, add, edit, delete)
//   • HomeViewModel      → AuthRepository  (logout, session-expired)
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

    // ── Auth navigation ───────────────────────────────────────────────────────
    LaunchedEffect(homeAuthState.navigateToAuth) {
        if (homeAuthState.navigateToAuth) {
            homeViewModel.onNavigatedToAuth()
            onNavigateToAuth()
        }
    }

    // ── 401 bridge ────────────────────────────────────────────────────────────
    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            itemListViewModel.onSessionExpiredHandled()
            homeViewModel.handleSessionExpired()
        }
    }

    // ── Delete confirm dialog ─────────────────────────────────────────────────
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

    // ── Add / Edit bottom sheet ───────────────────────────────────────────────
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
        containerColor = DarkBackground,
        bottomBar = {
            KiranaBottomNav(
                onItemsClick   = { /* already on home */ },
                onAddItemClick = { itemListViewModel.openAddSheet() },
                selectedIndex  = 0
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            HomeHeader(onLogout = { homeViewModel.logout() })

            // Search bar
            OutlinedTextField(
                value         = searchQuery,
                onValueChange = itemListViewModel::onSearchQueryChange,
                placeholder   = { Text("Search items…", color = OnDarkDisabled) },
                leadingIcon   = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = OnDarkMedium)
                },
                singleLine = true,
                shape      = RoundedCornerShape(14.dp),
                colors     = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = KiraGreen,
                    unfocusedBorderColor    = DividerColor,
                    focusedTextColor        = OnDarkHigh,
                    unfocusedTextColor      = OnDarkHigh,
                    cursorColor             = KiraGreen,
                    focusedContainerColor   = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Section title — single line, no extra add button
            Text(
                text     = "All Items (${filteredItems.size})",
                style    = MaterialTheme.typography.titleSmall.copy(
                    color      = OnDarkMedium,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Content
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
                    LazyColumn(
                        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredItems, key = { it.itemId }) { item ->
                            ItemCard(
                                item          = item,
                                onEdit        = { itemListViewModel.openEditSheet(item) },
                                onToggleIsBuy = { itemListViewModel.toggleIsBuy(item) }
                            )
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HomeHeader(onLogout: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF0D3D22), DarkBackground)))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column {
            Text(
                text = buildAnnotatedString {
                    append("Hi, User ")
                    withStyle(SpanStyle(color = KiraOrange)) { append("👋") }
                },
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = OnDarkHigh, fontWeight = FontWeight.Bold
                )
            )
            Text(
                text  = "Manage your grocery list",
                style = MaterialTheme.typography.bodySmall,
                color = OnDarkMedium
            )
        }

        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            IconButton(onClick = { showMenu = true }) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = OnDarkMedium)
            }
            DropdownMenu(
                expanded         = showMenu,
                onDismissRequest = { showMenu = false },
                modifier         = Modifier.background(DarkSurfaceVar)
            ) {
                DropdownMenuItem(
                    text    = { Text("Sign Out", color = ErrorRed) },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    },
                    onClick = { showMenu = false; onLogout() }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Item card — tap to open edit sheet
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ItemCard(
    item: Item,
    onEdit: () -> Unit,
    onToggleIsBuy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (item.isBuy) KiraGreen.copy(alpha = 0.06f) else DarkSurface
            )
            .clickable(onClick = onEdit)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Checkbox circle ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (item.isBuy) KiraGreen.copy(alpha = 0.2f)
                    else Color.Transparent
                )
                .then(
                    if (!item.isBuy) Modifier.background(DarkSurface)
                    else Modifier
                )
                .clickable(onClick = onToggleIsBuy),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Checkbox(
                checked          = item.isBuy,
                onCheckedChange  = { onToggleIsBuy() },
                colors = androidx.compose.material3.CheckboxDefaults.colors(
                    checkedColor        = KiraGreen,
                    uncheckedColor      = OnDarkMedium,
                    checkmarkColor      = DarkBackground
                ),
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        // ── Avatar circle ─────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(avatarColor(item.itemName).copy(alpha = if (item.isBuy) 0.1f else 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text       = item.itemName.first().uppercaseChar().toString(),
                color      = avatarColor(item.itemName).copy(alpha = if (item.isBuy) 0.5f else 1f),
                fontSize   = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(12.dp))

        // ── Info ──────────────────────────────────────────────────────────────
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = item.itemName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color      = if (item.isBuy) OnDarkMedium else OnDarkHigh,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (!item.itemDescription.isNullOrBlank()) {
                Text(
                    text     = item.itemDescription,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = OnDarkDisabled,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = item.priceDisplay,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color      = if (item.isBuy) OnDarkMedium else OnDarkHigh,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(text = "·", color = OnDarkDisabled)
                Text(
                    text  = "Qty ${item.itemQuantity}",
                    color = OnDarkDisabled,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (item.timeDisplay.isNotEmpty()) {
                Text(
                    text  = item.timeDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnDarkDisabled
                )
            }
        }

        // ── Edit hint ─────────────────────────────────────────────────────────
        Icon(
            Icons.Default.Edit,
            contentDescription = "Edit",
            tint     = OnDarkDisabled,
            modifier = Modifier.size(15.dp)
        )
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
