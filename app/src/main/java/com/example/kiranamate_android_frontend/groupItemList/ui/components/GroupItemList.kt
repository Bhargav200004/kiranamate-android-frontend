package com.example.kiranamate_android_frontend.groupItemList.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListUiState
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListViewModel

@Composable
fun GroupItemList(
    groupedGroupItems: Map<String, List<GroupItem>>,
    groupItemListUiState: GroupItemListUiState,
    groupItemListViewModel: GroupItemListViewModel
) {
    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItem = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            totalItem > 0 && lastVisibleItem >= (totalItem - 3)
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && groupItemListUiState.hasMore && !groupItemListUiState.isLoadingMore) {
            groupItemListViewModel.loadMoreGroupItems()
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {



        groupedGroupItems.forEach { (dateHeader, itemsForDate) ->

            stickyHeader(
                key = dateHeader,
                contentType = "header" // Tells Compose this layout structure is identical to other headers
            ) {
                DateSectionHeader(dateText = dateHeader)
            }

            items(
                items = itemsForDate,
                key = { it.itemId },
                contentType = { "itemCard" } // Prevents Compose from comparing headers with items
            ) { groupItem ->
                GroupItemListCard(
                    groupItem = groupItem,
                    onEditClick = { groupItemListViewModel.openEditSheet(groupItem) },
                    onToggleIsBuy = { itemId, isBuy ->
                        groupItemListViewModel.toggleIsBuy(itemId, isBuy)
                    },
                    onDeleteClick = { item ->
                        groupItemListViewModel.requestDelete(item)
                    }
                )
            }

            if (groupItemListUiState.isLoadingMore) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DateSectionHeader(dateText: String ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)) // Slight transparency for a nice glass effect when scrolling
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dateText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
