package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class ReayaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
            Log.d("ReayaApplication", "FirebaseApp initialized successfully")
        } catch (e: Exception) {
            Log.e("ReayaApplication", "Failed to initialize FirebaseApp", e)
        }
    }
}
