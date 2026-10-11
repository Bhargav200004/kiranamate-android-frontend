package com.example.kiranamate_android_frontend.groupItemList.model

import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.GroupItemDto
import com.example.kiranamate_android_frontend.item.data.remote.dto.ItemDto
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class GroupItem(
    val itemId: String,
    val itemName: String,
    val itemDescription: String?,
    val itemPrice: Double,
    val itemQuantity: Double,
    val itemQuantityType : QuantityTypeEnum,
    val isBuy: Boolean,
    val createdBy: String,
    val createdAt: String,
) {
    /** Display-ready price with rupee symbol. */
    val priceDisplay: String get() = "$itemPrice"

    /**
     * Human-readable timestamp for the last update.
     * Examples: "Today at 2:30 PM", "Yesterday at 9:00 AM", "Aug 31 at 2:00 PM"
     */
    val timeDisplay: String
        get() = try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                .also { it.timeZone = TimeZone.getTimeZone("UTC") }
            val date = sdf.parse(createdAt) ?: return ""

            val calNow  = Calendar.getInstance()
            val calDate = Calendar.getInstance().also { it.time = date }

            val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
            val timeStr = timeFmt.format(date)

            val sameYear = calDate.get(Calendar.YEAR) == calNow.get(Calendar.YEAR)
            val dayDiff  = calNow.get(Calendar.DAY_OF_YEAR) - calDate.get(Calendar.DAY_OF_YEAR)

            when {
                sameYear && dayDiff == 0 -> "Today at $timeStr"
                sameYear && dayDiff == 1 -> "Yesterday at $timeStr"
                else -> SimpleDateFormat("MMM d 'at' h:mm a", Locale.getDefault()).format(date)
            }
        } catch (_: Exception) {
            ""
        }
}

// ── Mapper ────────────────────────────────────────────────────────────────────

fun GroupItemDto.toDomain() = GroupItem(
    itemId          = itemId,
    itemName        = itemName,
    itemDescription = itemDescription,
    itemPrice       = itemPrice,
    itemQuantity    = itemQuantity,
    itemQuantityType = itemQuantityType,
    isBuy           = isBuy,
    createdBy       = createdBy,
    createdAt       = createdAt
)
