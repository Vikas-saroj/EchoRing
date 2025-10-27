package com.example.echoring.receiver


import android.util.Log
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.Toast
import com.example.echoring.data.PreferencesManager
import com.example.echoring.service.SmartSilentService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

open class RingerModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {

        val source = intent?.getStringExtra("source") ?: "system"
        Log.d("RingerModeReceiver", "Triggered by: $source")

        Log.d("RINGER_TEST", "Broadcast Received")
        Toast.makeText(context, "Ringer broadcast!", Toast.LENGTH_LONG).show()

        Log.d("TEST_RINGER", "onReceive triggered. intent=${intent?.action}")

        if (intent?.action == AudioManager.RINGER_MODE_CHANGED_ACTION) {

            context.startService(Intent(context, SmartSilentService::class.java))

            Toast.makeText(context, "Receiver triggered", Toast.LENGTH_SHORT).show()

            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val mode = audioManager.ringerMode

            Log.d("TEST_RINGER", "Phone mode changed to: $mode")

            // ✅ Launch coroutine to handle suspend functions
            CoroutineScope(Dispatchers.IO).launch {
                val prefs = PreferencesManager(context)
                val syncEnabled = prefs.syncWithPhoneModeFlow.first() // get latest value

                Log.d("TEST_RINGER", "syncEnabled = $syncEnabled")

                if (syncEnabled) {
                    when (mode) {
                        AudioManager.RINGER_MODE_SILENT,
                        AudioManager.RINGER_MODE_VIBRATE -> {
                            prefs.setAppActive(true)
                            Log.d("TEST_RINGER", "Setting appActive = true")
                        }
                        AudioManager.RINGER_MODE_NORMAL -> {
                            Log.d("TEST_RINGER", "Setting appActive = false")
                            prefs.setAppActive(false)
                        }
                    }
                }
            }
        }
    }
}
