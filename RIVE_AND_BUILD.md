# Sentinel Protocol — Rive Animations + APK Build

This release adds **Rive** (https://rive.app) interactive vector animations to
the connection orb across all three front-ends, and packages the full APK build
pipeline.

---

## 1. What Rive was added to

| Platform        | Integration                                           | File |
|-----------------|-------------------------------------------------------|------|
| **Android**     | `app.rive:rive-android:9.6.5` + Compose wrapper       | `ui/components/RiveShieldView.kt` |
| **Expo / RN**   | `rive-react-native` + component wrapper                | `src/components/RiveShield.js` |
| **Unreal 5**    | Rive Unreal plugin + UMG widget                        | `UI/SentinelRiveShield.*` |

All three drive the **same** State Machine contract, so one `.riv` file works
everywhere:

```
State Machine:  ShieldMachine
  Boolean  isConnected     VPN tunnel up
  Boolean  isConnecting    handshake in progress
  Number   riskLevel       0..100  (blends orb colour green→amber→red)
  Trigger  pulse           fire on each blocked tracker
```

Every wrapper has a **graceful fallback**: if the Rive runtime or the `.riv`
asset is missing, an animated native orb renders instead, so nothing breaks.

---

## 2. Create the `.riv` file (one file, all platforms)

1. Open the free editor at **https://rive.app**
2. Create an artboard with the shield orb
3. Add a State Machine named **`ShieldMachine`** with the 4 inputs above
4. Suggested states:
   - `Idle` — violet `#7C4DFF`, slow rotation
   - `Connecting` — amber pulse
   - `Connected` — green `#00E676` breathing glow
   - `Pulse` — one-shot ripple, triggered by `pulse`
   - Bind `riskLevel` to a colour blend
5. **Export → Export for runtime → `sentinel_shield.riv`**
6. Drop the file in each project:
   - Android: `app/src/main/res/raw/sentinel_shield.riv`
   - Expo:   `assets/rive/sentinel_shield.riv`
   - UE5:    `Content/Rive/sentinel_shield.riv`

---

## 3. Build the Android APK

> The Android SDK, Gradle, and Maven Central are all blocked in the environment
> where this project was generated, so the APK must be compiled on your machine.
> The scripts below do everything automatically.

### macOS / Linux
```bash
cd sentinel_android
chmod +x BUILD.sh
./BUILD.sh
```

### Windows
```
cd sentinel_android
BUILD.bat
```

The script will:
1. Download the Android command-line tools
2. Accept SDK licenses, install `platform-tools`, `platforms;android-35`, `build-tools;35.0.0`
3. Download Gradle 8.9 via the wrapper
4. Pull all dependencies **including `rive-android` from Maven Central**
5. Produce: `app/build/outputs/apk/debug/app-debug.apk`

### Android Studio (simplest)
File → Open → select `sentinel_android/` → wait for Gradle sync →
**Build → Build APK(s)**.

### Install
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 4. Build the Expo app (with Rive)

`rive-react-native` is a native module, so it needs a **dev/EAS build** (not Expo Go):

```bash
cd sentinel_expo
npm install
npx expo prebuild
npx expo run:android      # builds + installs a dev APK with Rive
# or
eas build --platform android
```

Running in plain Expo Go still works — the JS fallback orb is used.

---

## 5. UE5 (with Rive)

```bash
cd SentinelProtocol_UE5
git clone https://github.com/rive-app/rive-unreal Plugins/Rive
# open SentinelProtocol.uproject, let it compile, press Play
```

See `SentinelProtocol_UE5/README.md` and `Content/Rive/README_RIVE.md` for the
full widget-wiring guide.

---

## Verify Rive is active

- **Android**: Logcat shows `Rive runtime initialised`. If the `.riv` is missing
  you'll see `Rive init skipped` / the fallback orb.
- **Expo**: the orb plays the vector animation in a dev build; Expo Go shows the
  fallback.
- **UE5**: the `WBP_RiveShield` widget plays `sentinel_shield`; absent plugin →
  use `WBP_Shield` (C++ procedural orb).
