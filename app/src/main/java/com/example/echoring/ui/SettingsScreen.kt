package com.example.echoring.ui

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.echoring.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import android.content.Intent
import com.example.echoring.service.SmartSilentService
import androidx.core.content.edit

@Composable
fun CallThresholdDropdown(
    value: Int,
    onValueChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("$value")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            (2..9).forEach { num ->
                DropdownMenuItem(
                    text = { Text(num.toString()) },
                    onClick = {
                        onValueChange(num)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val isLinkEnabled by vm.syncWithPhoneMode.collectAsState()
    val threshold by vm.callThreshold.collectAsState(initial = 3)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 🔹 Read saved user title
    val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    var userTitle by remember { mutableStateOf(prefs.getString("user_title", "Private Bodyguard") ?: "Private Bodyguard") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Heading
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(Modifier.height(20.dp))

        HorizontalDivider(thickness = 1.dp, color = Color.Gray)

        // --- Custom Notification Name ---
        Text("Notification Name:", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = userTitle,
            onValueChange = { userTitle = it },
            placeholder = { Text("Name ur BodyGaurd:") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                prefs.edit() { putString("user_title", userTitle) }

                // 🔹 Send an update action to the running service
                val updateIntent = Intent(context, SmartSilentService::class.java).apply {
                    action = SmartSilentService.ACTION_UPDATE_USER_TITLE
                    putExtra(SmartSilentService.EXTRA_USER_TITLE, userTitle)
                }
                context.startForegroundService(updateIntent)
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save")
        }



        HorizontalDivider(thickness = 1.dp, color = Color.Gray)

        // --- Call threshold row ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Call Threshold:", style = MaterialTheme.typography.titleMedium)
            CallThresholdDropdown(value = threshold, onValueChange = { vm.setThreshold(it) })
        }

        HorizontalDivider(thickness = 1.dp, color = Color.Gray)

        // --- Sync with phone mode switch ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Link app with phone profile", style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = isLinkEnabled,
                onCheckedChange = { enabled ->
                    scope.launch {
                        vm.setSyncWithPhoneMode(enabled)

                        if (enabled) {
                            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                            val mode = audioManager.ringerMode

                            when (mode) {
                                AudioManager.RINGER_MODE_SILENT,
                                AudioManager.RINGER_MODE_VIBRATE -> vm.toggleFeature(true)
                                AudioManager.RINGER_MODE_NORMAL -> vm.toggleFeature(false)
                            }
                        }
                    }
                }
            )
        }
    }
}
