package com.example.kiranamate_android_frontend.groupItemList.repository

import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum

interface GroupItemRepository {
    suspend fun getGroupItems(groupId : String): Result<List<GroupItem>>
    suspend fun createGroupItem(
        groupId : String,
        name: String,
        description: String?,
        price: Double,
        quantity: Double,
        itemQuantityType : QuantityTypeEnum
    ): Result<GroupItem>
//    suspend fun getItem(itemId: String): Result<GroupItem>
    suspend fun updateGroupItem(
        groupId: String,
        groupItemId : String,
        name: String?,
        description: String?,
        price: Double?,
        quantity: Double?,
        itemQuantityType : QuantityTypeEnum?
    ): Result<GroupItem>
    suspend fun updateIsBuy(groupItemId: String, isBuy: Boolean): Result<Boolean>
    suspend fun deleteGroupItem(groupId: String , groupItemId: String): Result<GroupItem>
}
