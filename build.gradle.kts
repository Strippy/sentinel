plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
}

android {
    namespace   = "com.sentinel"
    compileSdk  = 35

    defaultConfig {
        applicationId   = "com.sentinel"
        minSdk          = 26
        targetSdk       = 35
        versionCode     = 1
        versionName     = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // ── Replace these with your real keys ─────────────────────
        buildConfigField("String", "STRIPE_PUBLISHABLE_KEY",
            "\"pk_test_REPLACE_WITH_YOUR_STRIPE_PUBLISHABLE_KEY\"")
        buildConfigField("String", "API_BASE_URL",
            "\"https://YOUR_API_GATEWAY.execute-api.ap-southeast-2.amazonaws.com/prod\"")
        buildConfigField("String", "API_KEY",
            "\"your_internal_api_key_here\"")
        // ──────────────────────────────────────────────────────────

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf("room.schemaLocation" to "$projectDir/schemas")
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            buildConfigField("Boolean", "LOG_NETWORK", "true")
        }
        release {
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("Boolean", "LOG_NETWORK", "false")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
    buildFeatures {
        compose    = true
        buildConfig = true
    }
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.navigation.compose)

    // Room (SQLite ORM)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)

    // WorkManager + Hilt-Work
    implementation(libs.work.runtime)
    implementation(libs.hilt.work)
    kapt(libs.hilt.work.compiler)

    // Hilt (dependency injection)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    kapt(libs.hilt.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines)

    // Network (OkHttp + Moshi)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.moshi)

    // Security / Biometrics
    implementation(libs.security.crypto)
    implementation(libs.biometric)

    // Play Integrity
    implementation(libs.play.integrity)

    // Stripe — card tokenisation (PCI compliant PaymentSheet)
    implementation("com.stripe:stripe-android:20.48.0")

    // Rive — interactive vector animations for the shield orb
    implementation("app.rive:rive-android:9.6.5")
    implementation("androidx.startup:startup-runtime:1.1.1")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

kapt { correctErrorTypes = true }
