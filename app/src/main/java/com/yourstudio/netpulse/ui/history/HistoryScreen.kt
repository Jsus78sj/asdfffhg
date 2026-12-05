package com.yourstudio.netpulse.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourstudio.netpulse.data.DailyUsage
import com.yourstudio.netpulse.util.Formatter

private val ColorMobile   = Color(0xFFEF5350)
private val ColorWifi     = Color(0xFF29B6F6)
private val ColorSelected = Color(0xFFFFCA28)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val data by viewModel.data.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("آخر 30 يوم") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { inner ->
        if (data.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                Text("لا توجد بيانات بعد", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))
            PeriodSummary(data)
            Spacer(Modifier.height(20.dp))
            Text(
                "الاستهلاك اليومي (اضغط على أي شريط للتفاصيل)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            BarChart(data = data, modifier = Modifier.fillMaxWidth().height(220.dp))
            Spacer(Modifier.height(10.dp))
            ChartLegend()
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─────────────── بطاقات الملخص ───────────────

@Composable
private fun PeriodSummary(data: List<DailyUsage>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        UsageCard(
            emoji = "📱", label = "جوال (30 يوم)",
            value = Formatter.bytes(data.sumOf { it.totalMobile }),
            color = ColorMobile, modifier = Modifier.weight(1f)
        )
        UsageCard(
            emoji = "📶", label = "واي فاي (30 يوم)",
            value = Formatter.bytes(data.sumOf { it.totalWifi }),
            color = ColorWifi, modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun UsageCard(emoji: String, label: String, value: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$emoji $label", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

// ─────────────── الرسم البياني ───────────────

@Composable
private fun BarChart(data: List<DailyUsage>, modifier: Modifier = Modifier) {
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val textMeasurer = rememberTextMeasurer()
    val axisColor    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val labelColor   = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)

    Column {
        if (selectedIdx in data.indices) {
            DetailCard(item = data[selectedIdx], onDismiss = { selectedIdx = -1 })
            Spacer(Modifier.height(8.dp))
        }

        Canvas(
            modifier = modifier.pointerInput(data.size) {
                detectTapGestures { tap ->
                    val barW = size.width.toFloat() / data.size
                    val idx  = (tap.x / barW).toInt().coerceIn(0, data.size - 1)
                    selectedIdx = if (selectedIdx == idx) -1 else idx
                }
            }
        ) {
            val n = data.size
            if (n == 0) return@Canvas

            val labelH = 22.dp.toPx()
            val chartH = size.height - labelH
            val barW   = size.width / n
            val maxVal = data.maxOf { it.totalAll }.takeIf { it > 0 } ?: 1L

            for (pct in listOf(0.25f, 0.50f, 0.75f)) {
                val y = chartH * (1f - pct)
                drawLine(axisColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                val lbl = Formatter.bytes((maxVal * pct).toLong())
                val m   = textMeasurer.measure(lbl, TextStyle(fontSize = 8.sp, color = labelColor))
                drawText(m, topLeft = Offset(2f, y - m.size.height - 1f))
            }

            data.forEachIndexed { i, day ->
                val x    = i * barW
                val gap  = barW * 0.18f
                val bx   = x + gap / 2f
                val bw   = barW - gap
                val sel  = i == selectedIdx

                if (sel) {
                    drawRoundRect(
                        ColorSelected.copy(alpha = 0.22f),
                        topLeft = Offset(bx - 2f, 0f),
                        size = Size(bw + 4f, chartH),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }

                val mH = (day.totalMobile.toFloat() / maxVal * chartH).coerceAtLeast(0f)
                val wH = (day.totalWifi.toFloat()   / maxVal * chartH).coerceAtLeast(0f)

                if (wH > 1f) drawRoundRect(
                    if (sel) ColorWifi else ColorWifi.copy(alpha = 0.72f),
                    topLeft = Offset(bx, chartH - mH - wH),
                    size = Size(bw, wH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                if (mH > 1f) drawRoundRect(
                    if (sel) ColorMobile else ColorMobile.copy(alpha = 0.72f),
                    topLeft = Offset(bx, chartH - mH),
                    size = Size(bw, mH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                if (i % 5 == 0 || i == n - 1) {
                    val lbl = day.date.substring(5)   // MM-DD
                    val m   = textMeasurer.measure(lbl, TextStyle(fontSize = 8.5.sp, color = labelColor))
                    val lx  = (bx + bw / 2 - m.size.width / 2).coerceIn(0f, size.width - m.size.width)
                    drawText(m, topLeft = Offset(lx, chartH + 4.dp.toPx()))
                }
            }

            drawLine(
                axisColor.copy(alpha = 0.4f),
                Offset(0f, chartH), Offset(size.width, chartH),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Composable
private fun DetailCard(item: DailyUsage, onDismiss: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    item.date,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    MetricLabel("📱 جوال", Formatter.bytes(item.totalMobile), ColorMobile)
                    MetricLabel("📶 WiFi", Formatter.bytes(item.totalWifi), ColorWifi)
                    MetricLabel("∑ المجموع", Formatter.bytes(item.totalAll), MaterialTheme.colorScheme.primary)
                }
            }
            TextButton(onClick = onDismiss) { Text("✕") }
        }
    }
}

@Composable
private fun MetricLabel(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChartLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem(ColorMobile, "جوال")
        LegendItem(ColorWifi, "واي فاي")
    }
}

@Composable
private fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(50)))
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}
