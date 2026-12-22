package com.imybbb.srvmonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.imybbb.srvmonitor.ui.MonitorScreen
import com.imybbb.srvmonitor.ui.theme.SrvMonitorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkBarColor = 0xFF0A0A0A.toInt()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBarColor),
            navigationBarStyle = SystemBarStyle.dark(darkBarColor)
        )
        setContent {
            SrvMonitorTheme {
                MonitorScreen()
            }
        }
    }
}
