package com.example.kiranamate_android_frontend.groupItemList.data.remote.dto

import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.google.gson.annotations.SerializedName

data class GroupItemListResponse(
    @SerializedName("pool_items")   val groupItems: List<GroupItemDto>,
    @SerializedName("message") val message: String,
    @SerializedName("has_more") val hasMore: Boolean,
    @SerializedName("next_offset") val nextOffset: Int?
)

data class CreateGroupItemRequest(
    @SerializedName("item_name")        val groupItemName: String,
    @SerializedName("item_description") val groupItemDescription: String?,
    @SerializedName("item_price")       val groupItemPrice: Double,
    @SerializedName("item_quantity")    val groupItemQuantity: Double,
    @SerializedName("item_quantity_type") val groupItemQuantityType : QuantityTypeEnum
)

data class CreateGroupItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("pool_item") val groupItem: GroupItemDto
)

data class GetItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("item")    val item: GroupItemDto
)

data class UpdateGroupItemRequest(
    @SerializedName("item_name")        val itemName: String?     = null,
    @SerializedName("item_description") val itemDescription: String? = null,
    @SerializedName("item_price")       val itemPrice: Double?    = null,
    @SerializedName("item_quantity")    val itemQuantity: Double?     = null,
    @SerializedName("item_quantity_type") val itemQuantityType : QuantityTypeEnum? = null
)

data class UpdateGroupItemResponse(
    @SerializedName("message")       val message: String,
    @SerializedName("updated_item")  val updatedItem: GroupItemDto
)

data class DeleteGroupItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("pool_item")  val groupItem: GroupItemDto
)

data class IsBuyGroupRequest(
    @SerializedName("item_id") val groupItemId : String,
    @SerializedName("is_buy") val isBuy: Boolean
)

/** Response from PATCH /v1/items/{item_id}/is-buy */
data class IsBuyGroupResponse(
    @SerializedName("is_buy")  val isBuy: Boolean,
    @SerializedName("message") val message: String
)
