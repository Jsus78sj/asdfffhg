package com.example.netpulse.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4/8dp spacing rhythm tokens exposed via MaterialTheme.spacing. */
@Immutable
data class NetPulseSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val minTouchTarget: Dp = 48.dp,
    val minRowHeight: Dp = 56.dp,
    val iconSm: Dp = 16.dp,
    val iconMd: Dp = 20.dp,
    val iconLg: Dp = 24.dp,
    val badgeBox: Dp = 38.dp,
    val chartHeight: Dp = 168.dp,
    val hairline: Dp = 1.dp
)

val LocalSpacing = staticCompositionLocalOf { NetPulseSpacing() }
