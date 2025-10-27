package com.example.echoring.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import com.example.echoring.data.PreferencesManager
import com.example.echoring.util.normalizePhoneNumber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class CallReceiver : BroadcastReceiver() {
    companion object {
        private val callCountMap = mutableMapOf<String, Int>()
    }




    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val prefs = PreferencesManager(context)

        CoroutineScope(Dispatchers.IO).launch {
            val isFeatureOn = prefs.appActiveFlow.first()
            if (!isFeatureOn) return@launch  // ✅ do nothing if main toggle is off

            val contacts = prefs.contactsFlow.first()
            val threshold = prefs.thresholdFlow.first()

            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val rawNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
            val normalizedIncoming = normalizePhoneNumber(rawNumber)



            if (normalizedIncoming.isEmpty() || state == null) return@launch

            // Only act when the phone is ringing
            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                val isInList = contacts.any {
                    normalizePhoneNumber(it.phone) == normalizedIncoming
                }

                //Log.d("CallReceiver", "📞 State: $state, Incoming: $normalizedIncoming")

                if (isInList) {
                    val count = callCountMap.getOrDefault(normalizedIncoming, 0) + 1
                    callCountMap[normalizedIncoming] = count

                    Log.d("Count", "📞 count: $count,  map: $callCountMap")

                    if (count >= threshold) {
                        callCountMap[normalizedIncoming] = 0
                        triggerAlert(context)
                    }
                }
            }

            // Reset on idle if needed
            if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                CoroutineScope(Dispatchers.Default).launch {
                    delay(10 * 60 * 1000) // 10 minutes
                    callCountMap.clear()
                }

                //Log.d("Deleting", "📞 callcountmap is deleted")
            }

        }
    }

    private suspend fun triggerAlert(context: Context) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "🚨 Boss important call!", Toast.LENGTH_SHORT).show()
        }
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

            // ✅ force phone out of silent/vibrate mode
            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL

            /*

            // ✅ trying to play a short tone for 10s
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(
                context,
                android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
            )
            mediaPlayer?.start()

            CoroutineScope(Dispatchers.IO).launch {
                delay(10_000)
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            }

             */
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

