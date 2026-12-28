package com.example.kiranamate_android_frontend

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — required by Hilt to generate its component hierarchy.
 * All Hilt-injected objects are rooted here.
 */
@HiltAndroidApp
class KiranamateApp : Application(){
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }

}
