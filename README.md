# XLauncher

An early Android launcher-style dashboard with a PS5-inspired, dark purple interface and your supplied intro video.

## Build an APK with GitHub Actions
1. Create a new GitHub repository and upload the contents of this folder.
2. Commit to the `main` branch.
3. Open **Actions** → **Build XLauncher APK**.
4. When the workflow finishes, open its run and download the **XLauncher-debug** artifact.
5. Extract the artifact to get `app-debug.apk`, then install it on an Android device.

You can also run `gradle :app:assembleDebug` locally with JDK 17 and Android SDK Platform 35 installed.

## Current scope
- Landscape, immersive full-screen launcher UI.
- Bundled MP4 intro/loading screen; tap to skip or wait for it to finish.
- PS5-inspired library cards and purple/black palette.
- Lists launchable installed apps from the Applications page.\n- Smooth fade/slide page transitions, staggered app-list reveals, animated card focus/selection, and a subtle pulsing X accent.

## VR note
This is a VR-friendly, landscape Android dashboard, not yet a full headset-native VR app. True 6DoF head tracking, controller input, and stereoscopic rendering require a target runtime/device SDK (for example, the headset platform SDK). The stereo preview toggle is currently a placeholder.

## Project details
- Package: `com.xlauncher`
- Version: `0.1.0`
- Min Android: 6.0 (API 23)
- Target/compile: Android 15 (API 35)
