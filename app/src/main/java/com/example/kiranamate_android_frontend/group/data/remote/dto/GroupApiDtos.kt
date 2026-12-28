package com.example.kiranamate_android_frontend.group.data.remote.dto
import com.google.gson.annotations.SerializedName


data class UserEnrollGroupResponse(
    @SerializedName("message") val message : String,
    @SerializedName("pool_enroll") val groupEnroll : List<GroupDto>
)

data class CreateGroupRequest(
    @SerializedName("pool_name") val groupName : String,
)

data class AddGroupRequest(
    @SerializedName("invite_code") val inviteCode : String,
)

data class GroupCreateResponse(
    @SerializedName("message") val message : String,
    @SerializedName("user_enroll_pool") val groupEnroll : GroupDto
)

data class GroupAddResponse(
    @SerializedName("message") val message : String,
    @SerializedName("user_enroll_pool") val groupEnroll : GroupDto
)

data class DeleteGroupResponse(
    @SerializedName("message") val message : String,
    @SerializedName("pool_id") val groupId : String
)