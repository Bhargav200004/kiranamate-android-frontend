package com.kiranamate.app.groupItemList.data.remote.dto

import com.kiranamate.app.item.data.remote.dto.QuantityTypeEnum
import com.google.gson.annotations.SerializedName


data class GroupItemDto(
    @SerializedName("item_id")          val itemId: String,
    @SerializedName("item_name")        val itemName: String,
    @SerializedName("item_description") val itemDescription: String?,
    @SerializedName("item_price")       val itemPrice: Double,
    @SerializedName("item_quantity")    val itemQuantity: Double,
    @SerializedName("item_quantity_type") val itemQuantityType : QuantityTypeEnum = QuantityTypeEnum.OTHER,
    @SerializedName("is_buy")           val isBuy: Boolean,
    @SerializedName("created_by")       val createdBy: String,
    @SerializedName("created_at")       val createdAt: String,
)