# AGENTS.md: NetPulse

## Overview
Offline-capable Android internet speed monitor and 30-day usage tracker in Kotlin + Jetpack Compose + Material 3 + Room + Play Billing 7.x.

## Commands
- Unit tests: `./gradlew testDebugUnitTest --console=plain -q`
- Lint: `./gradlew lintDebug --console=plain -q`
- Debug APK: `./gradlew assembleDebug --console=plain -q`

## Non-Negotiable Rules
- All colors live exclusively in `ui/theme/Color.kt`; never hardcode `Color(0x...)` in composables.
- All user-facing strings live in `res/values/strings.xml` and `res/values-ar/strings.xml`.
- Keep all interactive targets `>= 48dp` and preserve RTL logical spacing.
