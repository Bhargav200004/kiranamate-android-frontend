package com.kiranamate.app.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JWTVerifyRequest(
    @SerializedName("access_token") val accessToken: String
)
