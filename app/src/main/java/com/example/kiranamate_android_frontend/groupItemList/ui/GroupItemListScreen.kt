package com.example.kiranamate_android_frontend.groupItemList.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.groupItemList.ui.components.GroupItemList
import com.example.kiranamate_android_frontend.groupItemList.ui.components.GroupItemScreenTopBar
import com.example.kiranamate_android_frontend.groupItemList.ui.components.GroupZigZagModalAnimation
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListUiState
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListViewModel
import com.example.kiranamate_android_frontend.home.components.placeholder.EmptyListPlaceholder
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium

@Composable
fun GroupDetailsScreen(
    groupName: String,
    onNavigateBack: () -> Unit,
    groupItemListViewModel: GroupItemListViewModel = hiltViewModel()
)
{
    val groupItemListUiState by groupItemListViewModel.uiState.collectAsStateWithLifecycle()


//    LaunchedEffect(homeAuthState.navigateToAuth) {
//        if (homeAuthState.navigateToAuth) {
//            homeViewModel.onNavigatedToAuth()
//            onNavigateToAuth()
//        }
//    }


//    LaunchedEffect(itemListUiState.sessionExpired || groupListUiState.sessionExpired ) {
//        if (itemListUiState.sessionExpired) {
//            itemListViewModel.onSessionExpiredHandled()
//            groupListViewModel.onSessionExpiredHandled()
//            homeViewModel.handleSessionExpired()
//        }
//    }


    if (groupItemListUiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = groupItemListViewModel::cancelDelete,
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
                        groupItemListUiState.pendingDeleteItem?.itemName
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
                    onClick = groupItemListViewModel::confirmDelete,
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
                    onClick = groupItemListViewModel::cancelDelete,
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
            GroupItemScreenTopBar(groupName = groupName , onNavigationBack = onNavigateBack)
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
                groupItemListUiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KiraGreen, strokeWidth = 2.5.dp)
                    }
                }
                groupItemListUiState.error != null -> {
                    ErrorPlaceholder(
                        message = groupItemListUiState.error!!,
                        onRetry = { groupItemListViewModel.clearError(); }
                    )
                }
                else -> {
                    GroupItemListScreen(
                        groupItemListUiState = groupItemListUiState,
                        groupItemListViewModel = groupItemListViewModel
                    )
                }
            }
        }
    }
}



@Composable
fun GroupItemListScreen(
    groupItemListUiState: GroupItemListUiState,
    groupItemListViewModel: GroupItemListViewModel
) {

    var isModalAnimating by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier
            .fillMaxSize()
            ) {
            if (groupItemListUiState.groupItems.isEmpty()){
                EmptyListPlaceholder()
            }else{
                GroupItemList(
                    groupedGroupItems = groupItemListUiState.groupedGroupItems,
                    groupItemListUiState = groupItemListUiState,
                    groupItemListViewModel = groupItemListViewModel
                )
            }


            GroupZigZagModalAnimation(
                isOpen = groupItemListUiState.isModalOpen,
                onClose = { groupItemListViewModel.isModelClose() },
                onClearModelData = { groupItemListViewModel.cleanForm()},
                groupItemListUiState   = groupItemListUiState,
                onAnimatingChange = { isModalAnimating = it } ,
                groupItemListViewModel = groupItemListViewModel
            )

//         3. Initial FAB
            AnimatedVisibility(
                visible = !groupItemListUiState.isModalOpen && !isModalAnimating,
                modifier = Modifier
                    .navigationBarsPadding()
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp , bottom = 81.dp)
            ) {
                FloatingActionButton(
                    onClick = { groupItemListViewModel.isModelOpen() },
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