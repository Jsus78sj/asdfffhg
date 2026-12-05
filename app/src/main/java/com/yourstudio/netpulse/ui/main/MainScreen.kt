package com.yourstudio.netpulse.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourstudio.netpulse.data.SpeedState
import com.yourstudio.netpulse.util.Formatter

@Composable
fun MainScreen(
    monitoringEnabled: Boolean,
    onToggleMonitoring: (Boolean) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val downBps     by SpeedState.downBps.collectAsStateWithLifecycle()
    val upBps       by SpeedState.upBps.collectAsStateWithLifecycle()
    val todayMobile by SpeedState.todayMobile.collectAsStateWithLifecycle()
    val todayWifi   by SpeedState.todayWifi.collectAsStateWithLifecycle()
    val isRunning   by SpeedState.isRunning.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // الحالة + مفتاح التشغيل
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isRunning) "● جاري القياس" else "○ المراقبة متوقفة",
                style = MaterialTheme.typography.labelLarge,
                color = if (isRunning) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
            )
            Switch(checked = monitoringEnabled, onCheckedChange = onToggleMonitoring)
        }

        Spacer(Modifier.height(24.dp))

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                Modifier.padding(vertical = 28.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeedDisplay("↓ تنزيل", Formatter.speed(downBps))
                VerticalDivider(
                    Modifier.height(52.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
                )
                SpeedDisplay("↑ رفع", Formatter.speed(upBps))
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            UsageTile("📱 جوال اليوم", Formatter.bytes(todayMobile), Modifier.weight(1f))
            UsageTile("📶 واي فاي اليوم", Formatter.bytes(todayWifi), Modifier.weight(1f))
        }

        Spacer(Modifier.height(28.dp))

        OutlinedButton(
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) { Text("عرض آخر 30 يوم  →") }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onOpenSettings) { Text("⚙ تحسين البطارية") }
    }
}

@Composable
private fun SpeedDisplay(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun UsageTile(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
