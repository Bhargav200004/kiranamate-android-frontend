package com.example.kiranamate_android_frontend.group.model

import com.example.kiranamate_android_frontend.group.data.remote.dto.GroupDto
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class Group(
    val groupId: String,
    val name : String,
    val inviteCode: String,
    val role: String,
    val poolCreatedAt: String,
    val joinedAt: String
) {
    val timeDisplay: String
        get() = try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                .also { it.timeZone = TimeZone.getTimeZone("UTC") }
            val date = sdf.parse(poolCreatedAt) ?: return ""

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

fun GroupDto.toDomain() = Group(
    groupId        = groupId,
    name          = name,
    inviteCode    = inviteCode,
    role          = role,
    poolCreatedAt = poolCreatedAt,
    joinedAt      = joinedAt
)

