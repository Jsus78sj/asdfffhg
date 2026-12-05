package com.yourstudio.netpulse.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.TrafficStats
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.yourstudio.netpulse.data.DailyUsage
import com.yourstudio.netpulse.data.NetPulseDatabase
import com.yourstudio.netpulse.data.SpeedState
import com.yourstudio.netpulse.data.UsageRepository
import com.yourstudio.netpulse.receiver.ScreenStateReceiver
import com.yourstudio.netpulse.util.Formatter
import com.yourstudio.netpulse.util.SpeedIconRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * التغييرات عن المرحلة 6:
 *  - الاستهلاك صار يُجمَع بالفروقات (delta) بدل baseline، فيتحمّل تصفير العدّادات.
 *  - في وضع الاستعداد: نقطة حفظ كل 30 ثانية تُحدّث الاستهلاك فعليًا (لا ضياع لاستهلاك الليل).
 *  - عبور منتصف الليل: يُضاف الاستهلاك لليوم القديم أولًا ثم يُحفظ ثم يبدأ اليوم الجديد.
 *  - لا حفظ في قاعدة البيانات قبل اكتمال تحميل سجل اليوم (يمنع الكتابة بأصفار).
 *  - الواي فاي يُحسب حتى لو عدّاد الجوال غير مدعوم (تابلت بدون شريحة).
 */
class SpeedMonitorService : LifecycleService() {

    /** قراءة واحدة متسقة لكل العدّادات. */
    private class Snapshot(
        val totalRx: Long,
        val totalTx: Long,
        val mobileRx: Long,
        val mobileTx: Long,
        val time: Long
    )

    private lateinit var repository: UsageRepository
    private val screenReceiver = ScreenStateReceiver()
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private var last: Snapshot? = null
    private var currentDate = ""
    private var loaded = false
    private var saveTick = 0

    private var todayMobileRx = 0L
    private var todayMobileTx = 0L
    private var todayWifiRx = 0L
    private var todayWifiTx = 0L

    companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "speed_monitor_channel"

        private const val SAVE_EVERY_TICKS = 30
        private const val STANDBY_INTERVAL_MS = 30_000L
        private val UNSUPPORTED = TrafficStats.UNSUPPORTED.toLong()

