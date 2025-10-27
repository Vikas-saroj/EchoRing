package com.example.echoring.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.echoring.service.SmartSilentService

class ServiceStarterReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val serviceIntent = Intent(context, SmartSilentService::class.java)
        context.startForegroundService(serviceIntent)
    }
}
