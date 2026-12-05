# NetPulse — نبض النت

عدّاد سرعة الإنترنت في شريط الحالة مع تتبّع الاستهلاك اليومي (جوال / واي فاي) لآخر 30 يومًا.

A lightweight Android internet speed meter: live speed in the status bar, daily mobile/Wi-Fi usage, 30-day history.

## المزايا / Features

- سرعة التنزيل والرفع كل ثانية في الإشعار وشريط الحالة
- استهلاك اليوم، منفصلًا بين الجوال والواي فاي
- سجل آخر 30 يومًا برسم بياني (Canvas بدون مكتبات خارجية)
- يتوقف عن عرض السرعة عند إطفاء الشاشة مع استمرار حساب الاستهلاك
- تشغيل تلقائي بعد إعادة تشغيل الجهاز (يمكن إيقافه من التطبيق)
- بدون إذن إنترنت وبدون إعلانات

## البناء / Build

المتطلبات: Android Studio (أو JDK 17 + Gradle 8.13)، وAndroid SDK 36.

```bash
# Android Studio: File ▸ Open ▸ اختر المجلد، ثم Build ▸ Build APK(s)
# أو من الطرفية (بعد توليد الـ wrapper):
gradle wrapper --gradle-version 8.13
./gradlew assembleDebug
```

الـ APK الناتج: `app/build/outputs/apk/debug/`

## البنية / Structure

```
app/src/main/java/com/yourstudio/netpulse/
├── service/   SpeedMonitorService (Foreground Service)
├── data/      Room (DailyUsage, DAO, Database), SpeedState, Prefs
├── receiver/  BootReceiver, ScreenStateReceiver
├── worker/    PruneOldDataWorker (WorkManager)
├── ui/        main, history, settings, theme (Compose)
└── util/      Formatter, SpeedIconRenderer, NetworkStatsHelper
```

## قبل النشر / Before publishing

- غيّر `applicationId` والحزمة `com.yourstudio.netpulse` إلى اسمك (Refactor ▸ Rename).
- استبدل الأيقونة المؤقتة `drawable/ic_launcher.xml`.
- عدّل بريد التواصل في `PRIVACY.md`، واستضفها على رابط عام لـ Google Play.
- فعّل `isMinifyEnabled` في `app/build.gradle.kts` بعد الاختبار.
- لا ترفع أبدًا ملفات `*.jks` / `*.keystore` أو كلمات مرورها.

## الخصوصية / Privacy

انظر [PRIVACY.md](PRIVACY.md).

## الترخيص / License

[MIT](LICENSE)
