# FINDINGS: NetPulse Redesign

## Key Fixes Applied From Static Audit
- Replaced hardcoded `Color(0xFF3F51B5)` in `UsageChart.kt` with `MaterialTheme.extendedColors.download` and `.upload`.
- Upgraded `collectAsState()` to `collectAsStateWithLifecycle()` in `NetPulseApp.kt`.
- Added `Loading`, `Empty`, and `Error + Retry` states to `UsageHistoryScreen.kt`.
- Raised all interactive rows (`AccessibleToggleRow`) to `>= 56dp` using full-row `Modifier.toggleable(role = Role.Switch)`.
- Added `gradle wrapper --gradle-version 8.9` fallback in `.github/workflows/android-ci.yml` because `gradle-wrapper.jar` is not committed in the base archive.
- Kept `android:icon="@drawable/ic_launcher"` with `drawable-anydpi-v26/ic_launcher.xml` adaptive/monochrome icon and `drawable/ic_launcher.xml` API 24-25 fallback so `lintDebug` passes cleanly without missing mipmap density files.

## Version Pins Needing Verification (v1.2.0)
- `androidx.glance:glance-appwidget:1.1.1` # VERIFY
- `androidx.glance:glance-material3:1.1.1` # VERIFY

## Glance Widget Engineering Notes
- Widget updates are intentionally throttled to state transitions (Start/Stop, offline/online) and the 10-second Room flush (which pauses automatically when the screen is off) to avoid 1-second RemoteViews battery drain.
- Kept strict package separation: zero `androidx.compose.ui.Modifier` or `androidx.compose.material3.Text` imports inside `widget/*.kt`.

## Play Billing Library Migration (v1.2.1: PBL 7.1.1 -> 8.0.0)
- `com.android.billingclient:billing-ktx:8.0.0` # VERIFY (check Maven for latest 8.x/9.x stable patch)
- Refactored `queryProductDetailsAsync` callback in `PremiumBilling.kt` from legacy `List<ProductDetails>` to PBL 8.x `QueryProductDetailsResult` (`queryProductDetailsResult.productDetailsList`).
- Enabled native automatic service reconnection via `.enableAutoServiceReconnection()` on `BillingClient.Builder`.
- Added `onResume()` purchase refresh in `MainActivity.kt` so purchases completed outside the activity (e.g. pending/slow payments) unlock Pro immediately upon returning to NetPulse.

## R8 & Release Optimization Audit (v1.2.2)
- Enabled `isMinifyEnabled = true` and `isShrinkResources = true` in `app/build.gradle.kts` using `proguard-android-optimize.txt` (R8 Full Mode active by default in AGP 8.7.3).
- Added `resourceConfigurations += listOf("en", "ar")` in `defaultConfig` (AGP 8.7.3 has no `androidResources.localeFilters`; that needs AGP 8.8+) to strip unused library translations.
- Tightened `app/proguard-rules.pro` with zero blanket `-keep class **` rules; kept only app-owned reflective entry points (`NetPulseWidgetReceiver`, `ActionCallback` implementations, `UsageCleanupWorker`, and `DailyUsage` members) plus `SourceFile,LineNumberTable` for `retrace`.
- Verified zero `Resources.getIdentifier()` calls across the codebase, confirming `isShrinkResources = true` is safe without `res/raw/keep.xml`.
- Updated `.github/workflows/android-ci.yml` to run `./gradlew assembleRelease` and archive `mapping.txt`, `configuration.txt`, and `usage.txt` under `netpulse-r8-reports`.
