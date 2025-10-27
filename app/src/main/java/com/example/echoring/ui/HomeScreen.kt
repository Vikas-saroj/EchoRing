package com.example.echoring.ui


import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.echoring.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.echoring.R


@OptIn(ExperimentalMaterial3Api::class) // Only needed if you use experimental APIs
@Composable
fun HomeScreen(vm: MainViewModel,
               modifier: Modifier = Modifier ) {
    val context = LocalContext.current
    val isFeatureEnabled by vm.isFeatureEnabled.collectAsState()
    val threshold by vm.callThreshold.collectAsState()
    val isLinkEnabled by vm.syncWithPhoneMode.collectAsState()

    val scope = rememberCoroutineScope()

    // Arc sweep angle
    val sweep = remember { Animatable(0f) }
    var animating by remember { mutableStateOf(false) }
    var pendingState by remember { mutableStateOf(isFeatureEnabled) }

    // Button color (changes AFTER arc finishes)
    val buttonColor by animateColorAsState(
        targetValue = when {
            !isLinkEnabled -> Color.Gray // disabled color
            isFeatureEnabled -> Color(0xFF4CAF50)
            else -> Color(0xFF2196F3)
        },
        label = "",
        animationSpec = tween(200)
    )

    val imageColor = buttonColor
        .copy(alpha = 0.30f)
        .compositeOver(Color.Black.copy(alpha = 0.8f))

    // Arc color (bright neon)
    val arcColor = if (!isFeatureEnabled && pendingState) Color(0xFF39FF14) else Color(0xff2196F3)
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Smart Silent Mode",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF121212)) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Contacts") },
                    label = { Text("Contacts") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Center column content
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                // 🔵 Outer Canvas for arc
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (animating || sweep.value != 0f) {
                            drawArc(
                                color = arcColor,
                                startAngle = -90f,
                                sweepAngle = sweep.value,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // 🟢 Main button
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLinkEnabled) buttonColor else Color.Gray.copy(alpha = 0.6f)
                            )
                            .clickable(enabled = !animating && isLinkEnabled) {
                                if (!animating) {
                                    animating = true
                                    pendingState = !isFeatureEnabled
                                    val notificationManager =
                                        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                                    if (!notificationManager.isNotificationPolicyAccessGranted) {
                                        val intent =
                                            Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                        context.startActivity(intent)
                                        animating = false
                                        return@clickable
                                    }

                                    scope.launch {
                                        val target = if (pendingState) -360f else 360f
                                        sweep.snapTo(0f)
                                        sweep.animateTo(
                                            target,
                                            animationSpec = tween(500, easing = LinearEasing)
                                        )
                                        vm.toggleFeature(pendingState)
                                        sweep.snapTo(0f)
                                        animating = false
                                    }
                                }
                            }
                    )
                    Image(
                        painter = painterResource(id = R.drawable.main_btn_icon),
                        contentDescription = "Main Button Icon",
                        modifier = Modifier.size(200.dp),
                        colorFilter = ColorFilter.tint(imageColor)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isFeatureEnabled) "Active" else "Inactive",
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "$threshold calls required",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            // 🔻 Message stays pinned at the bottom, independent of button layout
            if (!isLinkEnabled) {
                Text(
                    text = "Sync with Phone Mode is Disabled.\nEnable it in Settings.",
                    color = Color.Red.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 70.dp) // keeps clear of navigation bar
                )
            }
        }
    }

}



