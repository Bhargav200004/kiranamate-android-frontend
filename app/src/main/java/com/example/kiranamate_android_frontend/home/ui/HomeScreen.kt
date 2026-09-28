package com.example.kiranamate_android_frontend.home.ui

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium
import kotlinx.coroutines.launch

import kotlin.math.max
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import com.example.kiranamate_android_frontend.home.components.AdvancedShoppingScreen
import com.example.kiranamate_android_frontend.home.components.BottomAnimatedSlidingCartBar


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




    var selectedItem by remember { mutableIntStateOf(0) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
                HomeScreenTopBar(user = userName , onLogout = {homeViewModel.logout()})
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !uiState.isModalOpen,
                label = "Bottom Nab Bar Layout",
                enter = slideInVertically(
                    animationSpec = tween(durationMillis = 600),
                    initialOffsetY = { fullHeight -> fullHeight }
                ) + fadeIn(),
                exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 600),
                    targetOffsetY = { fullHeight -> fullHeight }
                ) + fadeOut()
            ) {
                BottomAnimatedSlidingCartBar(
                    selectedIndex = selectedItem,
                    onItemSelected = { newIndex -> selectedItem = newIndex }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(LayoutDirection.Ltr),
                    end = paddingValues.calculateEndPadding(LayoutDirection.Ltr)
                )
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
