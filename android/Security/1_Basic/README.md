# Android Security – Basics

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. Android Security Fundamentals

Android security protects applications, user data, and system resources from unauthorized access and attacks.

### Key Security Principles

**1. Application Sandbox**

- Each Android application runs in an isolated environment.
- Applications have their own Linux UID.
- One application cannot directly access another application's private data.

**2. Permission Model**

- Applications must request permissions to access sensitive resources.
- Examples: Camera, Location, Contacts and Microphone.
- Follow the principle of least privilege.

**3. Data Protection**

- Avoid storing sensitive information in plain text.
- Use Android Keystore for cryptographic key management.
- Encrypt sensitive local data when required.

**4. Secure Communication**

- Use HTTPS instead of HTTP.
- Follow TLS certificate validation.
- Consider certificate pinning for specific high-security requirements.

**5. Application Integrity**

- Use Play Integrity API when appropriate.
- Protect sensitive application operations.
- Avoid exposing API keys and secrets in application code.

## 2. Android Permissions

Android permissions control access to sensitive device features and user data.

### Types of Permissions

| Permission Type | Description | Examples |
|---|---|---|
| Normal | Automatically granted at installation | INTERNET, ACCESS_NETWORK_STATE |
| Dangerous | Requires runtime user approval | CAMERA, LOCATION, CONTACTS |
| Special | Requires special user approval, usually through Settings | MANAGE_EXTERNAL_STORAGE, SYSTEM_ALERT_WINDOW |

### Declare Permission in AndroidManifest.xml

```xml
<uses-permission
    android:name="android.permission.CAMERA" />

<uses-permission
    android:name="android.permission.INTERNET" />
```

### Request Runtime Permission Using Kotlin

```kotlin
private val requestCamera =
    registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {
            // Open camera
        } else {
            // Handle permission denial
        }
    }

// Request permission
requestCamera.launch(
    Manifest.permission.CAMERA
)
```

### Important Permission Best Practices

- Request permissions only when needed.
- Explain why the application needs permission.
- Handle permission denial gracefully.
- Do not repeatedly request denied permissions.
- Check permission status before accessing protected resources.
- Follow Android version-specific permission requirements.

## 3. AndroidManifest Security

`AndroidManifest.xml` defines application components, permissions, and important application configurations.

Incorrect configuration can expose application components to unauthorized access.

### 1. Component Export Security

The `android:exported` attribute controls whether other applications can launch an Activity, Service, or interact with a Receiver.

```xml
<activity
    android:name=".MainActivity"
    android:exported="false" />
```

**Important:**
- Use `false` when external applications do not need access.
- Use `true` only when external access is intentionally required.
- Components with intent filters must explicitly declare `android:exported` on Android 12 and above.

### 2. Provider Security

Restrict access to ContentProviders.

```xml
<provider
    android:name=".MyProvider"
    android:authorities="${applicationId}.provider"
    android:exported="false" />
```

Use permissions and URI grants when external sharing is required.

### 3. Deep Link Security

Validate incoming deep links and avoid trusting external intent data.

```xml
<intent-filter android:autoVerify="true">

    <action android:name="android.intent.action.VIEW" />

    <category android:name="android.intent.category.DEFAULT" />

    <category android:name="android.intent.category.BROWSABLE" />

    <data
        android