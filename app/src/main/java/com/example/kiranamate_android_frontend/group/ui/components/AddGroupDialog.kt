package com.example.kiranamate_android_frontend.group.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListUiState
import com.example.kiranamate_android_frontend.group.viewmodel.GroupListViewModel

@Composable
fun AddGroupDialog(
    groupUiState: GroupListUiState,
    groupListViewModel : GroupListViewModel,
) {
    if (groupUiState.showJoinDialog) {
        Dialog(onDismissRequest = { groupListViewModel.onShowAddDialogClick(groupUiState.showJoinDialog) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.groups_join_dialog_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = groupUiState.inviteCode,
                        onValueChange = { groupListViewModel.onAddInviteCodeChange(it) },
                        isError = groupUiState.isError,
                        supportingText = {
                            if (groupUiState.isError) {
                                Text(text = groupUiState.errorText)
                            }
                        },
                        label = { Text(stringResource(R.string.groups_invite_code_label)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Separated Button Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween, // Pushes Cancel left, Join right
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { groupListViewModel.onShowAddDialogClick(groupUiState.showJoinDialog) }
                        ) {
                            Text(stringResource(R.string.action_cancel), color = Color.Gray, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                groupListViewModel.onSubmitAddGroup()
                            },
                            enabled = !groupUiState.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE9CC6E))
                        ) {
                            Text(stringResource(R.string.action_join), color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}