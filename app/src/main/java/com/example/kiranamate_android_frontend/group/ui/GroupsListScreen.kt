package com.example.kiranamate_android_frontend.group.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.group.ui.components.AddGroupDialog
import com.example.kiranamate_android_frontend.group.ui.components.CreateAndInviteButtonGroup
import com.example.kiranamate_android_frontend.group.ui.components.CreateGroupDialog
import com.example.kiranamate_android_frontend.group.ui.components.FindGroupTitleText
import com.example.kiranamate_android_frontend.group.ui.components.TeamCard
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListUiState
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListViewModel

@Composable
fun GroupsListScreen(
    groupUiState: GroupListUiState,
    groupListViewModel : GroupListViewModel,
    onGroupClick: (groupId : String , groupName : String ) -> Unit,
    onGroupDeleteClick : (groupId : String) -> Unit,
    onRefreshGroups: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp)
        ) {
            item {
                FindGroupTitleText()
            }

            item {
                CreateAndInviteButtonGroup(
                    groupUiState = groupUiState,
                    groupListViewModel = groupListViewModel
                )
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(groupUiState.groups) { group ->
                TeamCard(
                    group = group,
                    onGroupClick = onGroupClick,
                    onGroupDeleteClick = onGroupDeleteClick
                )
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }

    CreateGroupDialog(
        groupUiState = groupUiState,
        groupListViewModel = groupListViewModel,
    )
    AddGroupDialog(
        groupUiState = groupUiState,
        groupListViewModel = groupListViewModel,
    )
}