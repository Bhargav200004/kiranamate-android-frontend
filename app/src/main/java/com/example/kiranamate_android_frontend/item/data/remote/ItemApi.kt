package com.example.kiranamate_android_frontend.item.data.remote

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
import retrofit2.http.Query

interface ItemApi {

    @GET("v1/items")
    suspend fun getItems(@Query("limit") limit : Int, @Query("offset") offset : Int): ItemListResponse

    @POST("v1/items")
    suspend fun createItem(@Body request: CreateItemRequest): CreateItemResponse

    @GET("v1/items/{item_id}")
    suspend fun getItem(@Path("item_id") itemId: String): GetItemResponse

    @PUT("v1/items/{item_id}")
    suspend fun updateItem(
        @Path("item_id") itemId: String,
        @Body request: UpdateItemRequest
    ): UpdateItemResponse

    @PATCH("v1/items/{item_id}/is-buy")
    suspend fun updateIsBuy(
        @Path("item_id") itemId: String,
        @Body request: IsBuyRequest
    ): IsBuyResponse

    @DELETE("v1/items/{item_id}")
    suspend fun deleteItem(@Path("item_id") itemId: String): DeleteItemResponse
}
