package com.example.ios27control

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ControlCenterScreen(
                onRequestOverlay = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun ControlCenterScreen(onRequestOverlay: () -> Unit) {
    val scope = rememberCoroutineScope()
    var statusText by remember { mutableStateOf("Ready - Grant root in KernelSU") }
    var wifiEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Control Center",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlTile(
                title = if (wifiEnabled) "Wi-Fi: On" else "Wi-Fi: Off",
                active = wifiEnabled,
                modifier = Modifier.weight(1f),
                onClick = {
                    val nextState = !wifiEnabled
                    wifiEnabled = nextState
                    val cmd = if (nextState) "svc wifi enable" else "svc wifi disable"
                    scope.launch {
                        val (code, out) = RootShell.exec(cmd)
                        statusText = "Wi-Fi ($code): ${out.ifEmpty { "OK" }}"
                    }
                }
            )

            ControlTile(
                title = "Restart SysUI",
                active = false,
                modifier = Modifier.weight(1f),
                onClick = {
                    scope.launch {
                        val (code, out) = RootShell.exec("killall com.android.systemui")
                        statusText = "SysUI ($code): ${out.ifEmpty { "Restarted" }}"
                    }
                }
            )
        }

        ControlTile(
            title = "Allow Overlay Permission",
            active = false,
            modifier = Modifier.fillMaxWidth(),
            onClick = onRequestOverlay
        )

        Text(
            text = statusText,
            color = Color(0xFFA0A8B8),
            fontSize = 13.sp
        )
    }
}

@Composable
fun ControlTile(
    title: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (active) Color(0xFF0A84FF) else Color(0xFF1C2029))
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
