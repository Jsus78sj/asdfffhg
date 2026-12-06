# ============================================================
# NetPulse R8 / ProGuard Rules (Full Mode Safe)
# ============================================================
# AndroidX Room, WorkManager, Jetpack Glance, and Google Play Billing 8.x
# bundle their own embedded consumer-rules.pro inside their AARs.
# Only app-owned reflective entry points are kept explicitly below.

# Preserve source file & line numbers for clean Play Console / retrace stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Jetpack Glance: preserve receiver and ActionCallback no-arg constructors
-keep class com.example.netpulse.widget.NetPulseWidgetReceiver {
    public <init>();
}
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# WorkManager: preserve CoroutineWorker constructor invoked via reflection
-keep class com.example.netpulse.UsageCleanupWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Room entity: preserve fields & constructor for schema stability
-keepclassmembers class com.example.netpulse.DailyUsage {
    <fields>;
    <init>(...);
}
