package com.example.netpulse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.netpulse.R
import com.example.netpulse.ui.format.formatCompactSpeed
import com.example.netpulse.ui.theme.extendedColors
import com.example.netpulse.ui.theme.spacing

/**
 * Impeccable signature card: live miniature preview of how NetPulse renders
 * its combined or split status bar speed icon (mirroring SpeedNotificationIcon.kt).
 */
@Composable
fun StatusPreviewCard(
    isMonitoring: Boolean,
    isConnected: Boolean,
    splitNotifications: Boolean,
    isPremium: Boolean,
    downloadBps: Double,
    uploadBps: Double,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val ext = MaterialTheme.extendedColors
    val showSplit = isPremium && splitNotifications

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(spacing.hairline, MaterialTheme.colorScheme.outlineVariant)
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
                    .background(ext.proContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_bell),
                    contentDescription = null,
                    tint = ext.proAccent,
                    modifier = Modifier.size(spacing.iconMd)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.status_preview_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (showSplit) {
                        stringResource(R.string.status_preview_split)
                    } else {
                        stringResource(R.string.status_preview_combined)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = ext.statusBarBg
            ) {
                val badgeText = when {
                    !isMonitoring || !isConnected -> "--"
                    showSplit -> "↓${formatCompactSpeed(downloadBps)}  ↑${formatCompactSpeed(uploadBps)}"
                    else -> "↓${formatCompactSpeed(downloadBps)}\n↑${formatCompactSpeed(uploadBps)}"
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.statusBarFg,
                    modifier = Modifier.padding(
                        horizontal = spacing.xs,
                        vertical = spacing.xxs
                    )
                )
            }
        }
    }
}
