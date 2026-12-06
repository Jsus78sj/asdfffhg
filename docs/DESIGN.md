# DESIGN: NetPulse (Mixed Craft System)

## Style Direction
Precision Network Telemetry Instrument (Impeccable visual world + Material 3 Expressive tokens + Operate surface mode). Replaces the default M3 violet template with an Obsidian, Emerald, and Amber dark palette and a Warm Alabaster, Deep Emerald, and Amber light palette.

## Color Roles (WCAG AA Verified)
| Role | Light Hex | Dark Hex | Usage |
| :--- | :--- | :--- | :--- |
| primary / download | `#047857` | `#10B981` | Primary CTA, Download series, Live indicator |
| tertiary / upload / Pro | `#B45309` | `#F59E0B` | Upload series, Pro badge, Status preview accent |
| background / surface | `#FBF9F5` | `#0C0D10` | App canvas |
| surfaceContainer | `#EEEAE2` | `#181B22` | Primary cards |
| surfaceContainerHigh | `#E7E2D8` | `#20242D` | Inner telemetry tiles & chips |
| onSurface | `#141413` | `#FAF8F5` | Primary text (15+:1 contrast) |
| onSurfaceVariant | `#52504A` | `#A8A59E` | Secondary captions (>= 6.5:1 contrast) |
| outlineVariant | `#D6D1C7` | `#2C313E` | Hairline card borders & dividers |

## Typography, Shape & Spacing
- Tabular figures (`fontFeatureSettings = "tnum"`) enforced on all live speeds, byte counts, and labels.
- Multi-radius M3 Shapes: `extraSmall 6dp`, `small 10dp`, `medium 16dp`, `large 22dp`, `extraLarge 28dp`.
- 4/8dp spacing tokens exposed via `MaterialTheme.spacing`.
- Spring physics morphing corner radius (`28dp` <-> `14dp`) on the primary Start/Stop button.
- Touch targets strictly `>= 48dp` (`minRowHeight = 56dp` for toggle rows).
- RTL full mirroring via logical `start`/`end` alignment and `android:autoMirrored="true"` directional vectors.

## Home Screen Widget (Jetpack Glance Canonical Layouts)
- **Canonical Patterns:** Compact 2x2 Single KPI Card, Wide 4x2 Dual-Metric Telemetry Card, Expanded 4x3+ Telemetry + Today Footer.
- **Theming:** `GlanceTheme` with `ColorProviders(light = NetPulseLightColorScheme, dark = NetPulseDarkColorScheme)` and Android 12+ Material You opt-in synced to `AppSettings.isDynamicColor`.
- **Touch Targets & RTL:** Control pills and Refresh button strictly `48dp` height/size; logical `Alignment.Start` and `paddingStart` for clean Arabic RTL mirroring.
