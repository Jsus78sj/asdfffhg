# TASKS: NetPulse Redesign

- [x] T1 Add Phone-First GitHub Actions CI (`.github/workflows/android-ci.yml`) and `lifecycle-runtime-compose` + `ui-tooling-preview` + JUnit dependencies
- [x] T2 Build Phase 1 Theme Token Layer (`ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Theme.kt`)
- [x] T3 Add live `SpeedMonitorState` bridge and pure Kotlin `Formatters.kt` + unit tests (`FormattersTest.kt`)
- [x] T4 Build token-driven components (`UsageChart.kt`, `StatusPreviewCard.kt`, `StateViews.kt`) with Loading/Empty/Error states
- [x] T5 Implement 3-tab shell (`NetPulseApp.kt`, `LivePulseScreen.kt`, `UsageHistoryScreen.kt`, `SettingsScreen.kt`)
- [x] T6 Extract all strings to `values/strings.xml` + `values-ar/strings.xml` and add adaptive + monochrome launcher icons
- [x] T7 Run V0 static hygiene & UI Quality Gate verification (0 hardcoded colors, 100% resource parity)
- [ ] T8 Push to GitHub to run V1–V3 CI gates (`testDebugUnitTest`, `lintDebug`, `assembleDebug`)
