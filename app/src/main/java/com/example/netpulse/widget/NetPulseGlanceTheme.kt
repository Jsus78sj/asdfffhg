package com.example.netpulse.widget

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders
import com.example.netpulse.ui.theme.NetPulseDarkColorScheme
import com.example.netpulse.ui.theme.NetPulseLightColorScheme

private val NetPulseGlanceColorProviders = ColorProviders(
    light = NetPulseLightColorScheme,
    dark = NetPulseDarkColorScheme
)

/**
 * Material 3 Glance theme wrapper.
 * Uses Android 12+ Material You dynamic color when enabled in AppSettings,
 * and falls back to NetPulse's verified Obsidian/Alabaster Material 3 palettes.
 */
@Composable
fun NetPulseWidgetTheme(
    useDynamicColor: Boolean,
    content: @Composable () -> Unit
) {
    if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GlanceTheme(content = content)
    } else {
        GlanceTheme(
            colors = NetPulseGlanceColorProviders,
            content = content
        )
    }
}
