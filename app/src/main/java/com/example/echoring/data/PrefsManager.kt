package com.example.echoring.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.echoring.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

val Context.dataStore by preferencesDataStore("app_prefs")

object PrefKeys {
    val APP_ACTIVE = booleanPreferencesKey("app_active")
    val THRESHOLD = intPreferencesKey("threshold")
    val CONTACTS = stringPreferencesKey("contacts")
    val SYNC_WITH_PHONE_MODE = booleanPreferencesKey("sync_with_phone_mode")
}

class PreferencesManager(private val context: Context) {

    val appActiveFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[PrefKeys.APP_ACTIVE] ?: false }

    val thresholdFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[PrefKeys.THRESHOLD] ?: 3 }

    val contactsFlow: Flow<List<Contact>> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.CONTACTS]?.let {
            try {
                Json.decodeFromString<List<Contact>>(it)
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()
    }

    val syncWithPhoneModeFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[PrefKeys.SYNC_WITH_PHONE_MODE] ?: true } // default true


    // Default notification name
    val userTitleFlow = context.dataStore.data.map { prefs ->
        prefs[stringPreferencesKey("user_notification_title")] ?: "Private Bodyguard"
    }

    // --- Save functions (write values) ---
    suspend fun setAppActive(isActive: Boolean) {
        Log.d("TEST_PREFS", "Saving appActive = $isActive")
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.APP_ACTIVE] = isActive
        }
    }

    suspend fun setSyncWithPhoneMode(enabled: Boolean) {
        Log.d("TEST_PREFS", "Saving syncWithPhoneMode = $enabled")
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.SYNC_WITH_PHONE_MODE] = enabled
        }
    }


    suspend fun saveThreshold(value: Int) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.THRESHOLD] = value
        }
    }

    suspend fun saveContacts(contacts: List<Contact>) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.CONTACTS] = Json.encodeToString(contacts)
        }
    }

    // notification name
    suspend fun setUserTitle(title: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey("user_notification_title")] = title
        }
    }
}

