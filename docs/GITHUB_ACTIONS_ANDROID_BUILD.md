# Divya Kathalu — GitHub Actions Android Build Guide

This repository includes `.github/workflows/android-apk.yml` to automatically build and upload Android APK and optional signed Release AAB artifacts on GitHub Actions (`ubuntu-latest`, Node.js 22, Java JDK 21, preinstalled GitHub-hosted Android SDK with dynamic Gradle `compileSdk` / `build-tools` detection).

## Project Layout Compatibility

The workflow automatically detects your repository layout, lockfile package manager (`npm`, `pnpm`, or `yarn`), Gradle wrapper version, and required Android SDK packages (`compileSdk` / `buildToolsVersion`) directly from your Gradle configuration—without relying on `android-actions/setup-android` or hardcoded SDK versions:

- **Current AI Studio Native Android Layout (repository root)**:
  - Builds directly with Gradle (`:app:assembleDebug` and optional `:app:bundleRelease`).
  - Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
  - Release AAB output: `app/build/outputs/bundle/release/app-release.aab`
- **Capacitor + React/Vite Layout (`package.json` + `android/`)**:
  - Automatically installs dependencies based on the detected lockfile (`npm ci`, `pnpm install --frozen-lockfile`, or `yarn install --frozen-lockfile`), builds the frontend, and runs Capacitor Android sync before running Gradle inside `android/`.
  - Debug APK output: `android/app/build/outputs/apk/debug/app-debug.apk`
  - Release AAB output: `android/app/build/outputs/bundle/release/app-release.aab`

## Triggers

1. **Automatic on push to `main`**:
   - Builds and verifies the Debug APK and uploads it as `divya-kathalu-debug-apk`.
   - If release signing secrets are configured, also builds and uploads `divya-kathalu-release-aab`.
2. **Manual (`workflow_dispatch`)**:
   - Go to **Actions → Build Android APK & AAB (Divya Kathalu) → Run workflow**.
   - Optional checkboxes:
     - `build_release_aab`: Build and upload signed Release AAB (`divya-kathalu-release-aab`).
     - `build_release_apk`: Build and upload signed Release APK (`divya-kathalu-release-apk`).

## Configuring GitHub Secrets

Go to your GitHub repository → **Settings → Secrets and variables → Actions → New repository secret**.

### 1. Firebase Android Configuration (Optional if not committed)

If `app/google-services.json` (or `android/app/google-services.json`) is not committed to Git, add **one** of these secrets:

| Secret Name | Value |
| --- | --- |
| `GOOGLE_SERVICES_JSON_BASE64` *(recommended)* | Base64-encoded contents of `google-services.json` |
| `GOOGLE_SERVICES_JSON` | Raw JSON contents of `google-services.json` |

Encode `google-services.json` to a single-line Base64 string:

```bash
base64 -w 0 google-services.json    # Linux
base64 -i google-services.json      # macOS
```

### 2. Production Release Signing (Required for Release AAB / Release APK)

Generate an upload keystore once (keep it safe and never commit it to Git):

```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

Encode the keystore to Base64:

```bash
base64 -w 0 my-upload-key.jks       # Linux
base64 -i my-upload-key.jks         # macOS
```

Add these GitHub Repository Secrets:

| Secret Name | Description |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded `.jks` / `.keystore` file |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore store password |
| `ANDROID_KEY_PASSWORD` | Key password for the signing alias |
| `ANDROID_KEY_ALIAS` | Key alias (optional; defaults to `upload`) |

Temporary keystore and Firebase config files decoded during the job are always deleted in the cleanup step (`if: always()`).

## How to Download the APK or AAB from GitHub Actions Artifacts

1. Push to `main` or trigger the workflow manually from the **Actions** tab.
2. Open the **Actions** tab in your GitHub repository.
3. Click the completed **Build Android APK & AAB (Divya Kathalu)** workflow run (ensure it shows a green checkmark).
4. Scroll down to the **Artifacts** section at the bottom of the run summary page.
5. Click the artifact to download the ZIP archive:
   - `divya-kathalu-debug-apk` → extract to get `app-debug.apk`
   - `divya-kathalu-release-aab` → extract to get `app-release.aab` (for Google Play Console upload)
   - `divya-kathalu-release-apk` → extract to get `app-release.apk` (when enabled manually)
6. To install `app-debug.apk` on an Android device, transfer the `.apk` file to your phone, tap it, and allow installation from unknown sources when prompted.