        private val screenOn = MutableStateFlow(true)
        fun onScreenOff() { screenOn.value = false }
        fun onScreenOn() { screenOn.value = true }
    }

    // ══════════════════════════════════════════════
    override fun onCreate() {
        super.onCreate()

        repository = UsageRepository(NetPulseDatabase.getInstance(this).dailyUsageDao())

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(screenReceiver, filter)
        }

        screenOn.value = (getSystemService(POWER_SERVICE) as PowerManager).isInteractive

        createChannelIfNeeded()
        SpeedState.setRunning(true)

        ServiceCompat.startForeground(
            this, NOTIFICATION_ID,
            buildNotification(0L, 0L),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )

        lifecycleScope.launch {
            loadToday()
            loaded = true
            last = readSnapshot()   // أول قراءة بعد التحميل، والفروقات تبدأ منها

            while (isActive) {
                if (screenOn.value) {
                    activeTick()
                    delay(1000)
                } else {
                    runStandby()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    override fun onDestroy() {
        try { unregisterReceiver(screenReceiver) } catch (_: IllegalArgumentException) {}
        SpeedState.setRunning(false)

        // لا نحفظ إلا إذا اكتمل تحميل سجل اليوم، وإلا نكتب أصفارًا فوق البيانات
        if (loaded) {
            readSnapshot()?.let { accumulate(it) }
            val usage = currentUsage()
            runBlocking(Dispatchers.IO) { repository.save(usage) }
        }
        super.onDestroy()
    }

    // ══════════════════════════════════════════════
    // الحلقة النشطة (الشاشة تعمل)
    private suspend fun activeTick() {
        val snap = readSnapshot() ?: return
        val (down, up) = accumulate(snap)
        rolloverIfNeeded()

        SpeedState.update(
            down, up,
            todayMobileRx + todayMobileTx,
            todayWifiRx + todayWifiTx
        )

        if (++saveTick >= SAVE_EVERY_TICKS) {
            saveTick = 0
            saveToDb()
        }

        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(down, up))
    }

    // ══════════════════════════════════════════════
    // وضع الاستعداد (الشاشة مطفأة): لا إشعار سرعة، لكن الاستهلاك يُحدَّث ويُحفظ كل 30 ثانية
    private suspend fun runStandby() {
        showStandbyNotification()
        SpeedState.update(0L, 0L, todayMobileRx + todayMobileTx, todayWifiRx + todayWifiTx)

        while (isActive && !screenOn.value) {
            // ينتظر عودة الشاشة، أو ينتهي الوقت فيعمل نقطة حفظ (بدون تأخير في الاستجابة لتشغيل الشاشة)
            val woke = withTimeoutOrNull(STANDBY_INTERVAL_MS) { screenOn.first { it } }
            if (woke == null) {
                checkpoint()
                showStandbyNotification()
            }
        }

        // الشاشة عادت: أضف ما استُهلك أثناء الإطفاء (السرعة المحسوبة تُهمَل عمدًا)
        checkpoint()
    }

    private suspend fun checkpoint() {
        readSnapshot()?.let { accumulate(it) }
        rolloverIfNeeded()
        saveToDb()
    }

    // ══════════════════════════════════════════════
    // العدّادات

    private fun readSnapshot(): Snapshot? {
        val totalRx = TrafficStats.getTotalRxBytes()
        val totalTx = TrafficStats.getTotalTxBytes()
        if (totalRx == UNSUPPORTED || totalTx == UNSUPPORTED) return null

        val mobileRx = TrafficStats.getMobileRxBytes()
        val mobileTx = TrafficStats.getMobileTxBytes()
        return Snapshot(
            totalRx = totalRx,
            totalTx = totalTx,
            // عدّاد الجوال غير مدعوم → 0، فيذهب كل الإجمالي للواي فاي
            mobileRx = if (mobileRx == UNSUPPORTED) 0L else mobileRx,
            mobileTx = if (mobileTx == UNSUPPORTED) 0L else mobileTx,
            time = SystemClock.elapsedRealtime()
        )
    }

    /** الفرق بين قراءتين. لو العدّاد انخفض (تصفير) نعتبر القيمة الحالية هي الفرق. */
    private fun delta(cur: Long, prev: Long): Long = if (cur >= prev) cur - prev else cur

    /** يضيف الفروقات منذ آخر قراءة إلى أرقام اليوم، ويُرجع (سرعة التنزيل, سرعة الرفع) بالبايت/ث. */
    private fun accumulate(now: Snapshot): Pair<Long, Long> {
        val prev = last
        last = now
        if (prev == null) return 0L to 0L

        val dRx = delta(now.totalRx, prev.totalRx)
        val dTx = delta(now.totalTx, prev.totalTx)
        // الجوال جزء من الإجمالي دائمًا
        val dMRx = delta(now.mobileRx, prev.mobileRx).coerceAtMost(dRx)
        val dMTx = delta(now.mobileTx, prev.mobileTx).coerceAtMost(dTx)

        todayMobileRx += dMRx
        todayMobileTx += dMTx
        todayWifiRx += dRx - dMRx
        todayWifiTx += dTx - dMTx

        val seconds = (now.time - prev.time) / 1000.0
        if (seconds <= 0) return 0L to 0L
        return (dRx / seconds).toLong() to (dTx / seconds).toLong()
    }

    // ══════════════════════════════════════════════
    // قاعدة البيانات

    private suspend fun loadToday() {
        val saved = repository.getToday()
        currentDate = saved.date
        todayMobileRx = saved.mobileRxBytes
        todayMobileTx = saved.mobileTxBytes
        todayWifiRx = saved.wifiRxBytes
        todayWifiTx = saved.wifiTxBytes
    }

    private fun currentUsage() = DailyUsage(
        date = currentDate,
        mobileRxBytes = todayMobileRx,
        mobileTxBytes = todayMobileTx,
        wifiRxBytes = todayWifiRx,
        wifiTxBytes = todayWifiTx
    )

    private suspend fun saveToDb() {
        if (!loaded) return
        repository.save(currentUsage())
    }

    /** يُستدعى بعد accumulate: الاستهلاك الأخير يذهب لليوم القديم، ثم يبدأ اليوم الجديد. */
    private suspend fun rolloverIfNeeded() {
        val nowDate = dateFmt.format(Date())
        if (nowDate == currentDate) return
        saveToDb()      // اليوم القديم بأرقامه النهائية
        loadToday()     // سجل اليوم الجديد (غالبًا فارغ)
    }

    // ══════════════════════════════════════════════
    // الإشعارات

    private fun buildNotification(downBytes: Long, upBytes: Long): Notification {
        val icon = IconCompat.createWithBitmap(SpeedIconRenderer.render(downBytes))
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("↓ ${Formatter.speed(downBytes)}   ↑ ${Formatter.speed(upBytes)}")
            .setContentText(todaySummary())
            .setSmallIcon(icon)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun showStandbyNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("في وضع الاستعداد")
            .setContentText(todaySummary())
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    private fun todaySummary() =
        "اليوم: 📱 ${Formatter.bytes(todayMobileRx + todayMobileTx)}  •  " +
            "WiFi ${Formatter.bytes(todayWifiRx + todayWifiTx)}"

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                mgr.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, "مراقبة السرعة", NotificationManager.IMPORTANCE_LOW
                    ).apply { setShowBadge(false) }
                )
            }
        }
    }
}
