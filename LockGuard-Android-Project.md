# LockGuard: complete Android Studio project

Native Kotlin + Jetpack Compose app locker. The project has **62 files**, listed below with their exact paths. Recreate each file at its path, then follow the build steps in README.md.

## Verified build (sandbox, 25 Dec 2026)

- `./gradlew clean testDebugUnitTest lintDebug assembleDebug assembleRelease` finished with **BUILD SUCCESSFUL** (JDK 17, Android SDK Platform 36, Build-Tools 36.0.0).
- Unit tests: **13 passed, 0 failed** (LockEngineTest 9, PinHasherTest 4).
- Android lint: **0 errors**, 17 warnings (mostly newer library versions available).
- Produced `app/build/outputs/apk/debug/app-debug.apk` (12.4 MB) and `app/build/outputs/apk/release/app-release.apk` (1.9 MB, R8-shrunk). `apksigner verify` passed with a throwaway test key.
- Not done: install, run or test on a device or emulator.

## File index

- `README.md`
- `.gitignore`
- `build.gradle.kts`
- `gradle.properties`
- `keystore.properties.example`
- `settings.gradle.kts`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.properties`
- `core/compat/build.gradle.kts`
- `core/compat/consumer-rules.pro`
- `core/compat/src/main/AndroidManifest.xml`
- `core/compat/src/main/java/com/lockguard/core/compat/AndroidCompat.kt`
- `core/designsystem/build.gradle.kts`
- `core/designsystem/consumer-rules.pro`
- `core/designsystem/src/main/AndroidManifest.xml`
- `core/designsystem/src/main/java/com/lockguard/core/designsystem/PinEntry.kt`
- `core/designsystem/src/main/java/com/lockguard/core/designsystem/Theme.kt`
- `feature/auth/build.gradle.kts`
- `feature/auth/consumer-rules.pro`
- `feature/auth/src/main/AndroidManifest.xml`
- `feature/auth/src/main/java/com/lockguard/feature/auth/PinHasher.kt`
- `feature/auth/src/main/java/com/lockguard/feature/auth/PinRepository.kt`
- `feature/auth/src/test/java/com/lockguard/feature/auth/PinHasherTest.kt`
- `feature/biometric/build.gradle.kts`
- `feature/biometric/consumer-rules.pro`
- `feature/biometric/src/main/AndroidManifest.xml`
- `feature/biometric/src/main/java/com/lockguard/feature/biometric/BiometricAuthenticator.kt`
- `feature/discovery/build.gradle.kts`
- `feature/discovery/consumer-rules.pro`
- `feature/discovery/src/main/AndroidManifest.xml`
- `feature/discovery/src/main/java/com/lockguard/feature/discovery/AppDiscovery.kt`
- `feature/locking/build.gradle.kts`
- `feature/locking/consumer-rules.pro`
- `feature/locking/src/main/AndroidManifest.xml`
- `feature/locking/src/main/java/com/lockguard/feature/locking/LockEngine.kt`
- `feature/locking/src/main/java/com/lockguard/feature/locking/LockedAppsRepository.kt`
- `feature/locking/src/test/java/com/lockguard/feature/locking/LockEngineTest.kt`
- `feature/monitoring/build.gradle.kts`
- `feature/monitoring/consumer-rules.pro`
- `feature/monitoring/src/main/AndroidManifest.xml`
- `feature/monitoring/src/main/java/com/lockguard/feature/monitoring/AppMonitorService.kt`
- `feature/monitoring/src/main/java/com/lockguard/feature/monitoring/ForegroundAppDetector.kt`
- `feature/permissions/build.gradle.kts`
- `feature/permissions/consumer-rules.pro`
- `feature/permissions/src/main/AndroidManifest.xml`
- `feature/permissions/src/main/java/com/lockguard/feature/permissions/Permissions.kt`
- `app/build.gradle.kts`
- `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/lockguard/app/BootReceiver.kt`
- `app/src/main/java/com/lockguard/app/LockActivity.kt`
- `app/src/main/java/com/lockguard/app/LockGuardApp.kt`
- `app/src/main/java/com/lockguard/app/MainActivity.kt`
- `app/src/main/java/com/lockguard/app/ui/HomeScreen.kt`
- `app/src/main/java/com/lockguard/app/ui/SetupPinScreen.kt`
- `app/src/main/java/com/lockguard/app/ui/UnlockScreen.kt`
- `app/src/main/res/drawable/ic_launcher_foreground.xml`
- `app/src/main/res/mipmap-anydpi/ic_launcher.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`

---

## `README.md`

```markdown
# LockGuard: native Android app locker

Kotlin · Jetpack Compose · Android SDK · AGP 8.11.1 · Gradle 8.14.3 (Kotlin DSL)
compileSdk 36 / targetSdk 36 (Android 16) · minSdk 26 (Android 8.0)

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
2. Debug APK: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
3. Create a release keystore once (keep it outside the repo):
   `keytool -genkeypair -keystore ~/keys/lockguard-release.jks -alias lockguard -keyalg RSA -keysize 2048 -validity 10000`
4. Copy `keystore.properties.example` to `keystore.properties` (git-ignored) and fill it in. Or set the env vars `LOCKGUARD_KEYSTORE`, `LOCKGUARD_KEYSTORE_PASSWORD`, `LOCKGUARD_KEY_ALIAS` and `LOCKGUARD_KEY_PASSWORD`.
5. Signed release APK: `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`. Without signing values you get `app-release-unsigned.apk`.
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
```

## `.gitignore`

```text
.gradle/
build/
local.properties
.idea/
*.iml
.DS_Store
# Signing secrets: never commit these
keystore.properties
*.jks
*.keystore
```

## `build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
```

## `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
org.gradle.parallel=true
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

## `keystore.properties.example`

