package com.example.echoring.service

import android.app.Notification
import android.app.Service
import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.echoring.R
import com.example.echoring.receiver.RingerModeReceiver
import androidx.core.content.edit

class SmartSilentService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1000
        private const val CHANNEL_VISIBLE = "smart_silent_visible"
        private const val CHANNEL_HIDDEN = "smart_silent_hidden"

        // Action to update the title dynamically
        const val ACTION_UPDATE_USER_TITLE = "ACTION_UPDATE_USER_TITLE"
        const val EXTRA_USER_TITLE = "EXTRA_USER_TITLE"
    }

    private var ringerReceiver: RingerModeReceiver? = null
    private var userTitle: String = "Private Bodyguard"

    override fun onCreate() {
        super.onCreate()
        createChannels()
        registerRingerReceiver()
        userTitle = getUserTitle()
        updateNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_UPDATE_USER_TITLE -> {
                val newTitle = intent.getStringExtra(EXTRA_USER_TITLE)
                if (!newTitle.isNullOrBlank()) {
                    saveUserTitle(newTitle)
                    userTitle = newTitle
                    refreshNotification()
                }
            }
            else -> updateNotification()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterRingerReceiver()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---- Receiver Registration ----
    private fun registerRingerReceiver() {
        if (ringerReceiver == null) {
            ringerReceiver = object : RingerModeReceiver() {
                override fun onReceive(context: Context, intent: Intent?) {
                    super.onReceive(context, intent)
                    // Each time mode changes, refresh the notification visibility
                    refreshNotification()
                }
            }
            val filter = IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(ringerReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                registerReceiver(ringerReceiver, filter)
            }
        }
    }

    private fun unregisterRingerReceiver() {
        try {
            ringerReceiver?.let {
                unregisterReceiver(it)
                ringerReceiver = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ---- Notification Logic ----
    private fun createChannels() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Visible channel (when silent/vibrate)
        val visibleChannel = NotificationChannel(
            CHANNEL_VISIBLE,
            "Smart Silent Active",
            NotificationManager.IMPORTANCE_LOW
        ).apply { setShowBadge(false) }

        // Hidden channel (when normal mode)
        val hiddenChannel = NotificationChannel(
            CHANNEL_HIDDEN,
            "Smart Silent Hidden",
            NotificationManager.IMPORTANCE_MIN
        ).apply { setShowBadge(false) }

        manager.createNotificationChannel(visibleChannel)
        manager.createNotificationChannel(hiddenChannel)
    }

    private fun buildNotification(visible: Boolean): Notification {
        val safeTitle = userTitle.trim()
        return NotificationCompat.Builder(this, if (visible) CHANNEL_VISIBLE else CHANNEL_HIDDEN)
            .setSmallIcon(if (visible) R.drawable.notification_icon else android.R.color.transparent)
            .setContentTitle(if (visible) "$safeTitle Active" else "$safeTitle Sleeping")
            .setContentText(if (visible) "Always guarding your calls" else "")
            .setOngoing(true)
            .setAutoCancel(false)
            .setPriority(
                if (visible) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_MIN
            )
            .setSilent(true)
            .build()
    }

    private fun updateNotification() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val currentMode = audioManager.ringerMode

        val visible = when (currentMode) {
            AudioManager.RINGER_MODE_SILENT,
            AudioManager.RINGER_MODE_VIBRATE -> true
            else -> false
        }

        startForeground(NOTIFICATION_ID, buildNotification(visible))
    }

    fun refreshNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val currentMode = audioManager.ringerMode
        val visible = when (currentMode) {
            AudioManager.RINGER_MODE_SILENT,
            AudioManager.RINGER_MODE_VIBRATE -> true
            else -> false
        }
        manager.notify(NOTIFICATION_ID, buildNotification(visible))
    }

    // ---- Shared Prefs ----
    private fun getUserTitle(): String {
        val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userTitle = prefs.getString("user_title", "Private Bodyguard") ?: "Private Bodyguard"
        Log.d("PrefsDebug_gettitle", "Loaded user title = $userTitle")
        return userTitle
    }

    private fun saveUserTitle(title: String) {
        val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit() { putString("user_title", title) }
        Log.d("PrefsDebug_save", "Saved user title = $title")
    }
}
