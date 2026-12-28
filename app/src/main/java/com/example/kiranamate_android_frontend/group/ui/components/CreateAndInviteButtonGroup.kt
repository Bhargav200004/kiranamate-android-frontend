package com.example.kiranamate_android_frontend.group.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListUiState
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListViewModel

@Composable
fun CreateAndInviteButtonGroup(
    groupUiState: GroupListUiState,
    groupListViewModel : GroupListViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        CreateAndEnterInviteCodeButton(
            buttonTitle = "Create new group",
            onClick = { groupListViewModel.onShowCreateDialogClick(groupUiState.showCreateDialog) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        CreateAndEnterInviteCodeButton(
            buttonTitle = "Enter invite code",
            onClick = { groupListViewModel.onShowAddDialogClick(groupUiState.showJoinDialog) }
        )
    }
}