```text
# Copy to keystore.properties (git-ignored) and fill in. Or use the env vars listed in README.
storeFile=/absolute/path/to/lockguard-release.jks
storePassword=CHANGE_ME
keyAlias=lockguard
keyPassword=CHANGE_ME
```

## `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LockGuard"

include(":app")
include(":core:compat")
include(":core:designsystem")
include(":feature:auth")
include(":feature:biometric")
include(":feature:permissions")
include(":feature:discovery")
include(":feature:monitoring")
include(":feature:locking")
```

## `gradle/libs.versions.toml`

```toml
[versions]
agp = "8.11.1"
kotlin = "2.2.0"
coreKtx = "1.16.0"
activityCompose = "1.10.1"
fragment = "1.8.8"
lifecycle = "2.9.1"
composeBom = "2025.06.01"
datastore = "1.1.7"
biometric = "1.1.0"
coroutines = "1.10.2"
junit = "4.13.2"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-fragment-ktx = { group = "androidx.fragment", name = "fragment-ktx", version.ref = "fragment" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
androidx-biometric = { group = "androidx.biometric", name = "biometric", version.ref = "biometric" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
junit = { group = "junit", name = "junit", version.ref = "junit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

## `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.3-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

## `core/compat/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.core.compat"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
}
```

## `core/compat/consumer-rules.pro`

```text
# No consumer rules required.
```

## `core/compat/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

## `core/compat/src/main/java/com/lockguard/core/compat/AndroidCompat.kt`

```kotlin
package com.lockguard.core.compat

import android.Manifest
import android.app.Activity
import android.app.AppOpsManager
import android.app.Notification
import android.app.Service
import android.app.usage.UsageEvents
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Single place for every Android-version-dependent call in LockGuard.
 * Feature modules call these helpers instead of checking SDK_INT themselves,
 * so a new Android release normally only needs changes in this file.
 */
object AndroidCompat {

    /** Dynamic (Material You) colour is available from Android 12. */
    val supportsDynamicColor: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Usage event type that marks an activity coming to the foreground. */
    val foregroundEventType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_FOREGROUND
        }

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        }
        return if (mode == AppOpsManager.MODE_DEFAULT) {
            context.checkCallingOrSelfPermission(Manifest.permission.PACKAGE_USAGE_STATS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            mode == AppOpsManager.MODE_ALLOWED
        }
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

    /** True when notifications need a runtime permission request (Android 13+). */
    val needsNotificationRuntimePermission: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(PowerManager::class.java) ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun queryIntentActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

    fun getApplicationInfo(pm: PackageManager, packageName: String): ApplicationInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getApplicationInfo(packageName, 0)
        }

    /** Promotes a service to foreground with the type Android 14+ requires. */
    fun startForegroundSpecialUse(service: Service, id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            service.startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            service.startForeground(id, notification)
        }
    }

    /**
     * Starts a foreground service. Returns false instead of crashing when the
     * platform refuses (for example ForegroundServiceStartNotAllowedException on 12+).
     */
    fun startForegroundServiceSafely(context: Context, intent: Intent): Boolean =
        try {
            ContextCompat.startForegroundService(context, intent)
            true
        } catch (e: IllegalStateException) {
            false
        } catch (e: SecurityException) {
            false
        }

    /**
     * Starts an activity from a background component. Relies on the
     * "display over other apps" permission, which Android exempts from
     * background-activity-start restrictions. Returns false if refused.
     */
    fun startActivityFromBackground(context: Context, intent: Intent): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (e: RuntimeException) {
            false
        }

    fun disableCloseTransition(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            activity.overridePendingTransition(0, 0)
        }
    }
}
```

## `core/designsystem/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.lockguard.core.designsystem"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:compat"))
    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

## `core/designsystem/consumer-rules.pro`

```text
# No consumer rules required.
```

## `core/designsystem/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

## `core/designsystem/src/main/java/com/lockguard/core/designsystem/PinEntry.kt`

```kotlin
package com.lockguard.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

val PinKeySize = 72.dp

/** Numeric PIN pad with masked dots. Clears itself after each submit. */
@Composable
fun PinEntry(
    title: String,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    error: String? = null,
    minLength: Int = 4,
    maxLength: Int = 8,
    leftKey: (@Composable () -> Unit)? = null,
) {
    var pin by rememberSaveable { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.semantics { contentDescription = "${pin.length} digits entered" },
        ) {
            repeat(maxOf(minLength, pin.length)) { i ->
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (i < pin.length) colors.primary else colors.outlineVariant)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            error ?: "",
            color = colors.error,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.heightIn(min = 20.dp),
        )
        Spacer(Modifier.height(16.dp))
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { digit ->
                    PinKey(digit) { if (pin.length < maxLength) pin += digit }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(PinKeySize), contentAlignment = Alignment.Center) { leftKey?.invoke() }
            PinKey("0") { if (pin.length < maxLength) pin += "0" }
            PinKey("\u232B", description = "Delete") { pin = pin.dropLast(1) }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val entered = pin
                pin = ""
                onSubmit(entered)
            },
            enabled = pin.length >= minLength,
            modifier = Modifier.widthIn(min = 200.dp),
        ) { Text("Confirm") }
    }
}

@Composable
private fun PinKey(label: String, description: String = label, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .size(PinKeySize)
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
```

## `core/designsystem/src/main/java/com/lockguard/core/designsystem/Theme.kt`

```kotlin
package com.lockguard.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.lockguard.core.compat.AndroidCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF3949AB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDEE0FF),
    secondary = Color(0xFF5B5D72),
    background = Color(0xFFFBF8FF),
    surface = Color(0xFFFBF8FF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF08218A),
    primaryContainer = Color(0xFF293CA0),
    secondary = Color(0xFFC4C5DD),
    background = Color(0xFF121318),
    surface = Color(0xFF121318),
)

@Composable
fun LockGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        AndroidCompat.supportsDynamicColor && darkTheme -> dynamicDarkColorScheme(context)
        AndroidCompat.supportsDynamicColor -> dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
```

## `feature/auth/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.auth"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}
```

## `feature/auth/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/auth/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

## `feature/auth/src/main/java/com/lockguard/feature/auth/PinHasher.kt`

```kotlin
package com.lockguard.feature.auth

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** PBKDF2 hashing so the PIN itself is never stored. */
object PinHasher {
    const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }

    fun hash(pin: String, salt: ByteArray, iterations: Int = ITERATIONS): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun verify(pin: String, salt: ByteArray, expected: ByteArray, iterations: Int = ITERATIONS): Boolean =
        MessageDigest.isEqual(hash(pin, salt, iterations), expected)
}

object PinPolicy {
    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 8
    fun isValid(pin: String): Boolean = pin.length in MIN_LENGTH..MAX_LENGTH && pin.all { it in '0'..'9' }
}
```

## `feature/auth/src/main/java/com/lockguard/feature/auth/PinRepository.kt`

```kotlin
package com.lockguard.feature.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Base64

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

sealed interface VerifyResult {
    data object Success : VerifyResult
    data object NoPin : VerifyResult
    data class Wrong(val attemptsLeft: Int) : VerifyResult
    data class LockedOut(val remainingMs: Long) : VerifyResult
}

class PinRepository(context: Context) {
    private val store = context.applicationContext.authDataStore
    private val data = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    val hasPin: Flow<Boolean> = data.map { it[HASH] != null }

    suspend fun setPin(pin: String) {
        require(PinPolicy.isValid(pin)) { "PIN must be 4-8 digits" }
        val salt = PinHasher.newSalt()
        val hash = withContext(Dispatchers.Default) { PinHasher.hash(pin, salt) }
        store.edit {
            it[HASH] = encode(hash)
            it[SALT] = encode(salt)
            it[FAILS] = 0
            it.remove(LOCKED_UNTIL)
        }
    }

    suspend fun verify(pin: String, now: Long = System.currentTimeMillis()): VerifyResult {
        val prefs = data.first()
        val until = prefs[LOCKED_UNTIL] ?: 0L
        if (now < until) return VerifyResult.LockedOut(until - now)
        val hash = prefs[HASH] ?: return VerifyResult.NoPin
        val salt = prefs[SALT] ?: return VerifyResult.NoPin
        val ok = withContext(Dispatchers.Default) { PinHasher.verify(pin, decode(salt), decode(hash)) }
        if (ok) {
            store.edit { it[FAILS] = 0; it.remove(LOCKED_UNTIL) }
            return VerifyResult.Success
        }
        val fails = (prefs[FAILS] ?: 0) + 1
        return if (fails >= MAX_ATTEMPTS) {
            store.edit { it[FAILS] = 0; it[LOCKED_UNTIL] = now + LOCKOUT_MS }
            VerifyResult.LockedOut(LOCKOUT_MS)
        } else {
            store.edit { it[FAILS] = fails }
            VerifyResult.Wrong(MAX_ATTEMPTS - fails)
        }
    }

    private fun encode(b: ByteArray) = Base64.getEncoder().encodeToString(b)
    private fun decode(s: String) = Base64.getDecoder().decode(s)

    companion object {
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_MS = 30_000L
        private val HASH = stringPreferencesKey("pin_hash")
        private val SALT = stringPreferencesKey("pin_salt")
        private val FAILS = intPreferencesKey("failed_attempts")
        private val LOCKED_UNTIL = longPreferencesKey("locked_until")
    }
}
```

## `feature/auth/src/test/java/com/lockguard/feature/auth/PinHasherTest.kt`

```kotlin
package com.lockguard.feature.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    private val iterations = 1_000 // keep unit tests fast

    @Test fun correctPinVerifies() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("2468", salt, iterations)
        assertTrue(PinHasher.verify("2468", salt, hash, iterations))
    }

    @Test fun wrongPinFails() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("2468", salt, iterations)
        assertFalse(PinHasher.verify("2469", salt, hash, iterations))
    }

    @Test fun saltsMakeHashesDifferent() {
        val a = PinHasher.hash("1234", PinHasher.newSalt(), iterations)
        val b = PinHasher.hash("1234", PinHasher.newSalt(), iterations)
        assertFalse(a.contentEquals(b))
    }

    @Test fun policy() {
        assertTrue(PinPolicy.isValid("1234"))
        assertTrue(PinPolicy.isValid("12345678"))
        assertFalse(PinPolicy.isValid("123"))
        assertFalse(PinPolicy.isValid("123456789"))
        assertFalse(PinPolicy.isValid("12a4"))
    }
}
```

## `feature/biometric/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.biometric"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    api(libs.androidx.biometric)
    api(libs.androidx.fragment.ktx)
}
```

## `feature/biometric/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/biometric/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

## `feature/biometric/src/main/java/com/lockguard/feature/biometric/BiometricAuthenticator.kt`

```kotlin
package com.lockguard.feature.biometric

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

enum class BiometricAvailability { AVAILABLE, NOT_ENROLLED, NO_HARDWARE, UNAVAILABLE }

/**
 * Wraps AndroidX BiometricPrompt. Uses Class 2 (weak) or stronger biometrics,
 * which covers most fingerprint and face sensors. The PIN is always the fallback.
 */
object BiometricAuthenticator {
    private const val AUTHENTICATORS = BIOMETRIC_WEAK

    fun availability(context: Context): BiometricAvailability =
        when (BiometricManager.from(context).canAuthenticate(AUTHENTICATORS)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NO_HARDWARE
            else -> BiometricAvailability.UNAVAILABLE
        }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String?,
        onSuccess: () -> Unit,
        onFallback: () -> Unit = {},
    ) {
        if (availability(activity) != BiometricAvailability.AVAILABLE) {
            onFallback()
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onFallback()
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .apply { if (subtitle != null) setSubtitle(subtitle) }
            .setNegativeButtonText("Use PIN")
            .setAllowedAuthenticators(AUTHENTICATORS)
            .setConfirmationRequired(false)
            .build()
        prompt.authenticate(info)
    }
}
```

## `feature/discovery/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.discovery"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:compat"))
}
```

## `feature/discovery/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/discovery/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- Package visibility (Android 11+): see launchable apps without QUERY_ALL_PACKAGES. -->
    <queries>
        <intent>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent>
    </queries>
