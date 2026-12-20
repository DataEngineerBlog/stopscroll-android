package com.stopscroll.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.stopscroll.app.data.db.StopScrollDatabase
import com.stopscroll.app.data.prefs.PreferencesRepository

class StopScrollApp : Application() {

    lateinit var database: StopScrollDatabase
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = StopScrollDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_FOCUS,
                getString(R.string.notification_channel_focus),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notification_channel_focus_desc)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_FOCUS = "focus_sessions"
    }
}
