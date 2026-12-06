package com.example.netpulse

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.TrafficStats
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.netpulse.ui.format.formatSpeed
import com.example.netpulse.widget.NetPulseWidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Foreground service that samples download/upload speed via TrafficStats,
 * publishes persistent notification(s), persists daily totals in Room,
 * and streams live telemetry to SpeedMonitorState for the Compose UI.
 */
class SpeedMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var samplingJob: Job? = null
    private val usageRepository by lazy { UsageRepository(applicationContext) }

    @Volatile private var stopped = true
    @Volatile private var screenIsOn = true
    @Volatile private var currentNetwork: Network? = null
    @Volatile private var extraNotificationShown = false

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var connectivityManager: ConnectivityManager? = null
    private var screenReceiverRegistered = false

    private val isConnected: Boolean get() = currentNetwork != null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    screenIsOn = false
                    updateSampling()
                }
                Intent.ACTION_SCREEN_ON -> {
                    screenIsOn = true
                    updateSampling()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        ContextCompat.registerReceiver(
            this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
        )
        screenReceiverRegistered = true
        screenIsOn = getSystemService(PowerManager::class.java).isInteractive

        registerNetworkCallback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopped = true
            AppSettings.setMonitoringEnabled(this, false)
            SpeedMonitorState.updateStatus(isMonitoring = false, isConnected = isConnected)
            NetPulseWidgetUpdater.requestUpdate(this)
            stopSampling()
            val nm = notificationManager()
            nm.cancel(UPLOAD_NOTIFICATION_ID)
            nm.cancel(NOTIFICATION_ID)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        AppSettings.setMonitoringEnabled(this, true)
        startAsForeground()
        stopped = false
        SpeedMonitorState.updateStatus(isMonitoring = true, isConnected = isConnected)
        NetPulseWidgetUpdater.requestUpdate(this)
        updateSampling()
        return START_STICKY
    }

    private fun startAsForeground() {
        val notification =
            if (isConnected) combinedNotification(0.0, 0.0) else offlineNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun registerNetworkCallback() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        connectivityManager = cm
        currentNetwork = cm.activeNetwork

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                currentNetwork = network
                updateSampling()
            }

            override fun onLost(network: Network) {
                if (currentNetwork == network) {
                    currentNetwork = null
                    updateSampling()
                }
            }
        }
        networkCallback = callback

        try {
            cm.registerDefaultNetworkCallback(callback)
        } catch (_: RuntimeException) {
            networkCallback = null
        }
    }

    @Synchronized
    private fun updateSampling() {
        if (stopped) return

        if (!isConnected) {
            stopSampling()
            SpeedMonitorState.updateStatus(isMonitoring = true, isConnected = false)
            val nm = notificationManager()
            cancelExtraNotification(nm)
            nm.notify(NOTIFICATION_ID, offlineNotification())
            NetPulseWidgetUpdater.requestUpdate(this)
            return
        }
        SpeedMonitorState.updateStatus(isMonitoring = true, isConnected = true)
        if (!screenIsOn) {
            stopSampling()
            return
        }
        if (samplingJob?.isActive == true) return

        samplingJob = serviceScope.launch { sampleLoop() }
    }

    private fun stopSampling() {
        samplingJob?.cancel()
        samplingJob = null
    }

    private suspend fun sampleLoop() {
        var lastRx = TrafficStats.getTotalRxBytes()
        var lastTx = TrafficStats.getTotalTxBytes()
        var lastTime = SystemClock.elapsedRealtime()

        var pendingRx = 0L
        var pendingTx = 0L
        var pendingSamples = 0

        try {
            while (true) {
                delay(SAMPLE_INTERVAL_MS)

                val now = SystemClock.elapsedRealtime()
                val rx = TrafficStats.getTotalRxBytes()
                val tx = TrafficStats.getTotalTxBytes()

                if (lastRx >= 0 && lastTx >= 0 && rx >= lastRx && tx >= lastTx) {
                    val seconds = (now - lastTime).coerceAtLeast(1L) / 1000.0
                    val rxDelta = rx - lastRx
                    val txDelta = tx - lastTx

                    val dlBps = rxDelta / seconds
                    val ulBps = txDelta / seconds
                    SpeedMonitorState.updateSpeeds(dlBps, ulBps)
                    publishSpeeds(dlBps, ulBps)

                    pendingRx += rxDelta
                    pendingTx += txDelta
                    pendingSamples++
                    if (pendingSamples >= FLUSH_EVERY_SAMPLES) {
                        saveUsage(pendingRx, pendingTx)
                        NetPulseWidgetUpdater.updateNow(applicationContext)
                        pendingRx = 0L
                        pendingTx = 0L
                        pendingSamples = 0
                    }
                }

                lastRx = rx
                lastTx = tx
                lastTime = now
            }
        } finally {
            if (pendingRx > 0L || pendingTx > 0L) {
                withContext(NonCancellable) { saveUsage(pendingRx, pendingTx) }
            }
        }
    }

    private suspend fun saveUsage(receivedDelta: Long, transmittedDelta: Long) {
        try {
            usageRepository.addSample(receivedDelta, transmittedDelta)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Do not interrupt speed sampling if local DB flush fails transiently.
        }
    }

    private fun publishSpeeds(downloadBps: Double, uploadBps: Double) {
        if (stopped) return
        val nm = notificationManager()
        val split = AppSettings.isPremium(this) && AppSettings.isSplitNotifications(this)

        if (split) {
            nm.notify(
                NOTIFICATION_ID,
                buildNotification(
                    icon = SpeedNotificationIcon.single("↓", downloadBps),
                    title = getString(R.string.notif_title_download),
                    text = getString(R.string.notif_text_download, formatSpeed(downloadBps)),
                    withStopAction = true
                )
            )
            nm.notify(
                UPLOAD_NOTIFICATION_ID,
                buildNotification(
                    icon = SpeedNotificationIcon.single("↑", uploadBps),
                    title = getString(R.string.notif_title_upload),
                    text = getString(R.string.notif_text_upload, formatSpeed(uploadBps)),
                    withStopAction = false
                )
            )
            extraNotificationShown = true
        } else {
            cancelExtraNotification(nm)
            nm.notify(NOTIFICATION_ID, combinedNotification(downloadBps, uploadBps))
        }
    }

    private fun cancelExtraNotification(nm: NotificationManager) {
        if (extraNotificationShown) {
            nm.cancel(UPLOAD_NOTIFICATION_ID)
            extraNotificationShown = false
        }
    }

    private fun combinedNotification(downloadBps: Double, uploadBps: Double): Notification =
        buildNotification(
            icon = SpeedNotificationIcon.both(downloadBps, uploadBps),
            title = getString(R.string.app_name),
            text = getString(
                R.string.notif_text_combined,
                formatSpeed(downloadBps),
                formatSpeed(uploadBps)
            ),
            withStopAction = true
        )

    private fun offlineNotification(): Notification =
        buildNotification(
            icon = SpeedNotificationIcon.offline(),
            title = getString(R.string.app_name),
            text = getString(R.string.notif_text_offline),
            withStopAction = true
        )

    private fun buildNotification(
        icon: IconCompat,
        title: String,
        text: String,
        withStopAction: Boolean
    ): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            CONTENT_REQUEST_CODE,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)

        if (withStopAction) {
            val stopIntent = Intent(this, SpeedMonitorService::class.java)
                .setAction(ACTION_STOP)
            val stopPendingIntent = PendingIntent.getService(
                this,
                STOP_REQUEST_CODE,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, getString(R.string.notif_action_stop), stopPendingIntent)
        }

        return builder.build()
    }

    private fun notificationManager(): NotificationManager =
        getSystemService(NotificationManager::class.java)

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
            }
            notificationManager().createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopped = true
        SpeedMonitorState.updateStatus(isMonitoring = false, isConnected = isConnected)
        NetPulseWidgetUpdater.requestUpdate(this)
        stopSampling()

        if (screenReceiverRegistered) {
            try {
                unregisterReceiver(screenReceiver)
            } catch (_: IllegalArgumentException) {
            }
            screenReceiverRegistered = false
        }

        networkCallback?.let { callback ->
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (_: IllegalArgumentException) {
            }
        }
        networkCallback = null

        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.netpulse.action.START"
        const val ACTION_STOP = "com.example.netpulse.action.STOP"

        private const val CHANNEL_ID = "speed_monitor"
        private const val NOTIFICATION_ID = 1001
        private const val UPLOAD_NOTIFICATION_ID = 1002
        private const val SAMPLE_INTERVAL_MS = 1_000L
        private const val FLUSH_EVERY_SAMPLES = 10
        private const val STOP_REQUEST_CODE = 10
        private const val CONTENT_REQUEST_CODE = 11

        fun start(context: Context) {
            val intent = Intent(context, SpeedMonitorService::class.java)
                .setAction(ACTION_START)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, SpeedMonitorService::class.java)
                    .setAction(ACTION_STOP)
            )
        }
    }
}