</manifest>
```

## `feature/discovery/src/main/java/com/lockguard/feature/discovery/AppDiscovery.kt`

```kotlin
package com.lockguard.feature.discovery

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import com.lockguard.core.compat.AndroidCompat

data class InstalledApp(val packageName: String, val label: String)

/** Finds apps the user can open from the launcher. Call off the main thread. */
class AppDiscovery(context: Context) {
    private val appContext = context.applicationContext
    private val pm = appContext.packageManager

    fun launchableApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return AndroidCompat.queryIntentActivities(pm, intent)
            .map { it.activityInfo }
            .filter { it.packageName != appContext.packageName }
            .distinctBy { it.packageName }
            .map { InstalledApp(it.packageName, it.applicationInfo.loadLabel(pm).toString()) }
            .sortedBy { it.label.lowercase() }
    }

    fun labelFor(packageName: String): String =
        runCatching { pm.getApplicationLabel(AndroidCompat.getApplicationInfo(pm, packageName)).toString() }
            .getOrDefault(packageName)

    fun iconFor(packageName: String): Drawable? =
        runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
}
```

## `feature/locking/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.locking"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}
```

## `feature/locking/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/locking/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

## `feature/locking/src/main/java/com/lockguard/feature/locking/LockEngine.kt`

```kotlin
package com.lockguard.feature.locking

sealed interface LockDecision {
    data object Ignore : LockDecision
    data object Allow : LockDecision
    data class Lock(val packageName: String) : LockDecision
}

/**
 * Pure decision logic, no Android types, so it is fully unit tested.
 * An unlocked app stays unlocked until the user switches to a different app
 * or the screen turns off.
 */
class LockEngine(private val ownPackage: String) {
    @Volatile private var lockedApps: Set<String> = emptySet()
    @Volatile var enabled: Boolean = true
    private val unlocked = mutableSetOf<String>()

    fun updateLockedApps(packages: Set<String>) {
        lockedApps = packages
    }

    @Synchronized
    fun onForegroundChanged(packageName: String): LockDecision {
        if (packageName == ownPackage) return LockDecision.Ignore
        unlocked.retainAll(setOf(packageName))
        if (!enabled || packageName !in lockedApps) return LockDecision.Allow
        return if (packageName in unlocked) LockDecision.Allow else LockDecision.Lock(packageName)
    }

    @Synchronized
    fun markUnlocked(packageName: String) {
        unlocked.add(packageName)
    }

    @Synchronized
    fun onScreenOff() {
        unlocked.clear()
    }
}
```

