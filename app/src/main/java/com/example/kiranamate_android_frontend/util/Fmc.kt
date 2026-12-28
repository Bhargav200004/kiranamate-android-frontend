package com.example.kiranamate_android_frontend.util

import android.util.Log
import com.google.firebase.installations.FirebaseInstallations
import kotlinx.coroutines.tasks.await

suspend fun getFmcToken() : String? {
    return try {
        val fid = FirebaseInstallations.getInstance().id.await()
        fid
    } catch (e : Exception){
        null
    }
}