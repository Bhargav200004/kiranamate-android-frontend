package com.example.kiranamate_android_frontend.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoogleTokenRequest(
    @SerializedName("google_token") val googleToken: String,
    @SerializedName("fmc_id") val fmcId : String?
)
