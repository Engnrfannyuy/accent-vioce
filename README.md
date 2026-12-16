# Accent Voice Generator (Android)

Android Jetpack Compose app for AI accent text-to-speech synthesis, waveform playback, and direct MP3 downloads to device storage.

## Downloading the Release APK on GitHub

Every push to `main` or `master` automatically runs the **Build Release APK** GitHub Actions workflow (`.github/workflows/release-apk.yml`) and publishes a signed APK you can download from either:

1. **GitHub Releases**: Open the **Releases** tab on the right side of the repository and download **`AccentVoice-release.apk`**.
2. **GitHub Actions Artifacts**: Open **Actions -> Build Release APK -> latest run -> Artifacts** and download **`AccentVoice-release-apk`**.

## Required GitHub Repository Secrets

Before pushing (or before running **Build Release APK**), add your API secrets in **GitHub Repository Settings -> Secrets and variables -> Actions**:

- `ACCENT_API_KEY_1` — Your Accent Voice API key
- `ACCENT_API_BASE_URL` — Your Render API base URL (e.g. `https://your-service.onrender.com/api/v1`)

*(Optional)* To sign releases with your own persistent upload keystore instead of an auto-generated workflow keystore, also set:
- `ANDROID_KEYSTORE_BASE64` (base64-encoded `.jks`/`.p12` keystore with alias `upload`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`

## Local Release Build

```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password
./gradlew :app:assembleRelease
```

The APK will be generated at `app/build/outputs/apk/release/app-release.apk`.
