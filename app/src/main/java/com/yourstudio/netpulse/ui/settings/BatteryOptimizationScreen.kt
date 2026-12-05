package com.yourstudio.netpulse.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryOptimizationScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تحسين البطارية") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "لماذا قد تتوقف الخدمة؟",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "بعض الأجهزة توقف تطبيقات الخلفية تلقائيًا لتوفير البطارية، " +
                    "مما يوقف عدّاد السرعة. اتبع الخطوات المناسبة لجهازك:",
                style = MaterialTheme.typography.bodyMedium
            )

            DeviceInstructionCard(
                brand = "شاومي / Redmi / POCO",
                steps = listOf(
                    "الإعدادات ← التطبيقات ← إدارة التطبيقات",
                    "ابحث عن NetPulse ← استهلاك البطارية",
                    "اختر «بلا قيود»",
                    "الإعدادات ← البطارية ← التشغيل التلقائي للتطبيق",
                    "فعّل NetPulse يدويًا"
                )
            )

            DeviceInstructionCard(
                brand = "سامسونج",
                steps = listOf(
                    "الإعدادات ← تطبيقات ← NetPulse",
                    "البطارية ← اختر «غير مقيّد»"
                )
            )

            DeviceInstructionCard(
                brand = "هواوي / Honor",
                steps = listOf(
                    "الإعدادات ← البطارية ← إطلاق التطبيق",
                    "أوقف الوضع التلقائي لـ NetPulse",
                    "فعّل «تشغيل في الخلفية» و«تشغيل تلقائي»"
                )
            )

            HorizontalDivider()

            Text(
                "استثناء من توفير الطاقة (كل الأجهزة)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "يفتح الزر قائمة تحسين البطارية في النظام. اختر «كل التطبيقات» ثم NetPulse ثم «عدم التحسين».",
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                onClick = {
                    // بدون إذن خاص: يفتح القائمة فقط (آمن لسياسات Google Play)
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("فتح إعدادات توفير الطاقة")
            }

            Text(
                "ملاحظة: بعض أجهزة شاومي تُعيد تفعيل القيود بعد تحديث النظام. " +
                    "راجع الإعدادات بعد أي تحديث كبير.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun DeviceInstructionCard(brand: String, steps: List<String>) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                brand,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            steps.forEachIndexed { i, step ->
                Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
