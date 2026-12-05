package com.asxar.azam

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class AsxarApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createOverlayNotificationChannel()
    }

    private fun createOverlayNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                OVERLAY_CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val OVERLAY_CHANNEL_ID = "asxar_overlay_channel"
    }
}
