package com.example.kiranamate_android_frontend.groupItemList.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListViewModel

@Composable
fun GroupItemList(
    groupItemList: List<GroupItem>,
    groupItemListViewModel: GroupItemListViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(groupItemList, key = { it.itemId }) { groupItem ->
            GroupItemListCard(
                groupItem = groupItem,
                onEditClick = { groupItemListViewModel.openEditSheet(groupItem) },
                onToggleIsBuy = { itemId, isBuy ->
                    groupItemListViewModel.toggleIsBuy(itemId = itemId, currentIsBuy = isBuy)
                },
                onDeleteClick = { groupItem ->
                    groupItemListViewModel.requestDelete(groupItem)
                }
            )
        }
    }
}
