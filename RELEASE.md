# TryOne — Standalone APK Release & Distribution Guide

TryOne is an independent, offline-first Android application prepared for direct APK download from the official TryOne website.

## Permanent Application Identity

- **Application ID / Package Name:** `com.tryone.app` (never change across future releases)
- **Namespace:** `com.example`
- **Current Version Name:** `1.0.0`
- **Current Version Code:** `1`
- **Minimum SDK:** `24` (Android 7.0+)
- **Target SDK / Compile SDK:** `37`

## Secure Release Signing Setup

Never commit keystores, passwords, or private signing credentials to source control.

1. Generate your permanent upload/release keystore once and back it up securely offline (losing this file prevents in-place updates for existing users):

```bash
keytool -genkeypair -v \
  -keystore /secure/path/tryone-release.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

2. Export signing credentials as environment variables in your build shell or CI environment (matching `app/build.gradle.kts` `signingConfigs.release`):

```bash
export KEYSTORE_PATH="/secure/path/tryone-release.jks"
export STORE_PASSWORD="<your-store-password>"
export KEY_PASSWORD="<your-key-password>"
```

## Build Standalone Signed Release APK

```bash
./gradlew :app:assembleRelease
```

### APK Output Locations

- **Release APK:** `app/build/outputs/apk/release/app-release.apk`
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk`

## Version Increment Process (In-Place Updates)

For every future release hosted on the TryOne website:

1. Keep `applicationId = "com.tryone.app"` unchanged.
2. Sign with the **exact same keystore** (`tryone-release.jks`, alias `upload`).
3. In `app/build.gradle.kts`, increment `versionCode` by `+1` (e.g., `1` -> `2`).
4. Update `versionName` using semantic versioning (e.g., `"1.0.0"` -> `"1.0.1"` or `"1.1.0"`).
5. Rebuild with `./gradlew :app:assembleRelease` and upload the new APK to the website.

Users installing the newer APK will upgrade directly over the previous installation without uninstalling or losing their local habit history and preferences.

## Verify APK Signature & Identity

```bash
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```
