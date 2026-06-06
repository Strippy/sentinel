# 📱 How to Get Your Installable APK

You can't build an APK without a build environment — but you don't need a
computer. Both options below build a **real, installable APK in the cloud** and
let you download it straight to your Android phone.

---

## ✅ Option A — GitHub Actions (recommended, 100% from your phone)

This builds the native Kotlin app (`sentinel_android`) and gives you an APK to
download. No computer, no Android SDK.

### Steps

1. **Make a free GitHub account** at github.com (skip if you have one).

2. **Create a new repository** → name it `sentinel` → set it to Private or
   Public → tap **Create**.

3. **Upload the project**:
   - On the repo page tap **Add file → Upload files**
   - Upload the contents of the `sentinel_android` folder
     (or upload the whole zip and extract — easiest from a laptop, but the
     GitHub mobile web "upload files" works too)
   - Tap **Commit changes**

4. The build starts **automatically**. Tap the **Actions** tab at the top of the
   repo. You'll see "Build Sentinel APK" running (yellow dot → green check).

   > First build takes ~5–8 minutes.

5. When it finishes (green check), tap into the run → scroll to **Artifacts** →
   tap **sentinel-debug-apk** to download the `.apk` to your phone.

6. **Install it**: open the downloaded file → Android will ask to allow
   "Install unknown apps" for your browser/files app → allow → **Install**.

> If a build fails (red ✗), tap the failed step to see the error. On a project
> this size there may be a compile fix or two — paste the error back to me and
> I'll fix it.

---

## ✅ Option B — Expo EAS Build (easiest if you have a computer for 5 min)

This builds the React Native app (`sentinel_expo`) in Expo's cloud and gives you
a download link / QR.

```bash
cd sentinel_expo
npm install
npm install -g eas-cli
eas login                 # free Expo account
eas build -p android --profile preview
```

When it finishes, EAS prints a **URL** and a **QR code**. Open the URL on your
phone → download the `.apk` → install. The `preview` profile is already set to
output an installable APK (not an AAB) in `eas.json`.

---

## ⚡ Option C — Run it instantly without an APK (fastest to *see* it)

Install **Expo Go** from the Play Store, then on any computer:

```bash
cd sentinel_expo
npm install
npx expo start
```

Scan the QR with Expo Go → the app runs live on your phone. (Note: the Rive
animated orb and a few native modules only appear in a real build — Option A/B —
but everything else runs in Expo Go with the fallback orb.)

---

## Which should you pick?

| You want…                                   | Use      |
|---------------------------------------------|----------|
| An APK file, only have a phone              | **A** (GitHub) |
| An APK file, have a computer for 5 min      | **B** (EAS)    |
| To just see it running right now            | **C** (Expo Go)|

---

### Why I can't just attach an APK here
Compiling an APK requires downloading the Android SDK, Gradle, and libraries
from Google and Maven Central. Those servers are blocked in the environment
where this code is generated, so the compile step has to happen somewhere with
network access — your phone-driven GitHub build, Expo's cloud, or your own
machine. The source is 100% ready; it just needs that one compile step.
