package com.example.netpulse.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.netpulse.AppSettings
import com.example.netpulse.MainActivity
import com.example.netpulse.R
import com.example.netpulse.SpeedMonitorState
import com.example.netpulse.UsageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Responsive Material 3 Jetpack Glance Home Screen Widget for NetPulse.
 *
 * Implements three canonical widget layouts across SizeMode.Responsive breakpoints:
 * - Compact (2x2): Single KPI metric + status badge + primary Start/Stop button.
 * - Wide (4x2): Dual-Metric Telemetry Card (Download + Upload tiles) + control button.
 * - Expanded (4x3+): Full telemetry header (status + refresh + toggle), dual speed tiles,
 *   and Today's Usage summary footer.
 */
class NetPulseWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, WIDE_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val todayUsage = try {
                UsageRepository(context.applicationContext).getTodayUsage()
            } catch (_: Exception) {
                null
            }
            buildWidgetSnapshot(
                live = SpeedMonitorState.snapshot.value,
                monitoringPrefEnabled = AppSettings.isMonitoringEnabled(context),
                todayUsage = todayUsage,
                useDynamicColor = AppSettings.isDynamicColor(context)
            )
        }

        provideContent {
            NetPulseWidgetTheme(useDynamicColor = snapshot.useDynamicColor) {
                NetPulseWidgetRoot(snapshot = snapshot)
            }
        }
    }

    companion object {
        private val COMPACT_SIZE = DpSize(120.dp, 120.dp)
        private val WIDE_SIZE = DpSize(250.dp, 110.dp)
        private val EXPANDED_SIZE = DpSize(250.dp, 200.dp)
    }
}

@Composable
private fun NetPulseWidgetRoot(snapshot: NetPulseWidgetSnapshot) {
    val size = LocalSize.current
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(12.dp)
    ) {
        when {
            size.width < 220.dp -> CompactKpiLayout(snapshot = snapshot)
            size.height < 180.dp -> WideTelemetryLayout(snapshot = snapshot)
            else -> ExpandedTelemetryLayout(snapshot = snapshot)
        }
    }
}

@Composable
private fun CompactKpiLayout(snapshot: NetPulseWidgetSnapshot) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            StatusBadge(status = snapshot.status, compact = true)
        }

        Spacer(modifier = GlanceModifier.defaultWeight())

        val primaryValue = if (snapshot.status == WidgetStatus.ACTIVE) {
            snapshot.downloadSpeedText
        } else if (snapshot.hasTodayUsage) {
            snapshot.todayTotalText
        } else {
            context.getString(R.string.widget_idle_hint)
        }

        val primaryLabel = if (snapshot.status == WidgetStatus.ACTIVE) {
            context.getString(R.string.label_download)
        } else {
            context.getString(R.string.today_snapshot_title)
        }

        Text(
            text = primaryLabel,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 11.sp
            ),
            maxLines = 1
        )
        Text(
            text = primaryValue,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        ToggleControlPill(
            isMonitoring = snapshot.status != WidgetStatus.STOPPED,
            fullWidth = true
        )
    }
}

@Composable
private fun WideTelemetryLayout(snapshot: NetPulseWidgetSnapshot) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier.fillMaxSize()
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            StatusBadge(status = snapshot.status, compact = false)
            Spacer(modifier = GlanceModifier.defaultWeight())
            ToggleControlPill(
                isMonitoring = snapshot.status != WidgetStatus.STOPPED,
                fullWidth = false
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricTile(
                iconRes = R.drawable.ic_arrow_down,
                label = context.getString(R.string.label_download),
                value = snapshot.downloadSpeedText,
                accentColor = GlanceTheme.colors.primary,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            MetricTile(
                iconRes = R.drawable.ic_arrow_up,
                label = context.getString(R.string.label_upload),
                value = snapshot.uploadSpeedText,
                accentColor = GlanceTheme.colors.tertiary,
                modifier = GlanceModifier.defaultWeight()
            )
        }
    }
}

