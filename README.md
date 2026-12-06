# NetPulse (v1.1.0 — Redesigned UI)

تطبيق أندرويد لمراقبة سرعة الإنترنت الحية واستهلاك البيانات لآخر 30 يوماً بـ Jetpack Compose وMaterial 3.

## البناء السريع من الهاتف (GitHub Actions CI)
1. ارفع محتويات هذا المجلد إلى مستودع GitHub جديد أو حالي.
2. افتح تبويب **Actions** وسيبدأ سير العمل `Android CI (NetPulse)` تلقائياً (أو شغّله يدوياً من `Run workflow`).
3. بعد اكتمال الاختبارات وـ Lint والبناء، حمّل ملف الـ APK مباشرة من **Artifacts -> `netpulse-debug-apk`**.

## البناء المحلي (Android Studio)
1. افتح المجلد في Android Studio وانتظر مزامنة Gradle.
2. شغّل `./gradlew assembleDebug`.
