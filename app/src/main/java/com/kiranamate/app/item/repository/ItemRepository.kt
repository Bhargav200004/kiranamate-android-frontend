package com.kiranamate.app.item.repository

import com.kiranamate.app.item.data.remote.dto.QuantityTypeEnum
import com.kiranamate.app.item.model.Item

interface ItemRepository {
    suspend fun getItems(limit: Int = 20, offset: Int = 0): Result<Pair<List<Item> , Boolean>>
    suspend fun createItem(
        name: String,
        description: String?,
        price: Double,
        quantity: Double,
        itemQuantityType : QuantityTypeEnum
    ): Result<Item>
    suspend fun getItem(itemId: String): Result<Item>
    suspend fun updateItem(
        itemId: String,
        name: String?,
        description: String?,
        price: Double?,
        quantity: Double?,
        itemQuantityType : QuantityTypeEnum?
    ): Result<Pair<Item, Item>>   // Pair(previousItem, updatedItem)
    suspend fun updateIsBuy(itemId: String, isBuy: Boolean): Result<Boolean>
    suspend fun deleteItem(itemId: String): Result<Item>
}
