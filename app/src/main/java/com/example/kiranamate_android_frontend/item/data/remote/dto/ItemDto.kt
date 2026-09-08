package com.example.kiranamate_android_frontend.item.data.remote.dto

import com.google.gson.annotations.SerializedName

/** The canonical Item shape returned by every backend response. */
data class ItemDto(
    @SerializedName("item_id")          val itemId: String,
    @SerializedName("item_name")        val itemName: String,
    @SerializedName("item_description") val itemDescription: String?,
    @SerializedName("item_price")       val itemPrice: String,
    @SerializedName("item_quantity")    val itemQuantity: Int,
    @SerializedName("is_buy")           val isBuy: Boolean,
    @SerializedName("created_by")       val createdBy: String,
    @SerializedName("created_at")       val createdAt: String,
    @SerializedName("updated_at")       val updatedAt: String
)
