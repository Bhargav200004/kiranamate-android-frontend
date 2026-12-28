package com.example.kiranamate_android_frontend.group.data

import com.example.kiranamate_android_frontend.group.data.remote.dto.AddGroupRequest
import com.example.kiranamate_android_frontend.group.data.remote.dto.CreateGroupRequest
import com.example.kiranamate_android_frontend.group.data.remote.dto.DeleteGroupResponse
import com.example.kiranamate_android_frontend.group.data.remote.dto.GroupAddResponse
import com.example.kiranamate_android_frontend.group.data.remote.dto.GroupCreateResponse
import com.example.kiranamate_android_frontend.group.data.remote.dto.UserEnrollGroupResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface GroupApi {
    @GET("v1/user_pool")
    suspend fun getUserEnrollGroupList() : UserEnrollGroupResponse

    @POST("v1/user_pool/create")
    suspend fun createUserGroup(@Body createGroupRequest : CreateGroupRequest) : GroupCreateResponse

    @POST("v1/user_pool/add")
    suspend fun addUserGroup(@Body addGroupRequest: AddGroupRequest) : GroupAddResponse

    @DELETE("v1/user_pool/{pool_id}")
    suspend fun deleteUserGroup(@Path("pool_id") groupId : String) : DeleteGroupResponse
}