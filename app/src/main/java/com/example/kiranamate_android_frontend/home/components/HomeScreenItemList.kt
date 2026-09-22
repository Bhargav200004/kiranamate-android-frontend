package com.example.kiranamate_android_frontend.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.home.viewmodel.ItemListViewModel
import com.example.kiranamate_android_frontend.item.model.Item

@Composable
fun HomeScreenItemList(
    itemList: List<Item>,
    itemListViewModel: ItemListViewModel
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(itemList, key = { it.itemId }) { item ->
            ShoppingItemCard(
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
    }
}