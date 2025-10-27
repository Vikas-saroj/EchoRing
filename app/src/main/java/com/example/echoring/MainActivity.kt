package com.example.echoring



import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.echoring.service.SmartSilentService
import com.example.echoring.ui.ContactsScreen
import com.example.echoring.ui.HomeScreen
import com.example.echoring.ui.SettingsScreen
import com.example.echoring.viewmodel.MainViewModel
import com.example.echoring.viewmodel.MainViewModelFactory
import androidx.core.net.toUri


class MainActivity : ComponentActivity() {
    // ✅ All permissions needed
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val allPermissions = mutableListOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.MODIFY_AUDIO_SETTINGS
    ).apply {
        add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()


    val filter = IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)


    // ✅ Handles the permission results
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val allGranted = result.all { it.value }

            if (!allGranted) {
                Toast.makeText(
                    this,
                    "Please grant all permissions for full functionality",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                proceedAfterPermissions()
            }
        }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1️⃣ Request app permissions
        checkAndRequestPermissions()

        // 2️⃣ Ask for Do Not Disturb access
        checkDoNotDisturbPermission()

        // 3️⃣ Compose UI
        setContent {
            val context = LocalContext.current
            val vm: MainViewModel = viewModel(
                factory = MainViewModelFactory(context.applicationContext)
            )
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                EchoRingApp(vm)
            }
        }


        // ✅ Start the SmartSilentService when the app opens
        val serviceIntent = Intent(this, SmartSilentService::class.java)
        startForegroundService(serviceIntent)



    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkAndRequestPermissions() {
        val missingPermissions = allPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        } else {
            proceedAfterPermissions()
        }
    }

    private fun proceedAfterPermissions() {
        // ✅ All permissions granted, continue app logic here

        val intent = Intent(this, SmartSilentService::class.java)
        startForegroundService(intent)

        // Ask to disable battery optimization
        val packageName = packageName
        val pm = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = "package:$packageName".toUri()
                startActivity(intent)
            } catch (e: Exception) {
                // fallback to open the full settings page
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                startActivity(intent)
            }
        }


    }

    private fun checkDoNotDisturbPermission() {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (!notificationManager.isNotificationPolicyAccessGranted) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            startActivity(intent)
        }
    }
}


@Composable
fun EchoRingApp(vm: MainViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Call, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Contacts") },
                    label = { Text("Contacts") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(vm, Modifier.padding(innerPadding))
            1 -> ContactsScreen(vm, Modifier.padding(innerPadding))
            2 -> SettingsScreen(vm, Modifier.padding(innerPadding))
        }
    }
}
