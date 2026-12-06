package com.example.netpulse.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.netpulse.DailyUsage
import com.example.netpulse.LiveMonitorSnapshot
import com.example.netpulse.R
import com.example.netpulse.ui.components.StatusPreviewCard
import com.example.netpulse.ui.format.formatBytes
import com.example.netpulse.ui.format.splitSpeed
import com.example.netpulse.ui.theme.NetPulseTheme
import com.example.netpulse.ui.theme.extendedColors
import com.example.netpulse.ui.theme.spacing

@Composable
fun LivePulseScreen(
    snapshot: LiveMonitorSnapshot,
    todayUsage: DailyUsage?,
    isPremium: Boolean,
    splitNotifications: Boolean,
    onToggleMonitoring: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val ext = MaterialTheme.extendedColors

    val dlParts = splitSpeed(if (snapshot.isMonitoring && snapshot.isConnected) snapshot.downloadBps else 0.0)
    val ulParts = splitSpeed(if (snapshot.isMonitoring && snapshot.isConnected) snapshot.uploadBps else 0.0)

    // M3 Expressive spring morphing for the hero action button
    val buttonRadius by animateDpAsState(
        targetValue = if (snapshot.isMonitoring) 14.dp else 28.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "heroButtonRadius"
    )
    val buttonBg by animateColorAsState(
        targetValue = if (snapshot.isMonitoring) scheme.surfaceContainerHighest else scheme.primary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "heroButtonBg"
    )
    val buttonFg by animateColorAsState(
        targetValue = if (snapshot.isMonitoring) scheme.onSurface else scheme.onPrimary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "heroButtonFg"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        // Hero Live Telemetry Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = scheme.surfaceContainer,
            border = BorderStroke(spacing.hairline, scheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        isMonitoring = snapshot.isMonitoring,
                        isConnected = snapshot.isConnected
                    )
                    Text(
                        text = stringResource(R.string.live_sample_rate),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                // Asymmetric 1.25 : 1 Bento Telemetry Readout (Impeccable visual hierarchy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    SpeedReadoutTile(
                        title = stringResource(R.string.label_download),
                        number = dlParts.number,
                        unit = dlParts.unit,
                        accentColor = ext.download,
                        iconRes = R.drawable.ic_arrow_down,
                        isHero = true,
                        modifier = Modifier.weight(1.22f)
                    )
                    SpeedReadoutTile(
                        title = stringResource(R.string.label_upload),
                        number = ulParts.number,
                        unit = ulParts.unit,
                        accentColor = ext.upload,
                        iconRes = R.drawable.ic_arrow_up,
                        isHero = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onToggleMonitoring,
                    shape = RoundedCornerShape(buttonRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBg,
                        contentColor = buttonFg
                    ),
                    contentPadding = PaddingValues(vertical = spacing.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = spacing.minTouchTarget)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_power),
                        contentDescription = null,
                        modifier = Modifier.size(spacing.iconMd)
                    )
                    Spacer(modifier = Modifier.size(spacing.xs))
                    Text(
                        text = if (snapshot.isMonitoring) {
                            stringResource(R.string.action_stop_monitoring)
                        } else {
                            stringResource(R.string.action_start_monitoring)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Signature Status Bar Notification Preview
        StatusPreviewCard(
            isMonitoring = snapshot.isMonitoring,
            isConnected = snapshot.isConnected,
            splitNotifications = splitNotifications,
            isPremium = isPremium,
            downloadBps = snapshot.downloadBps,
            uploadBps = snapshot.uploadBps
        )

        // Today's Usage Snapshot
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainer,
            border = BorderStroke(spacing.hairline, scheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.today_snapshot_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    TodayMetricBox(
                        label = stringResource(R.string.today_download),
                        value = formatBytes(todayUsage?.receivedBytes ?: 0L),
                        valueColor = ext.download,
                        modifier = Modifier.weight(1f)
                    )
                    TodayMetricBox(
                        label = stringResource(R.string.today_upload),
                        value = formatBytes(todayUsage?.transmittedBytes ?: 0L),
                        valueColor = ext.upload,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Compact Background Reliability Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainerLow,
            border = BorderStroke(spacing.hairline, scheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(spacing.badgeBox)
                        .clip(MaterialTheme.shapes.small)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_battery_bolt),
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(spacing.iconMd)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                ) {
                    Text(
                        text = stringResource(R.string.battery_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.battery_card_short),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onOpenBatterySettings,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = spacing.sm, vertical = spacing.xs),
                    modifier = Modifier.heightIn(min = spacing.minTouchTarget)
                ) {
                    Text(
                        text = stringResource(R.string.action_open),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    isMonitoring: Boolean,
    isConnected: Boolean
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val pulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isMonitoring && isConnected) 0.35f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveDotAlpha"
    )

    val containerColor = when {
        !isMonitoring -> scheme.surfaceContainerHigh
        !isConnected -> scheme.errorContainer
        else -> scheme.primaryContainer
    }
    val contentColor = when {
        !isMonitoring -> scheme.onSurfaceVariant
        !isConnected -> scheme.onErrorContainer
        else -> scheme.onPrimaryContainer
    }
    val label = when {
        !isMonitoring -> stringResource(R.string.status_stopped)
        !isConnected -> stringResource(R.string.status_offline)
        else -> stringResource(R.string.status_active)
    }

    Surface(
        shape = CircleShape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.xs)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(contentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun SpeedReadoutTile(
    title: String,
    number: String,
    unit: String,
    accentColor: androidx.compose.ui.graphics.Color,
    iconRes: Int,
    isHero: Boolean,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = scheme.surfaceContainerHigh,
        border = BorderStroke(spacing.hairline, scheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xxs)
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(spacing.iconSm)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Text(
                text = number,
                style = if (isHero) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
                color = scheme.onSurface,
                maxLines = 1
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayMetricBox(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor
            )
        }
    }
}

@Preview(name = "Live Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Live Light", showBackground = true)
@Preview(name = "Live Large Font", fontScale = 1.5f, showBackground = true)
@Composable
private fun LivePulsePreview() {
    NetPulseTheme(darkTheme = true) {
        LivePulseScreen(
            snapshot = LiveMonitorSnapshot(
                isMonitoring = true,
                isConnected = true,
                downloadBps = 19_200_000.0,
                uploadBps = 3_400_000.0
            ),
            todayUsage = DailyUsage("2026-12-06", 2_890_000_000L, 640_000_000L),
            isPremium = true,
            splitNotifications = true,
            onToggleMonitoring = {},
            onOpenBatterySettings = {}
        )
    }
}
