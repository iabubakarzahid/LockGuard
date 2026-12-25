# LockGuard: native Android app locker

Kotlin Â· Jetpack Compose Â· Android SDK Â· AGP 8.11.1 Â· Gradle 8.14.3 (Kotlin DSL)
compileSdk 36 / targetSdk 36 (Android 16) Â· minSdk 26 (Android 8.0)

## What it does
- Set a 4 to 8 digit PIN (PBKDF2-SHA256, 120k iterations, salted; 5 wrong tries = 30 s lockout).
- Pick any launchable app to protect.
- When a protected app opens, a full-screen lock appears. You unlock it with fingerprint or face (AndroidX BiometricPrompt) or your PIN.
- An app stays unlocked until you switch to another app or the screen turns off.
- LockGuard itself is PIN or biometric protected, and re-locks 60 s after you leave it.
- Protection restarts after a reboot or app update.

## Modules
| Module | Responsibility |
|---|---|
| `:core:compat` | **Compatibility layer.** Every SDK_INT check lives here (usage events, app ops, package queries, FGS types, activity transitions, notification permission). |
| `:core:designsystem` | Material 3 theme (dynamic colour on 12+), PIN pad |
| `:feature:auth` | PIN hashing, storage (DataStore), lockout |
| `:feature:biometric` | BiometricPrompt wrapper with PIN fallback |
| `:feature:permissions` | Permission status and settings deep-links, with fallbacks |
| `:feature:discovery` | Launchable app list via `<queries>` (no QUERY_ALL_PACKAGES) |
| `:feature:monitoring` | `specialUse` foreground service + UsageStats foreground detection |
| `:feature:locking` | Pure-Kotlin lock decision engine + locked-app storage |
| `:app` | Activities, screens, wiring, boot receiver |

## Build
Requirements: JDK 17, and Android SDK Platform 36 + Build-Tools 36 (Android Studio installs these).

1. Open the folder in Android Studio (Narwhal or newer) and let it sync. If `gradlew` is missing, run `gradle wrapper --gradle-version 8.14.3` once.
2. Debug APK: `./gradlew assembleDebug` â†’ `app/build/outputs/apk/debug/app-debug.apk`
3. Create a release keystore once (keep it outside the repo):
   `keytool -genkeypair -keystore ~/keys/lockguard-release.jks -alias lockguard -keyalg RSA -keysize 2048 -validity 10000`
4. Copy `keystore.properties.example` to `keystore.properties` (git-ignored) and fill it in. Or set the env vars `LOCKGUARD_KEYSTORE`, `LOCKGUARD_KEYSTORE_PASSWORD`, `LOCKGUARD_KEY_ALIAS` and `LOCKGUARD_KEY_PASSWORD`.
5. Signed release APK: `./gradlew assembleRelease` â†’ `app/build/outputs/apk/release/app-release.apk`. Without signing values you get `app-release-unsigned.apk`.
6. Full check: `./gradlew clean testDebugUnitTest lintDebug assembleDebug assembleRelease`
7. Install: `adb install -r app/build/outputs/apk/release/app-release.apk`

## First run on a device
Create a PIN, then grant **Usage access** and **Display over other apps** (both required), plus Notifications and Unrestricted battery (recommended). Toggle **App protection** on and switch on the apps to lock.

## Android compatibility
- Built and verified against the **Android 16 (API 36)** SDK.
- **Android 17 (API 37):** the SDK platform exists, but this project was **not** compiled or tested against it. To move up, raise compileSdk/targetSdk to 37 with an AGP version that supports it, then re-check the items below.
- Handled already: Android 14+ foreground-service types (`specialUse` with subtype property), Android 13+ notification permission, Android 13+ PackageManager flag APIs, Android 11+ package visibility, Android 12+ FGS start restrictions (caught, no crash), edge-to-edge (Android 15+ enforced), Android 14+ activity transition API, and exported-flag receiver registration.
- Checklist for each new Android release: API changes, permission changes, background execution limits, FGS rules, biometric API, package visibility, edge-to-edge, overlay and accessibility restrictions. Change `AndroidCompat.kt` first.

## Known limitations
- **Not tested on a real device or emulator.** Install, startup, biometric prompt, protected-app detection and app switching still need on-device testing.
- Detection polls UsageStats every 300 ms, so a protected app may be visible for a split second before the lock covers it.
- The lock screen appears from the background through the "Display over other apps" exemption. Some OEM ROMs (Xiaomi, Oppo, Vivo, Huawei) also need an extra "show pop-up windows while in background" or autostart setting.
- Aggressive battery managers may kill the service unless battery is set to Unrestricted.
- Google Play: PACKAGE_USAGE_STATS, SYSTEM_ALERT_WINDOW and a `specialUse` FGS all need a policy declaration and justification.
- No PIN recovery: a forgotten PIN means clearing the app's data (which also removes protection).
- iOS: not possible. iOS does not allow one app to lock other apps.
- The release APK verified in the build sandbox was signed with a throwaway test key. Sign your own with your keystore.