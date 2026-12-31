package com.kiranamate.app.util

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