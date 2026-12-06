# NetPulse (v1.2.2 — Redesigned UI + Glance Widget + Play Billing 8.x + R8 Release Ready)

تطبيق أندرويد لمراقبة سرعة الإنترنت الحية واستهلاك البيانات لآخر 30 يوماً بـ Jetpack Compose وMaterial 3 وويدجت Jetpack Glance ومكتبة Google Play Billing 8.x، ومجهّز بتقليص R8 للموارد والكود لنسخ Release.

## البناء والتحقق السريع من الهاتف (GitHub Actions CI)
1. ارفع محتويات هذا المجلد إلى مستودع GitHub.
2. افتح تبويب **Actions** وسيعمل `Android CI (NetPulse)` تلقائياً لتشغيل:
   - اختبارات الوحدة (`testDebugUnitTest`)
   - فحص `lintDebug`
   - بناء `assembleDebug` (يُرفع في Artifact: `netpulse-debug-apk`)
   - التحقق من تقليص R8 عبر `assembleRelease` (يُرفع `mapping.txt` و`configuration.txt` و`usage.txt` في Artifact: `netpulse-r8-reports`)
