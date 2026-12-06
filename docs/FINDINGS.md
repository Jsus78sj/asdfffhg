# FINDINGS: NetPulse Redesign

## Key Fixes Applied From Static Audit
- Replaced hardcoded `Color(0xFF3F51B5)` in `UsageChart.kt` with `MaterialTheme.extendedColors.download` and `.upload`.
- Upgraded `collectAsState()` to `collectAsStateWithLifecycle()` in `NetPulseApp.kt`.
- Added `Loading`, `Empty`, and `Error + Retry` states to `UsageHistoryScreen.kt`.
- Raised all interactive rows (`AccessibleToggleRow`) to `>= 56dp` using full-row `Modifier.toggleable(role = Role.Switch)`.
- Added `gradle wrapper --gradle-version 8.9` fallback in `.github/workflows/android-ci.yml` because `gradle-wrapper.jar` is not committed in the base archive.
- Kept `android:icon="@drawable/ic_launcher"` with `drawable-anydpi-v26/ic_launcher.xml` adaptive/monochrome icon and `drawable/ic_launcher.xml` API 24-25 fallback so `lintDebug` passes cleanly without missing mipmap density files.
