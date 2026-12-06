# PRD: NetPulse (UI Redesign v1.1.0)

## Goal
Deliver a precision, slop-free live internet speed monitor and 30-day data usage tracker for Android users with full Arabic RTL and English LTR support.

## Assumptions
- Platform: Android (minSdk 24, targetSdk 35, compileSdk 35), Kotlin 2.0.21 + Jetpack Compose + Material 3.
- Localization / RTL: Arabic RTL (`values-ar`) and English LTR (`values`).
- Offline behavior: Local Room database (`daily_usage`), zero external backend required.
- Execution mode: Mode B (Phone-First CI via GitHub Actions `.github/workflows/android-ci.yml`).

## Core Features
1. Live download & upload speed telemetry inside the app and persistent status bar notification.
2. Interactive 30-day usage history chart (Download + Upload) with daily breakdown list.
3. One-time NetPulse Pro unlock via Google Play Billing (`netpulse_premium`) for Dark Theme and split status bar icons.
4. OEM battery optimization guidance shortcut (Xiaomi, Samsung, Huawei).
5. Material You Dynamic Color opt-in on Android 12+ (API 31+).

## Screens
| Screen | Purpose | Primary Action |
| :--- | :--- | :--- |
| Pulse (`LivePulseScreen`) | Live Download/Upload speed, status bar preview, today snapshot | Start / Stop Speed Monitor |
| History (`UsageHistoryScreen`) | 30-day KPI totals, interactive dual-series chart, daily list | Tap day bar / Retry / Start |
| Settings (`SettingsScreen`) | Pro upgrade, Dark Theme, Split Notifications, Dynamic Color, Battery | Upgrade / Toggle Preferences |

## v1.2.0 Addition: Home Screen Widget (Jetpack Glance)
- Responsive Material 3 home screen widget (`NetPulseWidget`) supporting Compact (2x2), Wide (4x2), and Expanded (4x3+) launcher layouts.
- One-tap Start/Stop monitoring and manual Refresh via Glance `ActionCallback`, plus tap-to-open `MainActivity`.
- Battery-safe refresh triggered on Start/Stop, connectivity changes, and 10-second Room flush while screen is on.
