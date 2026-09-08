package com.example.kiranamate_android_frontend.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BackendAuthResponse(
    @SerializedName("access_token")    val accessToken: String,
    @SerializedName("is_new_user")     val isNewUser: Boolean,
    @SerializedName("profile_image_url") val profileImageUrl: String,
    @SerializedName("token_type")      val tokenType: String,
    @SerializedName("user_email")      val userEmail: String,
    @SerializedName("user_id")         val userId: String,
    @SerializedName("user_name")       val userName: String
)
