package com.example.echoring.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.echoring.service.SmartSilentService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device booted — starting service")

            val serviceIntent = Intent(context, SmartSilentService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
