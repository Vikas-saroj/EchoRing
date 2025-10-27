package com.example.echoring.viewmodel

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoring.data.PreferencesManager
import com.example.echoring.model.Contact
import com.example.echoring.service.SmartSilentService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val appContext: Context,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _contacts = MutableStateFlow(listOf<Contact>())
    val contacts: StateFlow<List<Contact>> = _contacts

    private val _isFeatureEnabled = MutableStateFlow(false)
    val isFeatureEnabled = _isFeatureEnabled.asStateFlow()

    private val _callThreshold = MutableStateFlow(3)
    val callThreshold = _callThreshold.asStateFlow()

    private val _syncWithPhoneMode = MutableStateFlow(true)
    val syncWithPhoneMode = _syncWithPhoneMode.asStateFlow()


    init {
        // Keep UI in sync with DataStore values
        /*

        viewModelScope.launch {
            prefs.appActiveFlow.collect { _isFeatureEnabled.value = it }
        }
         */

        viewModelScope.launch {
            prefs.appActiveFlow.collect { value ->
                _isFeatureEnabled.value = value
            }
        }


        viewModelScope.launch {
            prefs.thresholdFlow.collect { _callThreshold.value = it }
        }

        viewModelScope.launch {
            prefs.contactsFlow.collect { savedContacts -> _contacts.value = savedContacts }
        }

        viewModelScope.launch {
            prefs.syncWithPhoneModeFlow.collect { enabled ->
                _syncWithPhoneMode.value = enabled
            }
        }
    }

    // --- Contacts ---
    fun addContact(contact: Contact) {
        val newList = (_contacts.value + contact).distinctBy { it.phone }
        _contacts.value = newList
        viewModelScope.launch { prefs.saveContacts(newList) }
    }

    fun removeContact(contact: Contact) {
        val newList = _contacts.value.filterNot { it.phone == contact.phone }
        _contacts.value = newList
        viewModelScope.launch { prefs.saveContacts(newList) }
    }

    // --- Threshold ---
    fun setThreshold(threshold: Int) {
        _callThreshold.value = threshold
        viewModelScope.launch { prefs.saveThreshold(threshold) }
    }

    fun setSyncWithPhoneMode(enabled: Boolean) {
        _syncWithPhoneMode.value = enabled
        viewModelScope.launch { prefs.setSyncWithPhoneMode(enabled) }
    }

    // --- Main Feature Toggle ---

    fun toggleFeature(enable: Boolean) {
        Log.d("TEST_VM", "toggleFeature called with: $enable")
        val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


        viewModelScope.launch {
            try {
                if (enable) {
                    if (notificationManager.isNotificationPolicyAccessGranted) {
                        // 🔇 Turn to VIBRATE
                        audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE


                    } else {
                        val intent = Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        appContext.startActivity(intent)
                        return@launch
                    }
                } else {
                    // 🔊 Back to NORMAL mode
                    audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL

                }

                _isFeatureEnabled.value = enable
                prefs.setAppActive(enable)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}
