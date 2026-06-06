# Sentinel Android — Build Guide

## Build the APK in 3 steps

### Prerequisites
- Java 17+ (check: `java -version`)  
- Internet connection (Gradle downloads ~500MB of dependencies on first build)

---

### macOS / Linux

```bash
# 1. Unzip the project
unzip Sentinel_Android_Complete.zip
cd sentinel_android

# 2. Run the one-command builder
chmod +x BUILD.sh
./BUILD.sh
```

The script automatically:
- Downloads the Android SDK Command Line Tools
- Accepts SDK licenses
- Installs `platform-tools`, `platforms;android-35`, `build-tools;35.0.0`
- Downloads Gradle 8.9 via the wrapper
- Builds the debug APK

Output: `app/build/outputs/apk/debug/app-debug.apk`

---

### Windows

```cmd
# Double-click BUILD.bat, or run in PowerShell:
.\BUILD.bat
```

---

### Android Studio (Recommended for development)

1. Open Android Studio → **File → Open** → select the `sentinel_android` folder
2. Android Studio auto-downloads the SDK and Gradle wrapper jar
3. Click the green **Run** button, or use **Build → Build Bundle(s)/APK(s) → Build APK(s)**

---

### Manual Gradle build (if you already have Android SDK)

```bash
cd sentinel_android

# Tell Gradle where your SDK is
echo "sdk.dir=$ANDROID_HOME" > local.properties

# Build debug APK
./gradlew assembleDebug

# APK location:
# app/build/outputs/apk/debug/app-debug.apk
```

---

## Install on your phone

```bash
# Enable USB debugging on your Android phone:
# Settings → About Phone → tap Build Number 7 times
# Settings → Developer Options → USB Debugging ON

# Connect via USB, then:
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or simply copy the APK file to your phone and tap it to install  
(requires "Install from unknown sources" enabled).

---

## Before you build: add your keys

Edit `app/build.gradle.kts` and replace the placeholder values:

```kotlin
buildConfigField("String", "STRIPE_PUBLISHABLE_KEY",
    "\"pk_test_YOUR_REAL_KEY_FROM_STRIPE_DASHBOARD\"")

buildConfigField("String", "API_BASE_URL",
    "\"https://YOUR_DEPLOYED_BACKEND_URL/prod\"")
```

Get your Stripe key from: https://dashboard.stripe.com/test/apikeys

The app runs in **demo mode** even without real keys — fake DNS data populates  
the dashboard immediately so you can see the full UI without a VPN running.

---

## Project structure

```
sentinel_android/
├── BUILD.sh                    ← macOS/Linux one-command builder
├── BUILD.bat                   ← Windows one-command builder
├── gradlew / gradlew.bat       ← Gradle wrapper
├── gradle/libs.versions.toml   ← All dependency versions
├── app/
│   ├── build.gradle.kts        ← App build config + keys
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml ← Permissions, services, receivers
│       ├── java/com/sentinel/
│       │   ├── SentinelApp.kt           ← Hilt app class
│       │   ├── MainActivity.kt          ← Nav host + Stripe launcher
│       │   ├── di/AppModule.kt          ← Hilt DI module
│       │   ├── data/
│       │   │   ├── db/                  ← Room DAO + Database
│       │   │   ├── model/               ← DomainEvent, DomainStats
│       │   │   └── repository/          ← SentinelRepository
│       │   ├── service/
│       │   │   ├── SentinelVpnService.kt ← Full VPN tun loop
│       │   │   ├── DnsPacketParser.kt   ← IPv4/UDP/DNS extraction
│       │   │   ├── AiScorer.kt          ← Risk scoring
│       │   │   └── BootReceiver.kt      ← Auto-restart on reboot
│       │   ├── sync/
│       │   │   └── CloudSyncWorker.kt   ← WorkManager S3 sync
│       │   ├── payment/
│       │   │   ├── B2BPaymentViewModel.kt
│       │   │   ├── model/B2BModels.kt   ← ABN, invoices, packages
│       │   │   └── service/B2BApiService.kt
│       │   ├── viewmodel/
│       │   │   └── SentinelViewModel.kt ← All StateFlow state
│       │   └── ui/
│       │       ├── theme/Theme.kt
│       │       └── screens/
│       │           ├── ConsentScreen.kt
│       │           ├── DashboardScreen.kt
│       │           ├── LedgerScreen.kt
│       │           └── B2BPaymentScreen.kt
│       └── res/                ← Icons, strings, themes, XML
```
