package com.example.kiranamate_android_frontend.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JWTPayloadResponse(
    @SerializedName("user_id") val userId: String,
    @SerializedName("email")   val email: String,
    @SerializedName("user_name") val userName : String
)
