package com.example.kiranamate_android_frontend.groupItemList.model

import android.view.Display
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.GroupItemDto
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem.Companion.calculateDateHeader
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem.Companion.calculateTimeDisplay
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem.Companion.parseDate
import com.example.kiranamate_android_frontend.item.data.remote.dto.ItemDto
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.time.Instant

data class GroupItem(
    val groupId : String? = null,
    val itemId: String,
    val itemName: String,
    val itemDescription: String?,
    val itemPrice: Double,
    val itemQuantity: Double,
    val itemQuantityType : QuantityTypeEnum,
    val isBuy: Boolean,
    val createdBy: String,
    val createdAt: String,

    val priceDisplay: String,
    val timeDisplay : String,
    val dateHeaderDisplay: String
){
    companion object {

        fun parseDate(createdAt: String): Date? {
            return try {
                val cleanDateString = createdAt.substringBefore(".").removeSuffix("Z")
                val sdf = SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss",
                    Locale.getDefault()
                )
                sdf.parse(cleanDateString)
            } catch (e: Exception) {
                null
            }
        }

        fun calculateDateHeader(date: Date?): String {
            if (date == null) return "Bhargav"

            val calNow = Calendar.getInstance()
            val calDate = Calendar.getInstance().also { it.time = date }

            // Normalize both calendars to midnight to safely calculate day differences
            calNow.set(Calendar.HOUR_OF_DAY, 0)
            calNow.set(Calendar.MINUTE, 0)
            calNow.set(Calendar.SECOND, 0)
            calNow.set(Calendar.MILLISECOND, 0)

            calDate.set(Calendar.HOUR_OF_DAY, 0)
            calDate.set(Calendar.MINUTE, 0)
            calDate.set(Calendar.SECOND, 0)
            calDate.set(Calendar.MILLISECOND, 0)

            val diffMillis = calNow.timeInMillis - calDate.timeInMillis
            val diffDays = diffMillis / (24 * 60 * 60 * 1000)
            val sameYear = calDate.get(Calendar.YEAR) == calNow.get(Calendar.YEAR)

            return when {
                diffDays == 0L -> "Today"
                diffDays == 1L -> "Yesterday"
                sameYear -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
                else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
            }
        }

        fun calculateTimeDisplay(date: Date?): String {
            if (date == null) return ""
            return SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
        }
    }
}

// ── Mapper ────────────────────────────────────────────────────────────────────

fun GroupItemDto.toDomain() : GroupItem {

    val dateHeader = calculateDateHeader(parseDate(createdAt))
    val timeStr = calculateTimeDisplay(parseDate(createdAt))

    return GroupItem(
        itemId = itemId,
        itemName = itemName,
        itemDescription = itemDescription,
        itemPrice = itemPrice,
        itemQuantity = itemQuantity,
        itemQuantityType = itemQuantityType,
        isBuy = isBuy,
        createdBy = createdBy,
        createdAt = createdAt,
        priceDisplay    = "$itemPrice",
        timeDisplay     = timeStr,
        dateHeaderDisplay = dateHeader
    )
}