## `feature/locking/src/main/java/com/lockguard/feature/locking/LockedAppsRepository.kt`

```kotlin
package com.lockguard.feature.locking

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.lockDataStore: DataStore<Preferences> by preferencesDataStore(name = "lock_settings")

class LockedAppsRepository(context: Context) {
    private val store = context.applicationContext.lockDataStore
    private val data = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    val lockedApps: Flow<Set<String>> = data.map { it[LOCKED] ?: emptySet() }.distinctUntilChanged()
    val protectionEnabled: Flow<Boolean> = data.map { it[ENABLED] ?: false }.distinctUntilChanged()

    suspend fun setLocked(packageName: String, locked: Boolean) {
        store.edit {
            val current = it[LOCKED] ?: emptySet()
            it[LOCKED] = if (locked) current + packageName else current - packageName
        }
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        store.edit { it[ENABLED] = enabled }
    }

    private companion object {
        val LOCKED = stringSetPreferencesKey("locked_packages")
        val ENABLED = booleanPreferencesKey("protection_enabled")
    }
}
```

## `feature/locking/src/test/java/com/lockguard/feature/locking/LockEngineTest.kt`

```kotlin
package com.lockguard.feature.locking

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LockEngineTest {
    private lateinit var engine: LockEngine

    @Before fun setUp() {
        engine = LockEngine(ownPackage = "com.lockguard.app")
        engine.updateLockedApps(setOf("com.bank", "com.chat"))
    }

    @Test fun locksProtectedApp() =
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))

    @Test fun allowsUnprotectedApp() =
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.maps"))

    @Test fun ignoresOwnLockScreen() =
        assertEquals(LockDecision.Ignore, engine.onForegroundChanged("com.lockguard.app"))

    @Test fun staysUnlockedAfterReturningFromLockScreen() {
        engine.onForegroundChanged("com.bank")
        engine.onForegroundChanged("com.lockguard.app")
        engine.markUnlocked("com.bank")
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }

    @Test fun switchingAppsRelocks() {
        engine.markUnlocked("com.bank")
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
        engine.onForegroundChanged("com.launcher")
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))
    }

    @Test fun switchingBetweenTwoProtectedAppsLocksEach() {
        engine.markUnlocked("com.bank")
        engine.onForegroundChanged("com.bank")
        assertEquals(LockDecision.Lock("com.chat"), engine.onForegroundChanged("com.chat"))
    }

    @Test fun screenOffRelocks() {
        engine.markUnlocked("com.bank")
        engine.onScreenOff()
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))
    }

    @Test fun disabledEngineAllowsEverything() {
        engine.enabled = false
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }

    @Test fun unprotectingAppStopsLocking() {
        engine.updateLockedApps(setOf("com.chat"))
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }
}
```

