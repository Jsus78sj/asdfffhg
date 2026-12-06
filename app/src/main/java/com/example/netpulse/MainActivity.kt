package com.example.netpulse

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.netpulse.ui.screens.NetPulseApp
import com.example.netpulse.ui.theme.NetPulseTheme
import com.example.netpulse.widget.NetPulseWidgetUpdater
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private lateinit var billing: PremiumBilling
    private var isPremium by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            SpeedMonitorService.start(this)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        isPremium = AppSettings.isPremium(this)
        scheduleUsageCleanup()

        billing = PremiumBilling(this) { owned ->
            AppSettings.setPremiumCached(this, owned)
            isPremium = AppSettings.isPremium(this)
            NetPulseWidgetUpdater.requestUpdate(this)
        }

        val usageRepository = UsageRepository(applicationContext)

        setContent {
            var darkTheme by remember { mutableStateOf(AppSettings.isDarkTheme(this)) }
            var dynamicColor by remember { mutableStateOf(AppSettings.isDynamicColor(this)) }
            var splitNotifications by remember {
                mutableStateOf(AppSettings.isSplitNotifications(this))
            }

            NetPulseTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColor
            ) {
                NetPulseApp(
                    repository = usageRepository,
                    isPremium = isPremium,
                    darkTheme = darkTheme,
                    dynamicColor = dynamicColor,
                    splitNotifications = splitNotifications,
                    onStartMonitoring = { startMonitoring() },
                    onStopMonitoring = { SpeedMonitorService.stop(this) },
                    onBuyPremium = { billing.launchPurchase(this) },
                    onDarkThemeChange = {
                        darkTheme = it
                        AppSettings.setDarkTheme(this, it)
                    },
                    onDynamicColorChange = {
                        dynamicColor = it
                        AppSettings.setDynamicColor(this, it)
                        NetPulseWidgetUpdater.requestUpdate(this)
                    },
                    onSplitNotificationsChange = {
                        splitNotifications = it
                        AppSettings.setSplitNotifications(this, it)
                    },
                    onOpenBatterySettings = { openBatterySettings() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        billing.connect()
    }

    override fun onResume() {
        super.onResume()
        billing.refreshPurchases()
    }

    override fun onDestroy() {
        billing.close()
        super.onDestroy()
    }

    private fun startMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        SpeedMonitorService.start(this)
    }

    private fun scheduleUsageCleanup() {
        val request = PeriodicWorkRequestBuilder<UsageCleanupWorker>(
            1,
            TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "netpulse_usage_cleanup",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun openBatterySettings() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
