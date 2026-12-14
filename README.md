# VideoMax AI — Android source project

Native Kotlin + Jetpack Compose project. Includes direct HTTP/HTTPS media downloads via Android DownloadManager, YouTube URL handoff to the official app, local media import/playback with Media3, and a Google Mobile Ads banner using Google's test IDs.

## Important limits
YouTube Premium offline downloads remain managed by the official YouTube app. This app does not scrape, decrypt, extract, cache, or copy YouTube streams. YouTube URLs are handed to YouTube. Direct file downloads are only for URLs where you have permission and the source permits downloading. This build does not resolve streaming manifests or provide a 4K/8K selector where the source doesn't expose separate authorized files.

## Build APK
1. Install Android Studio (stable) and JDK 17.
2. Extract this ZIP and open the `VideoMaxAI` folder in Android Studio.
3. Wait for Gradle sync; allow Android Studio to download dependencies.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Press Run to test.
6. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).
7. Android Studio will show the APK location. Normally: `app/build/outputs/apk/debug/app-debug.apk`.

This source has not been compiled or device-tested in this environment. Resolve any Gradle/SDK prompts and test before distribution.

## AdMob monetization setup
The app currently uses Google's official sample test App ID and test banner unit. Test ads do not earn revenue.
1. Create/sign in to AdMob and register your app.
2. Create a banner ad unit.
3. Replace the sample App ID in `app/src/main/AndroidManifest.xml` with your own App ID (`ca-app-pub-...~...`).
4. Replace `ADMOB_BANNER_ID` in `app/build.gradle.kts` with your own banner ad unit (`ca-app-pub-.../...`).
5. Use test ads/test devices during development. Never click live ads to test.
6. Complete AdMob verification, payments and tax details.
7. Implement Google User Messaging Platform consent flow where required, publish a real privacy policy, and complete Google Play Data safety declarations before release.

Official docs:
- https://developers.google.com/admob/android/quick-start
- https://developers.google.com/admob/android/test-ads

AdMob integration is present, but approval and revenue are not guaranteed. Actual earnings depend on eligible traffic, fill, geography and policy compliance.

## Before publishing
- Replace package name `com.videomax.ai` in Gradle and source namespace if needed.
- Add app icon, screenshots, store listing and support contact.
- Add a complete privacy policy URL and in-app privacy link.
- Implement consent and data disclosures for all regions where required.
- Generate a signed release APK/AAB and protect your signing key.
- Ensure content rights, source terms and Google Play policies are respected.

Default package: `com.videomax.ai`.

## Build APK in the cloud (no Android Studio required)
A GitHub Actions workflow is included at `.github/workflows/android-apk.yml`.
1. Create a GitHub account and a new repository.
2. Extract the ZIP and upload all files/folders (including the hidden `.github` folder) to the repository. Easiest: use GitHub's web upload or GitHub Desktop.
3. Open the repository's **Actions** tab and enable workflows if prompted.
4. Run **Build Android APK** using **Run workflow**, or push to the `main` branch.
5. Wait for the workflow to finish successfully.
6. Open the completed workflow run, scroll to **Artifacts**, and download `VideoMaxAI-debug-apk`.
7. Extract the artifact ZIP; it contains `app-debug.apk`. Transfer it to your Android phone and install it. You may need to allow installation from that file manager.

This produces a debug APK for testing, not a signed Play Store release. For Play Store distribution, create a signed release AAB/APK with a protected keystore and complete Play Console requirements.