## `feature/monitoring/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.monitoring"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:compat"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
```

## `feature/monitoring/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/monitoring/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
    <uses-permission
        android:name="android.permission.PACKAGE_USAGE_STATS"
        tools:ignore="ProtectedPermissions" />

    <application>
        <service
            android:name=".AppMonitorService"
            android:exported="false"
            android:foregroundServiceType="specialUse">
            <property
                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
                android:value="Detects when an app the user chose to protect comes to the foreground so it can be locked." />
        </service>
    </application>
</manifest>
```

## `feature/monitoring/src/main/java/com/lockguard/feature/monitoring/AppMonitorService.kt`

```kotlin
package com.lockguard.feature.monitoring

import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lockguard.core.compat.AndroidCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

interface ForegroundAppListener {
    fun onForegroundAppChanged(packageName: String)
    fun onScreenOff()
}

/** Set once by the Application; keeps monitoring independent of the locking UI. */
object MonitoringBridge {
    @Volatile var listener: ForegroundAppListener? = null
}

class AppMonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) MonitoringBridge.listener?.onScreenOff()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationManagerCompat.from(this).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("App protection")
                .setDescription("Shown while LockGuard protects your apps")
                .build()
        )
        AndroidCompat.startForegroundSpecialUse(this, NOTIFICATION_ID, buildNotification())
        ContextCompat.registerReceiver(
            this, screenReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        _running.value = true
        scope.launch {
            val detector = ForegroundAppDetector(this@AppMonitorService)
            var last: String? = null
            while (isActive) {
                val pkg = runCatching { detector.poll() }.getOrNull()
                if (pkg != null && pkg != last) {
                    last = pkg
                    MonitoringBridge.listener?.onForegroundAppChanged(pkg)
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        runCatching { unregisterReceiver(screenReceiver) }
        _running.value = false
        super.onDestroy()
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
        .setContentTitle("App protection is on")
        .setContentText("LockGuard is watching for protected apps")
        .setOngoing(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .apply {
            packageManager.getLaunchIntentForPackage(packageName)?.let {
                setContentIntent(PendingIntent.getActivity(this@AppMonitorService, 0, it, PendingIntent.FLAG_IMMUTABLE))
            }
        }
        .build()

    companion object {
        private const val CHANNEL_ID = "protection"
        private const val NOTIFICATION_ID = 1001
        private const val POLL_INTERVAL_MS = 300L
        private const val ACTION_STOP = "com.lockguard.action.STOP_MONITOR"

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running.asStateFlow()

        fun start(context: Context): Boolean =
            AndroidCompat.startForegroundServiceSafely(context, Intent(context, AppMonitorService::class.java))

        fun stop(context: Context) {
            context.stopService(Intent(context, AppMonitorService::class.java))
        }
    }
}
```

## `feature/monitoring/src/main/java/com/lockguard/feature/monitoring/ForegroundAppDetector.kt`

```kotlin
package com.lockguard.feature.monitoring

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.lockguard.core.compat.AndroidCompat

/** Reads UsageStats events to find the app currently in front. Requires usage access. */
class ForegroundAppDetector(context: Context) {
    private val usm = context.getSystemService(UsageStatsManager::class.java)
    private var lastQuery = System.currentTimeMillis() - LOOKBACK_MS
    private var current: String? = null
    private val event = UsageEvents.Event()

    fun poll(): String? {
        val manager = usm ?: return null
        val now = System.currentTimeMillis()
        val events = manager.queryEvents(lastQuery, now) ?: return current
        val type = AndroidCompat.foregroundEventType
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == type) current = event.packageName
        }
        lastQuery = now
        return current
    }

    private companion object {
        const val LOOKBACK_MS = 10_000L
    }
}
```

## `feature/permissions/build.gradle.kts`

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.lockguard.feature.permissions"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:compat"))
}
```

## `feature/permissions/consumer-rules.pro`

```text
# No consumer rules required.
```

## `feature/permissions/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
</manifest>
```

## `feature/permissions/src/main/java/com/lockguard/feature/permissions/Permissions.kt`

```kotlin
package com.lockguard.feature.permissions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.lockguard.core.compat.AndroidCompat

data class PermissionStatus(
    val usageAccess: Boolean,
    val overlay: Boolean,
    val notifications: Boolean,
    val batteryUnrestricted: Boolean,
) {
    /** Needed for locking to work at all. */
    val coreGranted: Boolean get() = usageAccess && overlay
    val allGranted: Boolean get() = coreGranted && notifications && batteryUnrestricted
}

object PermissionChecker {
    fun check(context: Context) = PermissionStatus(
        usageAccess = AndroidCompat.hasUsageAccess(context),
        overlay = AndroidCompat.canDrawOverlays(context),
        notifications = AndroidCompat.hasNotificationPermission(context),
        batteryUnrestricted = AndroidCompat.isIgnoringBatteryOptimizations(context),
    )
}

/** Opens the right system settings screen, with a graceful fallback to app details. */
object PermissionSettings {
    fun openUsageAccess(context: Context) = open(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

    fun openOverlay(context: Context) = open(
        context,
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)),
    )

    fun openBattery(context: Context) = open(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))

    fun openNotificationSettings(context: Context) = open(
        context,
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
    )

    private fun open(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
```

## `app/build.gradle.kts`

```kotlin
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Signing values come from keystore.properties (git-ignored) or environment variables.
// Nothing secret is stored in source control.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(key: String, env: String): String? =
    (keystoreProps.getProperty(key) ?: System.getenv(env))?.takeIf { it.isNotBlank() }
val releaseStoreFile = signingValue("storeFile", "LOCKGUARD_KEYSTORE")

android {
    namespace = "com.lockguard.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lockguard.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            if (releaseStoreFile != null) {
                storeFile = file(releaseStoreFile)
                storePassword = signingValue("storePassword", "LOCKGUARD_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "LOCKGUARD_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "LOCKGUARD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (releaseStoreFile != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    lint {
        abortOnError = true
        checkReleaseBuilds = true
        checkDependencies = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:compat"))
    implementation(project(":core:designsystem"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:biometric"))
    implementation(project(":feature:permissions"))
    implementation(project(":feature:discovery"))
    implementation(project(":feature:monitoring"))
    implementation(project(":feature:locking"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

## `app/proguard-rules.pro`

```text
# AndroidX and Compose ship their own consumer rules. Add app-specific rules here.
```

## `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

    <application
        android:name=".LockGuardApp"
        android:allowBackup="false"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.LockGuard">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".LockActivity"
            android:exported="false"
            android:excludeFromRecents="true"
            android:launchMode="singleTask"
            android:taskAffinity="" />

        <receiver
            android:name=".BootReceiver"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
    </application>
</manifest>
```

## `app/src/main/java/com/lockguard/app/BootReceiver.kt`

```kotlin
package com.lockguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lockguard.feature.monitoring.AppMonitorService
import com.lockguard.feature.permissions.PermissionChecker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Restarts protection after a reboot or app update, if the user had it on. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val app = context.lockGuardApp
        app.appScope.launch {
            try {
                if (app.lockedAppsRepository.protectionEnabled.first() && PermissionChecker.check(app).coreGranted) {
                    AppMonitorService.start(app)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
```

## `app/src/main/java/com/lockguard/app/LockActivity.kt`

```kotlin
package com.lockguard.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.lockguard.app.ui.UnlockScreen
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.core.designsystem.LockGuardTheme
import com.lockguard.feature.auth.VerifyResult
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Full-screen lock shown on top of a protected app. */
class LockActivity : FragmentActivity() {
    private val targetPackage = mutableStateOf<String?>(null)
    private val error = mutableStateOf<String?>(null)
    private var biometricShownFor: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        targetPackage.value = intent.getStringExtra(EXTRA_PACKAGE)
        if (targetPackage.value == null) {
            finish()
            return
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })
        val app = lockGuardApp
        setContent {
            LockGuardTheme {
                val pkg = targetPackage.value ?: return@LockGuardTheme
                val label = remember(pkg) { app.discovery.labelFor(pkg) }
                val icon by produceState<ImageBitmap?>(null, pkg) {
                    value = withContext(Dispatchers.IO) {
                        app.discovery.iconFor(pkg)?.toBitmap(144, 144)?.asImageBitmap()
                    }
                }
                UnlockScreen(
                    title = "Unlock $label",
                    subtitle = "Enter your LockGuard PIN",
                    icon = icon,
                    error = error.value,
                    biometricAvailable = BiometricAuthenticator.availability(this) == BiometricAvailability.AVAILABLE,
                    onPin = ::verifyPin,
                    onBiometric = ::showBiometric,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE) ?: return
        if (pkg != targetPackage.value) {
            targetPackage.value = pkg
            error.value = null
            biometricShownFor = null
        }
    }

    override fun onResume() {
        super.onResume()
        val pkg = targetPackage.value ?: return
        if (biometricShownFor != pkg) {
            biometricShownFor = pkg
            showBiometric()
        }
    }

    private fun showBiometric() {
        val pkg = targetPackage.value ?: return
        BiometricAuthenticator.authenticate(
            activity = this,
            title = "Unlock ${lockGuardApp.discovery.labelFor(pkg)}",
            subtitle = null,
            onSuccess = ::unlock,
        )
    }

    private fun verifyPin(pin: String) {
        lifecycleScope.launch {
            when (val r = lockGuardApp.pinRepository.verify(pin)) {
                VerifyResult.Success, VerifyResult.NoPin -> unlock()
                is VerifyResult.Wrong -> error.value = "Wrong PIN. ${r.attemptsLeft} attempts left."
                is VerifyResult.LockedOut -> error.value = "Too many attempts. Try again in ${(r.remainingMs + 999) / 1000}s."
            }
        }
    }

    private fun unlock() {
        targetPackage.value?.let { lockGuardApp.lockEngine.markUnlocked(it) }
        AndroidCompat.disableCloseTransition(this)
        finish()
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE = "com.lockguard.extra.PACKAGE"
    }
}
```

## `app/src/main/java/com/lockguard/app/LockGuardApp.kt`

```kotlin
package com.lockguard.app

import android.app.Application
import android.content.Context
import android.content.Intent
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.feature.auth.PinRepository
import com.lockguard.feature.discovery.AppDiscovery
import com.lockguard.feature.locking.LockDecision
import com.lockguard.feature.locking.LockEngine
import com.lockguard.feature.locking.LockedAppsRepository
import com.lockguard.feature.monitoring.ForegroundAppListener
import com.lockguard.feature.monitoring.MonitoringBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Wires the independent modules together. */
class LockGuardApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var pinRepository: PinRepository
        private set
    lateinit var lockedAppsRepository: LockedAppsRepository
        private set
    lateinit var discovery: AppDiscovery
        private set
    lateinit var lockEngine: LockEngine
        private set

    override fun onCreate() {
        super.onCreate()
        pinRepository = PinRepository(this)
        lockedAppsRepository = LockedAppsRepository(this)
        discovery = AppDiscovery(this)
        lockEngine = LockEngine(ownPackage = packageName)

        appScope.launch { lockedAppsRepository.lockedApps.collect { lockEngine.updateLockedApps(it) } }
        appScope.launch { pinRepository.hasPin.collect { lockEngine.enabled = it } }

        MonitoringBridge.listener = object : ForegroundAppListener {
            override fun onForegroundAppChanged(packageName: String) {
                val decision = lockEngine.onForegroundChanged(packageName)
                if (decision is LockDecision.Lock) showLockScreen(decision.packageName)
            }

            override fun onScreenOff() = lockEngine.onScreenOff()
        }
    }

    private fun showLockScreen(target: String) {
        val intent = Intent(this, LockActivity::class.java)
            .putExtra(LockActivity.EXTRA_PACKAGE, target)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        AndroidCompat.startActivityFromBackground(this, intent)
    }
}

val Context.lockGuardApp: LockGuardApp get() = applicationContext as LockGuardApp
```

## `app/src/main/java/com/lockguard/app/MainActivity.kt`

```kotlin
package com.lockguard.app

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lockguard.app.ui.HomeScreen
import com.lockguard.app.ui.SetupPinScreen
import com.lockguard.app.ui.UnlockScreen
import com.lockguard.core.designsystem.LockGuardTheme
import com.lockguard.feature.auth.VerifyResult
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val unlocked = mutableStateOf(false)
    private var stoppedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        unlocked.value = savedInstanceState?.getBoolean(KEY_UNLOCKED) ?: false
        stoppedAt = savedInstanceState?.getLong(KEY_STOPPED_AT) ?: 0L
        val app = lockGuardApp
        setContent {
            LockGuardTheme {
                val hasPin by app.pinRepository.hasPin.collectAsStateWithLifecycle(initialValue = null)
                when (hasPin) {
                    null -> Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) }
                    false -> SetupPinScreen(onPinChosen = { pin ->
                        app.pinRepository.setPin(pin)
                        unlocked.value = true
                    })
                    true -> if (unlocked.value) HomeScreen(app) else Gate { unlocked.value = true }
                }
            }
        }
    }

    @Composable
    private fun Gate(onUnlocked: () -> Unit) {
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        val canUseBiometric = BiometricAuthenticator.availability(this) == BiometricAvailability.AVAILABLE
        val showBiometric = {
            BiometricAuthenticator.authenticate(this, "Unlock LockGuard", null, onSuccess = onUnlocked)
        }
        LaunchedEffect(Unit) { if (canUseBiometric) showBiometric() }
        UnlockScreen(
            title = "LockGuard",
            subtitle = "Enter your PIN to manage protected apps",
            icon = null,
            error = error,
            biometricAvailable = canUseBiometric,
            onPin = { pin ->
                scope.launch {
                    when (val r = lockGuardApp.pinRepository.verify(pin)) {
                        VerifyResult.Success, VerifyResult.NoPin -> onUnlocked()
                        is VerifyResult.Wrong -> error = "Wrong PIN. ${r.attemptsLeft} attempts left."
                        is VerifyResult.LockedOut -> error = "Too many attempts. Try again in ${(r.remainingMs + 999) / 1000}s."
                    }
                }
            },
            onBiometric = { showBiometric() },
        )
    }

    override fun onStart() {
        super.onStart()
        // Short grace period so granting a permission in Settings doesn't force a re-unlock.
        if (unlocked.value && stoppedAt > 0 && SystemClock.elapsedRealtime() - stoppedAt > RELOCK_AFTER_MS) {
            unlocked.value = false
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_UNLOCKED, unlocked.value)
        outState.putLong(KEY_STOPPED_AT, stoppedAt)
    }

    private companion object {
        const val KEY_UNLOCKED = "unlocked"
        const val KEY_STOPPED_AT = "stopped_at"
        const val RELOCK_AFTER_MS = 60_000L
    }
}
```

## `app/src/main/java/com/lockguard/app/ui/HomeScreen.kt`

```kotlin
package com.lockguard.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lockguard.app.LockGuardApp
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import com.lockguard.feature.discovery.AppDiscovery
import com.lockguard.feature.discovery.InstalledApp
import com.lockguard.feature.monitoring.AppMonitorService
import com.lockguard.feature.permissions.PermissionChecker
import com.lockguard.feature.permissions.PermissionSettings
import com.lockguard.feature.permissions.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(app: LockGuardApp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var permissions by remember { mutableStateOf(PermissionChecker.check(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { permissions = PermissionChecker.check(context) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissions = PermissionChecker.check(context)
    }

    val locked by app.lockedAppsRepository.lockedApps.collectAsStateWithLifecycle(initialValue = emptySet())
    val enabled by app.lockedAppsRepository.protectionEnabled.collectAsStateWithLifecycle(initialValue = null)
    val running by AppMonitorService.running.collectAsStateWithLifecycle()
    val apps by produceState<List<InstalledApp>?>(null) {
        value = withContext(Dispatchers.IO) { app.discovery.launchableApps() }
    }
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(enabled, permissions.coreGranted) {
        when (enabled) {
            true -> if (permissions.coreGranted) AppMonitorService.start(context)
            false -> AppMonitorService.stop(context)
            null -> Unit
        }
    }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("LockGuard") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                ProtectionCard(
                    enabled = enabled == true,
                    running = running,
                    canEnable = permissions.coreGranted,
                    lockedCount = locked.size,
                    biometric = BiometricAuthenticator.availability(context),
                    onToggle = { on -> scope.launch { app.lockedAppsRepository.setProtectionEnabled(on) } },
                )
            }
            if (!permissions.allGranted) {
                item {
                    PermissionsCard(
                        status = permissions,
                        onUsage = { PermissionSettings.openUsageAccess(context) },
                        onOverlay = { PermissionSettings.openOverlay(context) },
                        onNotifications = {
                            if (AndroidCompat.needsNotificationRuntimePermission) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionSettings.openNotificationSettings(context)
                            }
                        },
                        onBattery = { PermissionSettings.openBattery(context) },
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Search apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
            val list = apps
            when {
                list == null -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    val filtered = list.filter {
                        query.isBlank() || it.label.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                    }.sortedByDescending { it.packageName in locked }
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "No apps match \"$query\".",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                    items(filtered, key = { it.packageName }) { item ->
                        val isLocked = item.packageName in locked
                        AppRow(item, isLocked, app.discovery) { lock ->
                            scope.launch { app.lockedAppsRepository.setLocked(item.packageName, lock) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProtectionCard(
    enabled: Boolean,
    running: Boolean,
    canEnable: Boolean,
    lockedCount: Int,
    biometric: BiometricAvailability,
    onToggle: (Boolean) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("App protection", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when {
                            !canEnable -> "Grant the permissions below to turn this on."
                            enabled && running -> "On · $lockedCount app${if (lockedCount == 1) "" else "s"} protected"
                            enabled -> "Starting…"
                            else -> "Off"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(checked = enabled && canEnable, onCheckedChange = onToggle, enabled = canEnable)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                when (biometric) {
                    BiometricAvailability.AVAILABLE -> "Fingerprint or face unlock is available."
                    BiometricAvailability.NOT_ENROLLED -> "Add a fingerprint or face in system Settings to unlock faster."
                    else -> "Biometric unlock isn't available on this device. Your PIN is used instead."
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun PermissionsCard(
    status: PermissionStatus,
    onUsage: () -> Unit,
    onOverlay: () -> Unit,
    onNotifications: () -> Unit,
    onBattery: () -> Unit,
) {
    Card {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                "Permissions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            PermissionRow("Usage access", "Required: tells LockGuard which app is open.", status.usageAccess, onUsage)
            PermissionRow("Display over other apps", "Required: lets the lock screen appear on top.", status.overlay, onOverlay)
            PermissionRow("Notifications", "Shows that protection is running.", status.notifications, onNotifications)
            PermissionRow("Unrestricted battery", "Stops the system from pausing protection.", status.batteryUnrestricted, onBattery)
        }
    }
}

@Composable
private fun PermissionRow(title: String, description: String, granted: Boolean, onGrant: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = {
            Icon(
                if (granted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = if (granted) "Granted" else "Not granted",
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        },
        trailingContent = { if (!granted) FilledTonalButton(onClick = onGrant) { Text("Grant") } },
    )
}

@Composable
private fun AppRow(item: InstalledApp, isLocked: Boolean, discovery: AppDiscovery, onToggle: (Boolean) -> Unit) {
    val icon by produceState<ImageBitmap?>(null, item.packageName) {
        value = withContext(Dispatchers.IO) { discovery.iconFor(item.packageName)?.toBitmap(96, 96)?.asImageBitmap() }
    }
    ListItem(
        headlineContent = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text(item.packageName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingContent = {
            val bmp = icon
            if (bmp != null) Image(bmp, contentDescription = null, modifier = Modifier.size(40.dp))
            else Spacer(Modifier.width(40.dp))
        },
        trailingContent = { Switch(checked = isLocked, onCheckedChange = onToggle) },
        modifier = Modifier.clickable { onToggle(!isLocked) },
    )
}
```

## `app/src/main/java/com/lockguard/app/ui/SetupPinScreen.kt`

```kotlin
package com.lockguard.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lockguard.core.designsystem.PinEntry
import kotlinx.coroutines.launch

@Composable
fun SetupPinScreen(onPinChosen: suspend (String) -> Unit) {
    var first by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(8.dp))
            Text("Welcome to LockGuard", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            key(first) {
                PinEntry(
                    title = if (first == null) "Create a PIN" else "Confirm your PIN",
                    subtitle = if (first == null) "4 to 8 digits. You'll use it to unlock protected apps." else "Enter the same PIN again.",
                    error = error,
                    onSubmit = { pin ->
                        val chosen = first
                        when {
                            chosen == null -> { first = pin; error = null }
                            chosen == pin -> scope.launch { onPinChosen(pin) }
                            else -> { first = null; error = "PINs didn't match. Start again." }
                        }
                    },
                )
            }
        }
    }
}
```

## `app/src/main/java/com/lockguard/app/ui/UnlockScreen.kt`

```kotlin
package com.lockguard.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.lockguard.core.designsystem.PinEntry

@Composable
fun UnlockScreen(
    title: String,
    subtitle: String?,
    icon: ImageBitmap?,
    error: String?,
    biometricAvailable: Boolean,
    onPin: (String) -> Unit,
    onBiometric: () -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(64.dp))
            } else {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            PinEntry(
                title = title,
                subtitle = subtitle,
                error = error,
                onSubmit = onPin,
                leftKey = if (biometricAvailable) {
                    {
                        IconButton(onClick = onBiometric) {
                            Icon(Icons.Filled.Face, contentDescription = "Use biometric unlock")
                        }
                    }
                } else null,
            )
        }
    }
}
```

## `app/src/main/res/drawable/ic_launcher_foreground.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- Shackle -->
    <path
        android:fillColor="#00000000"
        android:strokeColor="#FFFFFF"
        android:strokeWidth="6"
        android:pathData="M42,50 L42,42 A12,12 0 0,1 66,42 L66,50" />
    <!-- Body -->
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M36,50 L72,50 A4,4 0 0,1 76,54 L76,74 A4,4 0 0,1 72,78 L36,78 A4,4 0 0,1 32,74 L32,54 A4,4 0 0,1 36,50 Z" />
    <path
        android:fillColor="#3949AB"
        android:pathData="M54,58 A4,4 0 1,1 53.99,58 Z M52,63 L56,63 L56,70 L52,70 Z" />
</vector>
```

## `app/src/main/res/mipmap-anydpi/ic_launcher.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

## `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="ic_launcher_background">#3949AB</color>
</resources>
```

## `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">LockGuard</string>
</resources>
```

## `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.LockGuard" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

## `app/src/main/res/xml/data_extraction_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Never back up or transfer the PIN hash or lock settings. -->
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="root" />
        <exclude domain="file" />
        <exclude domain="database" />
        <exclude domain="sharedpref" />
    </cloud-backup>
    <device-transfer>
        <exclude domain="root" />
        <exclude domain="file" />
        <exclude domain="database" />
        <exclude domain="sharedpref" />
    </device-transfer>
</data-extraction-rules>
```
