package com.example.colonize

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var armed by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Button(onClick = {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        startActivity(Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${this@MainActivity.packageName}")
                        ))
                        armed = true
                    } else {
                        launch()
                    }
                }, modifier = Modifier.size(260.dp, 90.dp)) {
                    Text("КОЛОНИЗИРОВАТЬ", fontSize = 20.sp)
                }
            }
            LaunchedEffect(armed) {
                if (armed && Settings.canDrawOverlays(this@MainActivity)) {
                    armed = false
                    launch()
                }
            }
        }
    }

    private fun launch() {
        val i = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
        finishAffinity()
    }
}
