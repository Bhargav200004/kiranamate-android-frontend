package com.example.kiranamate_android_frontend.item.repository

import com.example.kiranamate_android_frontend.item.data.remote.ItemApi
import com.example.kiranamate_android_frontend.item.data.remote.dto.CreateItemRequest
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.example.kiranamate_android_frontend.item.data.remote.dto.UpdateItemRequest
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.item.model.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val api: ItemApi
) : ItemRepository {

    override suspend fun getItems(limit : Int, offset: Int): Result<Pair<List<Item> , Boolean>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val apiResponse = api.getItems(limit = limit , offset = offset)
                Pair(apiResponse.items.map { it.toDomain() } , apiResponse.hasMore)
            }
        }

    override suspend fun createItem(
        name: String,
        description: String?,
        price: Double,
        quantity: Double,
        itemQuantityType : QuantityTypeEnum
    ): Result<Item> = withContext(Dispatchers.IO) {
        runCatching {
            api.createItem(
                CreateItemRequest(
                    itemName        = name,
                    itemDescription = description,
                    itemPrice       = price,
                    itemQuantity    = quantity,
                    itemQuantityType = itemQuantityType
                )
            ).item.toDomain()
        }
    }

    override suspend fun getItem(itemId: String): Result<Item> =
        withContext(Dispatchers.IO) {
            runCatching { api.getItem(itemId).item.toDomain() }
        }

    override suspend fun updateItem(
        itemId: String,
        name: String?,
        description: String?,
        price: Double?,
        quantity: Double?,
        itemQuantityType : QuantityTypeEnum?
    ): Result<Pair<Item, Item>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.updateItem(
                itemId,
                UpdateItemRequest(
                    itemName        = name,
                    itemDescription = description,
                    itemPrice       = price,
                    itemQuantity    = quantity,
                    itemQuantityType = itemQuantityType
                )
            )
            Pair(response.previousItem.toDomain(), response.updatedItem.toDomain())
        }
    }

    override suspend fun updateIsBuy(itemId: String, isBuy: Boolean): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                api.updateIsBuy(itemId, com.example.kiranamate_android_frontend.item.data.remote.dto.IsBuyRequest(isBuy)).isBuy
            }
        }

    override suspend fun deleteItem(itemId: String): Result<Item> =
        withContext(Dispatchers.IO) {
            runCatching { api.deleteItem(itemId).item.toDomain() }
        }
}
