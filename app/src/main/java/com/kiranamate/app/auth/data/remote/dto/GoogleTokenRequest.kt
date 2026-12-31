package com.kiranamate.app.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoogleTokenRequest(
    @SerializedName("google_token") val googleToken: String,
    @SerializedName("fmc_id") val fmcId : String?
)
