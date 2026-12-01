# Android Security – App Security

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. ProGuard and R8

**R8** is the Android code shrinker and optimizer used by the Android Gradle Plugin.

It helps reduce application size and makes reverse engineering more difficult through code shrinking, optimization, and obfuscation.

### Key Features

- Code shrinking – Removes unused code.
- Code optimization – Optimizes application code.
- Obfuscation – Renames classes, methods, and fields.
- Resource shrinking – Removes unused resources.

### R8 Configuration

In `build.gradle.kts`:

```kotlin
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }
}
```

### Example ProGuard Rules

**proguard-rules.pro**

```proguard
# Keep model classes
-keep class com.example.model.** { *; }

# Keep annotations
-keepattributes *Annotation*

# Keep generic signatures
-keepattributes Signature

# Keep classes with native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
```

### ProGuard vs R8

| Feature | ProGuard | R8 |
|---|---|---|
| Code shrinking | Yes | Yes |
| Obfuscation | Yes | Yes |
| Optimization | Yes | Yes |
| Android default | No | Yes |
| Performance | Older tool | Optimized for Android builds |

**Interview Tip:** R8 is the default and recommended code shrinker for Android projects using the Android Gradle Plugin. ProGuard rules are still used to configure R8.

**Important:** Obfuscation makes reverse engineering harder but does not guarantee application security.

## 2. Root Detection

Root detection checks whether an Android device has elevated privileges or signs of compromise.

A rooted device may allow users or malicious applications to bypass normal Android security restrictions.

### Why Root Detection?

- Detect potentially compromised devices.
- Protect sensitive application operations.
- Reduce exposure to certain runtime attacks.
- Apply additional security policies for banking applications.

### Common Detection Techniques

1. Check for known root binaries.
2. Check for known root management applications.
3. Inspect system properties.
4. Check for suspicious writable system paths.
5. Detect known hooking or instrumentation frameworks.

### Kotlin Example

```kotlin
fun isDeviceRooted(): Boolean {

    val paths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk"
    )

    return paths.any { path ->
        File(path).exists()
    }
}
```

### Important Limitations

- Root detection can produce false positives.
- Detection techniques can be bypassed.
- No single check reliably identifies every rooted device.
- Root detection should not be the only security mechanism.

**Interview Tip:** Use multiple signals and enforce important security decisions on the backend wherever possible.

## 3. App Integrity

App integrity verifies whether an application and device meet expected security requirements.

Google provides the **Play Integrity API** to help developers assess app and device integrity.

### What Does Play Integrity Check?

Important signals include:

- App integrity – Whether the app is recognized as the expected app.
- Device integrity – Whether the device meets the requested integrity level.
- Account and licensing signals – Depending on the API response and integration.

### Play Integrity Flow

```text
Android Application
        |
        v
Request Integrity Token
        |
        v
Google Play Integrity API
        |
        v
Receive Integrity Token
        |
        v
Send Token to Backend
        |
        v
Backend Verifies Token
        |
        v
Evaluate Integrity Verdict
        |
     +--+--+
     |     |
   Valid  Invalid
     |     |
     v     v
  Allow   Reject /
  Request Restrict
```

### Kotlin Example

```kotlin
val integrityManager =
    IntegrityManagerFactory.create(context)

val request =
    IntegrityTokenRequest.builder()
        .setCloudProjectNumber(PROJECT_NUMBER)
        .build()

integrityManager.requestIntegrityToken(request)
    .addOnSuccessListener { response ->

        val integrityToken = response.token()

        // Send token to backend for verification
    }
    .addOnFailureListener { exception ->

        // Handle integrity request failure
    }
```

**Important:**

- Verify integrity tokens on your backend.
- Do not trust a client-side integrity result alone.
- Apply security policies based on backend verification.
- Handle API failures gracefully.

## 4. Secure Logging

Secure logging prevents sensitive information from being exposed through application logs.

### What Should Never Be Logged?

- Passwords.
- Access tokens.
- Refresh tokens.
- API keys.
- Credit card information.
- Personal identification information.
- Sensitive user information.

### Unsafe Logging

```kotlin
Log.d("API", "Access Token: $accessToken")
```

This can expose authentication credentials through logs.

### Safer Logging Approach

```kotlin
object SecureLogger {

    private const val TAG = "Android