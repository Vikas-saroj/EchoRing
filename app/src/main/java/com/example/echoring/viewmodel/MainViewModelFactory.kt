package com.example.echoring.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.echoring.data.PreferencesManager

class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext  // ✅ Always use appContext
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                appContext,
                PreferencesManager(appContext)   // ✅ use same appContext here
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
