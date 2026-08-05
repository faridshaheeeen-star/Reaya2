package com.example.data.firebase

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

class FirebaseAnalyticsCrashlytics private constructor(context: Context) {

    private var analytics: FirebaseAnalytics? = null
    private var crashlytics: FirebaseCrashlytics? = null

    init {
        try {
            analytics = FirebaseAnalytics.getInstance(context)
            crashlytics = FirebaseCrashlytics.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Analytics/Crashlytics initialization warning: ${e.message}")
        }
    }

    fun logEvent(eventName: String, params: Bundle? = null) {
        try {
            analytics?.logEvent(eventName, params)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event $eventName", e)
        }
    }

    fun logScreenView(screenName: String, screenClass: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }
        logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    fun logUserAuth(userId: String, role: String) {
        try {
            analytics?.setUserId(userId)
            analytics?.setUserProperty("user_role", role)
            crashlytics?.setUserId(userId)
            crashlytics?.setCustomKey("user_role", role)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user auth telemetry", e)
        }
    }

    fun recordException(throwable: Throwable) {
        try {
            crashlytics?.recordException(throwable)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to record crashlytics exception", e)
        }
    }

    fun logMessage(message: String) {
        try {
            crashlytics?.log(message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log crashlytics message", e)
        }
    }

    companion object {
        private const val TAG = "ReayaTelemetry"

        @Volatile
        private var instance: FirebaseAnalyticsCrashlytics? = null

        fun getInstance(context: Context): FirebaseAnalyticsCrashlytics {
            return instance ?: synchronized(this) {
                instance ?: FirebaseAnalyticsCrashlytics(context.applicationContext).also { instance = it }
            }
        }
    }
}
