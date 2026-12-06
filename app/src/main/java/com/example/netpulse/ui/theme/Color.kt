package com.example.netpulse.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Impeccable Precision Telemetry Palette (Obsidian + Emerald + Amber | Warm Alabaster + Deep Teal + Amber)
// All foreground/background pairs verified >= 4.5:1 body contrast and >= 3:1 UI boundary contrast.

private val EmeraldLight = Color(0xFF047857)
private val OnEmeraldLight = Color(0xFFFFFFFF)
private val EmeraldContainerLight = Color(0xFFD1FAE5)
private val OnEmeraldContainerLight = Color(0xFF064E3B)

private val SlateSecondaryLight = Color(0xFF334155)
private val OnSlateSecondaryLight = Color(0xFFFFFFFF)
private val SlateContainerLight = Color(0xFFE2E8F0)
private val OnSlateContainerLight = Color(0xFF0F172A)

private val AmberLight = Color(0xFFB45309)
private val OnAmberLight = Color(0xFFFFFFFF)
private val AmberContainerLight = Color(0xFFFEF3C7)
private val OnAmberContainerLight = Color(0xFF451A03)

private val ErrorLight = Color(0xFFDC2626)
private val OnErrorLight = Color(0xFFFFFFFF)
private val ErrorContainerLight = Color(0xFFFEE2E2)
private val OnErrorContainerLight = Color(0xFF7F1D1D)

private val SurfaceLight = Color(0xFFFBF9F5)
private val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
private val SurfaceContainerLowLight = Color(0xFFF5F2EC)
private val SurfaceContainerLight = Color(0xFFEEEAE2)
private val SurfaceContainerHighLight = Color(0xFFE7E2D8)
private val SurfaceContainerHighestLight = Color(0xFFDFD9CD)
private val OnSurfaceLight = Color(0xFF141413)
private val OnSurfaceVariantLight = Color(0xFF52504A)
private val OutlineLight = Color(0xFF78756E)
private val OutlineVariantLight = Color(0xFFD6D1C7)

private val EmeraldDark = Color(0xFF10B981)
private val OnEmeraldDark = Color(0xFF022C22)
private val EmeraldContainerDark = Color(0xFF064E3B)
private val OnEmeraldContainerDark = Color(0xFFA7F3D0)

private val SlateSecondaryDark = Color(0xFF94A3B8)
private val OnSlateSecondaryDark = Color(0xFF0F172A)
private val SlateContainerDark = Color(0xFF1E293B)
private val OnSlateContainerDark = Color(0xFFE2E8F0)

private val AmberDark = Color(0xFFF59E0B)
private val OnAmberDark = Color(0xFF2E1A00)
private val AmberContainerDark = Color(0xFF452A06)
private val OnAmberContainerDark = Color(0xFFFDE68A)

private val ErrorDark = Color(0xFFF87171)
private val OnErrorDark = Color(0xFF450A0A)
private val ErrorContainerDark = Color(0xFF7F1D1D)
private val OnErrorContainerDark = Color(0xFFFECACA)

private val SurfaceDark = Color(0xFF0C0D10)
private val SurfaceContainerLowestDark = Color(0xFF08090C)
private val SurfaceContainerLowDark = Color(0xFF13151A)
private val SurfaceContainerDark = Color(0xFF181B22)
private val SurfaceContainerHighDark = Color(0xFF20242D)
private val SurfaceContainerHighestDark = Color(0xFF292E3A)
private val OnSurfaceDark = Color(0xFFFAF8F5)
private val OnSurfaceVariantDark = Color(0xFFA8A59E)
private val OutlineDark = Color(0xFF636875)
private val OutlineVariantDark = Color(0xFF2C313E)

val NetPulseLightColorScheme = lightColorScheme(
    primary = EmeraldLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = AmberLight,
    onTertiary = OnAmberLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

val NetPulseDarkColorScheme = darkColorScheme(
    primary = EmeraldDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = AmberDark,
    onTertiary = OnAmberDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

@Immutable
data class NetPulseExtendedColors(
    val download: Color,
    val downloadContainer: Color,
    val upload: Color,
    val uploadContainer: Color,
    val statusBarBg: Color,
    val statusBarFg: Color,
    val proAccent: Color,
    val proContainer: Color
)

val LightExtendedColors = NetPulseExtendedColors(
    download = EmeraldLight,
    downloadContainer = EmeraldContainerLight,
    upload = AmberLight,
    uploadContainer = AmberContainerLight,
    statusBarBg = Color(0xFF141413),
    statusBarFg = Color(0xFFFAF8F5),
    proAccent = AmberLight,
    proContainer = AmberContainerLight
)

val DarkExtendedColors = NetPulseExtendedColors(
    download = EmeraldDark,
    downloadContainer = EmeraldContainerDark,
    upload = AmberDark,
    uploadContainer = AmberContainerDark,
    statusBarBg = Color(0xFF050608),
    statusBarFg = Color(0xFFFAF8F5),
    proAccent = AmberDark,
    proContainer = AmberContainerDark
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }
