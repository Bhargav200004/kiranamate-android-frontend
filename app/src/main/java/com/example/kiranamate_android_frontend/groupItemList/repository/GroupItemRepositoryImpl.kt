package com.example.kiranamate_android_frontend.groupItemList.repository

import com.example.kiranamate_android_frontend.auth.data.remote.dto.PoolNotificationResponse
import com.example.kiranamate_android_frontend.groupItemList.data.remote.GroupItemApi
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.CreateGroupItemRequest
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.IsBuyGroupRequest
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.UpdateGroupItemRequest
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.groupItemList.model.toDomain
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupItemRepositoryImpl @Inject constructor(
    private val api: GroupItemApi
) : GroupItemRepository {

    override suspend fun getGroupItems(groupId : String , limit : Int, offset: Int): Result<Pair<List<GroupItem>, Boolean>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val apiResponse = api.getGroupItems(groupId = groupId , limit = limit , offset = offset)
                Pair(apiResponse.groupItems.map { it.toDomain() } , apiResponse.hasMore)
            }
        }

    override suspend fun createGroupItem(
        groupId : String,
        name: String,
        description: String?,
        price: Double,
        quantity: Double,
        itemQuantityType : QuantityTypeEnum
    ): Result<GroupItem> = withContext(Dispatchers.IO) {
        runCatching {
            api.createGroupItem(
                groupId = groupId,
                createGroupItemRequest = CreateGroupItemRequest(
                    groupItemName = name,
                    groupItemDescription = description,
                    groupItemPrice = price,
                    groupItemQuantity = quantity,
                    groupItemQuantityType = itemQuantityType
                )
            ).groupItem.toDomain()
        }
    }
//
//    override suspend fun getItem(itemId: String): Result<Item> =
//        withContext(Dispatchers.IO) {
//            runCatching { api.getItem(itemId).item.toDomain() }
//        }
//
    override suspend fun updateGroupItem(
        groupId: String,
        groupItemId : String,
        name: String?,
        description: String?,
        price: Double?,
        quantity: Double?,
        itemQuantityType : QuantityTypeEnum?
    ): Result<GroupItem> = withContext(Dispatchers.IO) {
        runCatching {
            api.updateGroupItem(
                groupId = groupId,
                groupItemId = groupItemId,
                UpdateGroupItemRequest(
                    itemName        = name,
                    itemDescription = description,
                    itemPrice       = price,
                    itemQuantity    = quantity,
                    itemQuantityType = itemQuantityType
                )
            ).updatedItem.toDomain()

        }
    }

    override suspend fun updateGroupItemIsBuy(groupId : String ,groupItemId: String, isBuy: Boolean): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                api.updateGroupIsBuy(groupId, IsBuyGroupRequest(
                    groupItemId = groupItemId,
                    isBuy = isBuy
                )).isBuy
            }
        }
//
    override suspend fun deleteGroupItem(groupId: String , groupItemId: String): Result<GroupItem> =
        withContext(Dispatchers.IO) {
            runCatching { api.deleteGroupItem(groupId=groupId , groupItemId = groupItemId).groupItem.toDomain() }
        }
}
