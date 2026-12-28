package com.example.kiranamate_android_frontend.item.data.remote.dto

import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.GroupItemDto
import com.google.gson.annotations.SerializedName

data class ItemListResponse(
    @SerializedName("items")   val items: List<ItemDto>,
    @SerializedName("message") val message: String,
    @SerializedName("has_more") val hasMore: Boolean,
    @SerializedName("next_offset") val nextOffset: Int?
)

data class CreateItemRequest(
    @SerializedName("item_name")        val itemName: String,
    @SerializedName("item_description") val itemDescription: String?,
    @SerializedName("item_price")       val itemPrice: Double,
    @SerializedName("item_quantity")    val itemQuantity: Double,
    @SerializedName("item_quantity_type") val itemQuantityType : QuantityTypeEnum
)

data class CreateItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("item")    val item: ItemDto
)

data class GetItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("item")    val item: ItemDto
)

data class UpdateItemRequest(
    @SerializedName("item_name")        val itemName: String?     = null,
    @SerializedName("item_description") val itemDescription: String? = null,
    @SerializedName("item_price")       val itemPrice: Double?    = null,
    @SerializedName("item_quantity")    val itemQuantity: Double?     = null,
    @SerializedName("item_quantity_type") val itemQuantityType : QuantityTypeEnum? = null
)

data class UpdateItemResponse(
    @SerializedName("message")       val message: String,
    @SerializedName("previous_item") val previousItem: ItemDto,
    @SerializedName("updated_item")  val updatedItem: ItemDto
)

data class DeleteItemResponse(
    @SerializedName("message") val message: String,
    @SerializedName("item")    val item: ItemDto
)

data class IsBuyRequest(
    @SerializedName("is_buy") val isBuy: Boolean
)

/** Response from PATCH /v1/items/{item_id}/is-buy */
data class IsBuyResponse(
    @SerializedName("is_buy")  val isBuy: Boolean,
    @SerializedName("message") val message: String
)
