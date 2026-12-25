# QuickClip Vault

A 100% offline Android utility for saving, searching, and copying links, notes, and code snippets with zero internet permission and zero runtime permissions.

- **Package:** `com.darwin.quickclipvault`
- **Stack:** Kotlin, Jetpack Compose, Material 3, Room (SQLite), pure-Java `com.google.zxing:core` (offline QR codes)
- **SDK:** `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36` (Android 16)
- **Privacy Policy:** [https://mdarwinj382000.github.io/QuickClipVault/](https://mdarwinj382000.github.io/QuickClipVault/) (also in [PRIVACY_POLICY.md](PRIVACY_POLICY.md))

## Build

Requires JDK 17 and the Android SDK (API 36).

```bash
./gradlew assembleDebug
./gradlew bundleRelease
```

Release signing reads either a git-ignored `keystore.properties` file or `QCV_STORE_FILE`, `QCV_STORE_PASSWORD`, `QCV_KEY_ALIAS`, and `QCV_KEY_PASSWORD` environment variables.
