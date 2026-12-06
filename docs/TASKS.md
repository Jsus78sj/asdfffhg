# TASKS: NetPulse Redesign

- [x] T1 Add Phone-First GitHub Actions CI (`.github/workflows/android-ci.yml`) and `lifecycle-runtime-compose` + `ui-tooling-preview` + JUnit dependencies
- [x] T2 Build Phase 1 Theme Token Layer (`ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Theme.kt`)
- [x] T3 Add live `SpeedMonitorState` bridge and pure Kotlin `Formatters.kt` + unit tests (`FormattersTest.kt`)
- [x] T4 Build token-driven components (`UsageChart.kt`, `StatusPreviewCard.kt`, `StateViews.kt`) with Loading/Empty/Error states
- [x] T5 Implement 3-tab shell (`NetPulseApp.kt`, `LivePulseScreen.kt`, `UsageHistoryScreen.kt`, `SettingsScreen.kt`)
- [x] T6 Extract all strings to `values/strings.xml` + `values-ar/strings.xml` and add adaptive + monochrome launcher icons
- [x] T7 Run V0 static hygiene & UI Quality Gate verification (0 hardcoded colors, 100% resource parity)
- [ ] T8 Push to GitHub to run V1–V3 CI gates (`testDebugUnitTest`, `lintDebug`, `assembleDebug`)

- [x] T9 Add Jetpack Glance dependencies (`glance-appwidget`, `glance-material3`) and bump to v1.2.0
- [x] T10 Implement responsive `NetPulseWidget` (2x2 / 4x2 / 4x3+), `GlanceTheme`, `ActionCallback`s, and battery-safe `NetPulseWidgetUpdater`
- [x] T11 Add `netpulse_widget_info.xml`, `widget_netpulse_preview.xml`, Manifest registration, R8 keep rules, EN/AR widget strings, and `WidgetSnapshotTest.kt`
- [ ] T12 Push v1.2.0 to GitHub Actions CI to verify `testDebugUnitTest`, `lintDebug`, and `assembleDebug`

- [x] T13 Upgrade Google Play Billing Library from `7.1.1` to `8.0.0` (`# VERIFY`), enable `enableAutoServiceReconnection()`, migrate `queryProductDetailsAsync` to `QueryProductDetailsResult`, and add `PremiumEntitlementPolicyTest.kt`
- [ ] T14 Push v1.2.1 to GitHub Actions CI to verify `testDebugUnitTest`, `lintDebug`, and `assembleDebug`

- [x] T15 Enable R8 shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`), add `localeFilters` (`en`, `ar`), tighten `app/proguard-rules.pro`, and archive `mapping.txt` in GitHub Actions CI
- [ ] T16 Push v1.2.2 to GitHub Actions CI to verify `assembleRelease` R8 shrinking and inspect `netpulse-r8-reports`
