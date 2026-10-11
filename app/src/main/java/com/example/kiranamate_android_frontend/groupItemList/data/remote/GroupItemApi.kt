package com.example.kiranamate_android_frontend.groupItemList.data.remote

import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.CreateGroupItemRequest
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.CreateGroupItemResponse
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.DeleteGroupItemResponse
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.GroupItemListResponse
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.IsBuyGroupRequest
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.IsBuyGroupResponse
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.UpdateGroupItemRequest
import com.example.kiranamate_android_frontend.groupItemList.data.remote.dto.UpdateGroupItemResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.CreateItemRequest
import com.example.kiranamate_android_frontend.item.data.remote.dto.CreateItemResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.DeleteItemResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.GetItemResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.IsBuyRequest
import com.example.kiranamate_android_frontend.item.data.remote.dto.IsBuyResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.ItemListResponse
import com.example.kiranamate_android_frontend.item.data.remote.dto.UpdateItemRequest
import com.example.kiranamate_android_frontend.item.data.remote.dto.UpdateItemResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GroupItemApi {

    @GET("v1/user_pool/items/{pool_id}")
    suspend fun getGroupItems(@Path("pool_id") groupId : String): GroupItemListResponse

    @POST("v1/user_pool/add/item/{pool_id}")
    suspend fun createGroupItem(@Path("pool_id") groupId : String, @Body createGroupItemRequest: CreateGroupItemRequest): CreateGroupItemResponse

    @GET("v1/items/{item_id}")
    suspend fun getItem(@Path("item_id") itemId: String): GetItemResponse

    @PUT("v1/user_pool/item/{pool_id}/{item_id}")
    suspend fun updateGroupItem(
        @Path("pool_id") groupId : String,
        @Path("item_id") groupItemId : String,
        @Body updateGroupItemRequest : UpdateGroupItemRequest
    ): UpdateGroupItemResponse

    @PATCH("v1/items/{item_id}/is-buy")
    suspend fun updateGroupIsBuy(
        @Path("item_id") itemId: String,
        @Body isBuyGroupRequest: IsBuyGroupRequest
    ): IsBuyGroupResponse

    @DELETE("v1/user_pool/item/{pool_id}/{item_id}")
    suspend fun deleteGroupItem(
        @Path("pool_id") groupId: String ,
        @Path("item_id") groupItemId : String,
    ): DeleteGroupItemResponse
}
