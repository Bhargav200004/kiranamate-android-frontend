package com.kiranamate.app.home.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kiranamate.app.R
import com.kiranamate.app.home.components.HomeScreenTopBar
import com.kiranamate.app.home.viewmodel.HomeViewModel
import com.kiranamate.app.item.viewmodel.ItemListViewModel
import com.kiranamate.app.ui.theme.KiraGreen
import com.kiranamate.app.ui.theme.OnDarkMedium

import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import com.kiranamate.app.group.viewmodel.GroupListViewModel
import com.kiranamate.app.item.ui.PersonalItemScreen
import com.kiranamate.app.home.components.BottomAnimatedSlidingCartBar

import com.kiranamate.app.group.ui.GroupsListScreen

// ─────────────────────────────────────────────────────────────────────────────
// Avatar colour helper
// ─────────────────────────────────────────────────────────────────────────────




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName : String,
    isServerOffline: Boolean = false,
    onNavigateToAuth: () -> Unit,
    onNavigateToGroupDetails : (groupId : String , groupName : String ) -> Unit,
    homeViewModel: HomeViewModel         = hiltViewModel(),
    itemListViewModel: ItemListViewModel = hiltViewModel(),
    groupListViewModel : GroupListViewModel = hiltViewModel()
) {
    val homeAuthState by homeViewModel.state.collectAsStateWithLifecycle()
    val itemListUiState by itemListViewModel.uiState.collectAsStateWithLifecycle()
    val groupListUiState by groupListViewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var deleteGroupId by rememberSaveable { mutableStateOf("") }
    var wasServerOffline by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!isGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(isServerOffline) {
        if (isServerOffline) {
            wasServerOffline = true
        } else if (wasServerOffline) {
            wasServerOffline = false
            if (itemListUiState.error != null) {
                itemListViewModel.clearError()
                itemListViewModel.loadItems()
            }
            if (groupListUiState.error != null) {
                groupListViewModel.loadGroup()
            }
        }
    }

    LaunchedEffect(homeAuthState.navigateToAuth) {
        if (homeAuthState.navigateToAuth) {
            homeViewModel.onNavigatedToAuth()
            onNavigateToAuth()
        }
    }


    LaunchedEffect(itemListUiState.sessionExpired || groupListUiState.sessionExpired ) {
        if (itemListUiState.sessionExpired) {
            itemListViewModel.onSessionExpiredHandled()
            groupListViewModel.onSessionExpiredHandled()
            homeViewModel.handleSessionExpired()
        }
    }


    if (itemListUiState.showDeleteDialog) {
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
                        contentDescription = stringResource(R.string.cd_delete_icon),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.home_delete_item_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.home_delete_item_message,
                        itemListUiState.pendingDeleteItem?.itemName
                            ?: stringResource(R.string.home_delete_item_default_name)
                    ),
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
                        text = stringResource(R.string.action_remove),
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
                        text = stringResource(R.string.action_cancel),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }


    if (groupListUiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = groupListViewModel::onDeleteDialogCancel,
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
                        contentDescription = stringResource(R.string.cd_delete_icon),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.home_delete_group_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.home_delete_group_message, groupListUiState.groupName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                // High-emphasis filled button for the primary destructive action
                Button(
                    onClick = {groupListViewModel.onDeleteGroup(groupId = deleteGroupId)},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_remove),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                // Low-emphasis text button for the safe cancel action
                TextButton(
                    onClick = groupListViewModel::onDeleteDialogCancel,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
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
            AnimatedVisibility(
                visible = !itemListUiState.isModalOpen,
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
                    selectedIndex = selectedTab,
                    onItemSelected = { newIndex -> selectedTab = newIndex }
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
                itemListUiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KiraGreen, strokeWidth = 2.5.dp)
                    }
                }
                itemListUiState.error != null -> {
                    ErrorPlaceholder(
                        message = itemListUiState.error!!,
                        onRetry = { itemListViewModel.clearError(); itemListViewModel.loadItems() }
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1

                            val enterTransition = slideInHorizontally(
                                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                                initialOffsetX = { fullWidth -> direction * (fullWidth / 2) }
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing)
                            )

                            val exitTransition = slideOutHorizontally(
                                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                                targetOffsetX = { fullWidth -> -direction * (fullWidth / 5) }
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing)
                            ) + scaleOut(
                                targetScale = 0.90f,
                                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
                            )

                            (enterTransition togetherWith exitTransition).using(
                                SizeTransform(clip = false)
                            ).apply {
                                targetContentZIndex = 1f
                            }
                        },
                        label = "HomeTabDepthTransition"
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> {

                                    PersonalItemScreen(
                                        itemListUiState = itemListUiState,
                                        itemListViewModel = itemListViewModel
                                    )


                            }
                            1 -> {
                                GroupsListScreen(
                                    groupUiState = groupListUiState,
                                    groupListViewModel = groupListViewModel,
                                    onGroupClick = { groupId , groupName ->
                                        onNavigateToGroupDetails(groupId, groupName)
                                    },
                                    onGroupDeleteClick = {groupId ->
                                        deleteGroupId = groupId
                                        groupListViewModel.onShowDeleteDialog()
//
                                    },
                                    onRefreshGroups = {
//                                        groupListViewModel.loadGroups()
                                    }
                                )
                            }
                        }
                    }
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
                Text(stringResource(R.string.action_retry), color = KiraGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}