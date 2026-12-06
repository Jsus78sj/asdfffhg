package com.example.netpulse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.netpulse.DailyUsage
import com.example.netpulse.R
import com.example.netpulse.ui.format.formatBytes
import com.example.netpulse.ui.format.formatDisplayDate
import com.example.netpulse.ui.theme.extendedColors
import com.example.netpulse.ui.theme.spacing

/**
 * Token-driven, color-blind-safe interactive dual-series usage chart.
 * - Zero hardcoded colors (consumes MaterialTheme.extendedColors & colorScheme).
 * - Upload segment adds crisp horizontal tick accents so series are distinguishable without color alone.
 * - Tap any bar to inspect exact day date, download, and upload values.
 */
@Composable
fun UsageChart(
    items: List<DailyUsage>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val spacing = MaterialTheme.spacing
    val ext = MaterialTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    val todayLabel = stringResource(R.string.label_today)

    var selectedIndex by remember(items.size) {
        mutableIntStateOf(items.lastIndex.coerceAtLeast(0))
    }
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val selected = items[safeIndex]
    val chartA11y = stringResource(
        R.string.a11y_usage_chart,
        items.size,
        formatDisplayDate(selected.date, todayLabel),
        formatBytes(selected.receivedBytes),
        formatBytes(selected.transmittedBytes)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        // Selected Day Readout + Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = scheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDisplayDate(selected.date, todayLabel),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "↓ ${formatBytes(selected.receivedBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.download
                    )
                    Text(
                        text = "↑ ${formatBytes(selected.transmittedBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.upload
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(
                    color = ext.download,
                    label = stringResource(R.string.label_dl_short)
                )
                ChartLegendItem(
                    color = ext.upload,
                    label = stringResource(R.string.label_ul_short)
                )
            }
        }

        // Interactive Canvas Bars
        val downloadColor = ext.download
        val uploadColor = ext.upload
        val gridLineColor = scheme.outlineVariant
        val highlightStroke = scheme.onSurface
        val surfaceBg = scheme.surfaceContainer

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.chartHeight)
                .semantics { contentDescription = chartA11y }
                .pointerInput(items) {
                    detectTapGestures { offset ->
                        if (size.width > 0 && items.isNotEmpty()) {
                            val slot = size.width.toFloat() / items.size
                            val tapped = (offset.x / slot).toInt().coerceIn(0, items.lastIndex)
                            selectedIndex = tapped
                        }
                    }
                }
        ) {
            val maxUsage = items.maxOf {
                it.receivedBytes + it.transmittedBytes
            }.coerceAtLeast(1L).toFloat()

            // Subtle horizontal reference guides
            val guideSteps = 3
            for (step in 1..guideSteps) {
                val y = size.height * (step.toFloat() / (guideSteps + 1))
                drawLine(
                    color = gridLineColor.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            val slotWidth = size.width / items.size
            val barWidth = (slotWidth * 0.66f).coerceIn(4f, 44f)
            val corner = CornerRadius(x = (barWidth * 0.28f).coerceAtMost(10f), y = (barWidth * 0.28f).coerceAtMost(10f))
            val gapPx = 3f

            items.forEachIndexed { index, item ->
                val isSelected = index == safeIndex
                val alpha = if (isSelected) 1f else 0.72f
                val dl = item.receivedBytes.toFloat()
                val ul = item.transmittedBytes.toFloat()

                val dlHeight = ((dl / maxUsage) * (size.height - gapPx)).coerceAtLeast(if (dl > 0f) 4f else 0f)
                val ulHeight = ((ul / maxUsage) * (size.height - gapPx)).coerceAtLeast(if (ul > 0f) 4f else 0f)
                val left = index * slotWidth + (slotWidth - barWidth) / 2f

                if (dlHeight > 0f) {
                    drawRoundRect(
                        color = downloadColor.copy(alpha = alpha),
                        topLeft = Offset(x = left, y = size.height - dlHeight),
                        size = Size(width = barWidth, height = dlHeight),
                        cornerRadius = corner
                    )
                }

                if (ulHeight > 0f) {
                    val ulTop = (size.height - dlHeight - gapPx - ulHeight).coerceAtLeast(0f)
                    drawRoundRect(
                        color = uploadColor.copy(alpha = alpha),
                        topLeft = Offset(x = left, y = ulTop),
                        size = Size(width = barWidth, height = ulHeight),
                        cornerRadius = corner
                    )
                    // Pattern marker inside upload bar for color-blind accessibility
                    if (ulHeight >= 10f && barWidth >= 8f) {
                        val midY = ulTop + ulHeight / 2f
                        drawLine(
                            color = surfaceBg.copy(alpha = 0.7f),
                            start = Offset(left + 3f, midY),
                            end = Offset(left + barWidth - 3f, midY),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                if (isSelected) {
                    val totalTop = (size.height - dlHeight - (if (ulHeight > 0f) ulHeight + gapPx else 0f))
                        .coerceAtLeast(4f)
                    drawCircle(
                        color = highlightStroke,
                        radius = 3.5f,
                        center = Offset(x = left + barWidth / 2f, y = (totalTop - 6f).coerceAtLeast(4f))
                    )
                }
            }
        }

        // Axis range labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDisplayDate(items.first().date, todayLabel),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
            if (items.size > 2) {
                Text(
                    text = formatDisplayDate(items[items.size / 2].date, todayLabel),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                text = formatDisplayDate(items.last().date, todayLabel),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChartLegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    val spacing = MaterialTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xxs)
    ) {
        Box(
            modifier = Modifier
                .size(spacing.xs)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
