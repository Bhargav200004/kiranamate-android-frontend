package com.kiranamate.app.group.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kiranamate.app.R
import com.kiranamate.app.group.viewmodel.GroupListUiState
import com.kiranamate.app.group.viewmodel.GroupListViewModel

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
            buttonTitle = stringResource(R.string.groups_create_new_button),
            onClick = { groupListViewModel.onShowCreateDialogClick(groupUiState.showCreateDialog) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        CreateAndEnterInviteCodeButton(
            buttonTitle = stringResource(R.string.groups_enter_invite_code_button),
            onClick = { groupListViewModel.onShowAddDialogClick(groupUiState.showJoinDialog) }
        )
    }
}
