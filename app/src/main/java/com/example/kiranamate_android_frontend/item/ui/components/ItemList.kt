package com.example.kiranamate_android_frontend.item.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.groupItemList.ui.components.DateSectionHeader
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.item.viewmodel.ItemListUiState

@Composable
fun ItemList(
    groupedItems: Map<String, List<Item>>,
    itemListUiState : ItemListUiState,
    itemListViewModel: ItemListViewModel
) {

    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItem >= (totalItems - 3)
        }
    }

    LaunchedEffect(shouldLoadMore.value, itemListUiState.items.size) {
        if (shouldLoadMore.value && itemListUiState.hasMore && !itemListUiState.isLoadingMore) {
            itemListViewModel.loadMoreItem()
        }
    }


    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {

        groupedItems.forEach { (dateHeader, itemsForDate) ->
            stickyHeader(
                key = dateHeader,
                contentType = "header" // Tells Compose this layout structure is identical to other headers
            ) {
                DateSectionHeader(dateText = dateHeader)
            }

            items(
                items = itemsForDate,
                key = { it.itemId },
                contentType = {"itemCard"}
            ) { item ->
                ItemListCard(
                    item = item,
                    onEditClick = { itemListViewModel.openEditSheet(item) },
                    onToggleIsBuy = { itemId, isBuy ->
                        itemListViewModel.toggleIsBuy(itemId = itemId, currentIsBuy = isBuy)
                    },
                    onDeleteClick = { item ->
                        itemListViewModel.requestDelete(item)
                    }
                )
            }


            if (itemListUiState.isLoadingMore) {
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