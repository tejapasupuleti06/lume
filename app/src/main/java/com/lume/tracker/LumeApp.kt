package com.lume.tracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.lume.tracker.data.LumeDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LumeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val db = LumeDatabase.get(this)
        CoroutineScope(Dispatchers.IO).launch {
            LumeDatabase.seedIfNeeded(db)
        }
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_REVIEWS,
            "Auto-Logged Payments",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent 1-tap review notification after capturing a payment"
        }
        nm.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_REVIEWS = "lume_payment_reviews"
    }
}
