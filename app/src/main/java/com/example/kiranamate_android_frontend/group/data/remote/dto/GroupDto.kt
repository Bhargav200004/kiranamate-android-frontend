package com.example.kiranamate_android_frontend.group.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GroupDto(
    @SerializedName("pool_id") val groupId : String,
    @SerializedName("name") val name : String,
    @SerializedName("invite_code") val inviteCode : String,
    @SerializedName("role") val role : String,
    @SerializedName("pool_created_at") val poolCreatedAt : String,
    @SerializedName("joined_at") val joinedAt : String
)