@Composable
private fun ExpandedTelemetryLayout(snapshot: NetPulseWidgetSnapshot) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Header Row: Title + Status Pill + Refresh + Toggle
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                StatusBadge(status = snapshot.status, compact = false)
            }

            Box(
                modifier = GlanceModifier
                    .size(48.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .cornerRadius(12.dp)
                    .clickable(actionRunCallback<RefreshWidgetAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_refresh),
                    contentDescription = context.getString(R.string.widget_action_refresh),
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.onSecondaryContainer),
                    modifier = GlanceModifier.size(18.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            ToggleControlPill(
                isMonitoring = snapshot.status != WidgetStatus.STOPPED,
                fullWidth = false
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Middle Dual-Metric Telemetry Tiles
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricTile(
                iconRes = R.drawable.ic_arrow_down,
                label = context.getString(R.string.label_download),
                value = snapshot.downloadSpeedText,
                accentColor = GlanceTheme.colors.primary,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            MetricTile(
                iconRes = R.drawable.ic_arrow_up,
                label = context.getString(R.string.label_upload),
                value = snapshot.uploadSpeedText,
                accentColor = GlanceTheme.colors.tertiary,
                modifier = GlanceModifier.defaultWeight()
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Footer: Today's Usage Summary
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(GlanceTheme.colors.surfaceVariant)
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.label_today),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            if (snapshot.hasTodayUsage) {
                Text(
                    text = "↓ ${snapshot.todayDownloadText}",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.width(10.dp))
                Text(
                    text = "↑ ${snapshot.todayUploadText}",
                    style = TextStyle(
                        color = GlanceTheme.colors.tertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            } else {
                Text(
                    text = context.getString(R.string.widget_empty_today),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    iconRes: Int,
    label: String,
    value: String,
    accentColor: ColorProvider,
    modifier: ModifierAlias = GlanceModifier
) {
    Column(
        modifier = modifier
            .background(GlanceTheme.colors.surfaceVariant)
            .cornerRadius(14.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                provider = ImageProvider(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(accentColor),
                modifier = GlanceModifier.size(14.dp)
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = value,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

private typealias ModifierAlias = GlanceModifier

@Composable
private fun StatusBadge(
    status: WidgetStatus,
    compact: Boolean
) {
    val context = LocalContext.current
    val bgColor = when (status) {
        WidgetStatus.ACTIVE -> GlanceTheme.colors.primaryContainer
        WidgetStatus.OFFLINE -> GlanceTheme.colors.errorContainer
        WidgetStatus.STOPPED -> GlanceTheme.colors.secondaryContainer
    }
    val fgColor = when (status) {
        WidgetStatus.ACTIVE -> GlanceTheme.colors.onPrimaryContainer
        WidgetStatus.OFFLINE -> GlanceTheme.colors.onErrorContainer
        WidgetStatus.STOPPED -> GlanceTheme.colors.onSecondaryContainer
    }
    val text = when (status) {
        WidgetStatus.ACTIVE -> context.getString(
            if (compact) R.string.widget_status_live_short else R.string.status_active
        )
        WidgetStatus.OFFLINE -> context.getString(R.string.status_offline)
        WidgetStatus.STOPPED -> context.getString(
            if (compact) R.string.widget_status_off_short else R.string.status_stopped
        )
    }

    Box(
        modifier = GlanceModifier
            .background(bgColor)
            .cornerRadius(99.dp)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                color = fgColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ToggleControlPill(
    isMonitoring: Boolean,
    fullWidth: Boolean
) {
    val context = LocalContext.current
    val bgColor = if (isMonitoring) {
        GlanceTheme.colors.secondaryContainer
    } else {
        GlanceTheme.colors.primary
    }
    val fgColor = if (isMonitoring) {
        GlanceTheme.colors.onSecondaryContainer
    } else {
        GlanceTheme.colors.onPrimary
    }
    val label = context.getString(
        if (isMonitoring) R.string.notif_action_stop else R.string.widget_action_start
    )

    val baseModifier = if (fullWidth) {
        GlanceModifier.fillMaxWidth().height(48.dp)
    } else {
        GlanceModifier.height(48.dp)
    }

    Row(
        modifier = baseModifier
            .background(bgColor)
            .cornerRadius(if (isMonitoring) 12.dp else 24.dp)
            .clickable(actionRunCallback<ToggleMonitoringAction>())
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_power),
            contentDescription = label,
            colorFilter = ColorFilter.tint(fgColor),
            modifier = GlanceModifier.size(16.dp)
        )
        Spacer(modifier = GlanceModifier.width(6.dp))
        Text(
            text = label,
            style = TextStyle(
                color = fgColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}
