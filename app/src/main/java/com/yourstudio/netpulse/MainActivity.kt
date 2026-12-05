package com.yourstudio.netpulse

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.yourstudio.netpulse.data.Prefs
import com.yourstudio.netpulse.service.SpeedMonitorService
import com.yourstudio.netpulse.ui.history.HistoryScreen
import com.yourstudio.netpulse.ui.main.MainScreen
import com.yourstudio.netpulse.ui.settings.BatteryOptimizationScreen
import com.yourstudio.netpulse.ui.theme.NetPulseTheme

private enum class Screen { MAIN, HISTORY, BATTERY }

class MainActivity : ComponentActivity() {

    private val notifPermLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            startSpeedService()   // نشغّل الخدمة سواء وافق أو رفض (الإشعار فقط لا يظهر عند الرفض)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NetPulseTheme {
                var screen by rememberSaveable { mutableStateOf(Screen.MAIN) }
                var monitoring by remember {
                    mutableStateOf(Prefs.isMonitoringEnabled(this@MainActivity))
                }

                // زر الرجوع يعيد للشاشة الرئيسية بدل الخروج من التطبيق
                BackHandler(enabled = screen != Screen.MAIN) { screen = Screen.MAIN }

                when (screen) {
                    Screen.MAIN -> MainScreen(
                        monitoringEnabled = monitoring,
                        onToggleMonitoring = { on ->
                            monitoring = on
                            setMonitoring(on)
                        },
                        onOpenHistory = { screen = Screen.HISTORY },
                        onOpenSettings = { screen = Screen.BATTERY }
                    )
                    Screen.HISTORY -> HistoryScreen(onBack = { screen = Screen.MAIN })
                    Screen.BATTERY -> BatteryOptimizationScreen(onBack = { screen = Screen.MAIN })
                }
            }
        }

        if (Prefs.isMonitoringEnabled(this)) checkPermissionAndStart()
    }

    private fun setMonitoring(enabled: Boolean) {
        Prefs.setMonitoringEnabled(this, enabled)
        if (enabled) {
            checkPermissionAndStart()
        } else {
            stopService(Intent(this, SpeedMonitorService::class.java))
        }
    }

    private fun checkPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startSpeedService()
        }
    }

    private fun startSpeedService() {
        if (!Prefs.isMonitoringEnabled(this)) return
        ContextCompat.startForegroundService(
            this,
            Intent(this, SpeedMonitorService::class.java)
        )
    }
}
