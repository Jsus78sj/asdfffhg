plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.netpulse"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.netpulse"
        minSdk = 24
        targetSdk = 35
        versionCode = 5
        versionName = "1.2.2"

        // Strip unused library translations; ship only English and Arabic.
        // (androidResources.localeFilters needs AGP 8.8+; this project uses AGP 8.7.3.)
        resourceConfigurations += listOf("en", "ar")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.2")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    // Lint InvalidFragmentVersionForActivityResult: an old transitive Fragment is on the classpath; force a modern one.
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Jetpack Glance Home Screen Widget (Material 3) - # VERIFY against latest Maven release
    implementation("androidx.glance:glance-appwidget:1.1.1") // # VERIFY
    implementation("androidx.glance:glance-material3:1.1.1") // # VERIFY

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("androidx.work:work-runtime-ktx:2.9.1")
    // Upgraded to Google Play Billing Library 8.x (compileSdk 35, minSdk 24) - # VERIFY latest 8.x/9.x patch on Maven
    implementation("com.android.billingclient:billing-ktx:8.0.0") // # VERIFY

    testImplementation("junit:junit:4.13.2")
}
