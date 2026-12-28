package com.example.kiranamate_android_frontend.groupItemList.data.remote.dto

import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.google.gson.annotations.SerializedName
import java.util.Date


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