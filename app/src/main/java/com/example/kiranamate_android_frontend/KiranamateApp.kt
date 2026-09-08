package com.example.kiranamate_android_frontend

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — required by Hilt to generate its component hierarchy.
 * All Hilt-injected objects are rooted here.
 */
@HiltAndroidApp
class KiranamateApp : Application()
