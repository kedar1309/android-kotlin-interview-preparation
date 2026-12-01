# Android Security – Network Security

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. HTTPS and TLS

**HTTPS (HTTP over TLS)** protects communication between an Android application and a server.

TLS (Transport Layer Security) provides:

- Confidentiality – Encrypts network communication.
- Integrity – Prevents undetected data modification.
- Authentication – Verifies the server's identity.

### HTTP vs HTTPS

| HTTP | HTTPS |
|---|---|
| No transport encryption | Encrypted communication |
| Data can be intercepted | Protects data in transit |
| No TLS certificate validation | Validates server certificate |
| Less secure | Recommended |

### Example – Retrofit with HTTPS

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl("https://api.example.com/")
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

**Interview Tip:** Always use HTTPS for production API communication. Avoid sending sensitive information over HTTP.

## 2. SSL Pinning

SSL Pinning (more accurately, certificate or public-key pinning) adds an additional server identity check by restricting which certificates or public keys the application trusts for a particular hostname.

It helps protect against certain Man-in-the-Middle (MITM) attacks.

### How SSL Pinning Works

```text
Android Application
        |
        v
   API Request
        |
        v
  Server Certificate
        |
        v
 Compare Against Pins
        |
     +--+--+
     |     |
   Match  No Match
     |     |
     v     v
  Connect  Reject
```

### Implement SSL Pinning using OkHttp

```kotlin
val certificatePinner = CertificatePinner.Builder()
    .add(
        "api.example.com",
        "sha256/AbCdEfGhIjKlMnOpQrStUvWxYz..."
    )
    .build()

val okHttpClient = OkHttpClient.Builder()
    .certificatePinner(certificatePinner)
    .build()
```

The example pin is a placeholder. Replace it with the actual SHA-256 SPKI pin for your server.

### Use with Retrofit

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl("https://api.example.com/")
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

### Benefits

- Adds protection against certain MITM attacks.
- Restricts accepted server identities.
- Provides additional protection for sensitive APIs.

### Important Considerations

- Maintain backup pins for certificate rotation.
- Plan pin updates before certificates expire.
- Test pinning in staging and production.
- Avoid disabling certificate validation.
- Understand the operational risk of pinning: incorrect pins can block legitimate connections.

**Interview Tip:** SSL pinning supplements normal TLS certificate validation. It does not replace it.

## 3. Certificate Validation

Certificate validation verifies whether the server's TLS certificate can be trusted.

Android's standard TLS implementation performs certificate validation automatically when using properly configured HTTPS connections.

### Important Validation Checks

**1. Certificate Chain Validation**

Checks whether the server certificate chains to a trusted Certificate Authority (CA).

**2. Certificate Expiration**

Checks whether the certificate is currently valid.

**3. Hostname Verification**

Verifies that the requested hostname matches the certificate's Subject Alternative Name (SAN).

**4. Certificate Trust**

Checks whether the certificate chain is trusted by the device's configured trust anchors.

### Certificate Validation Flow

```text
       API Server
           |
           v
    Server Certificate
           |
           v
     Certificate Chain
           |
           v
      Trusted CA?
           |
           v
    Certificate Valid?
           |
           v
     Hostname Match?
           |
       +---+---+
       |       |
      Yes      No
       |       |
       v       v
   Connection Rejected
    Allowed
```

### Android Network Security Configuration

You can configure network security policies using `network_security_config.xml`.

**res/xml/network_security_config.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>

<network-security-config>

    <base-config cleartextTrafficPermitted="false">

        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>

    </base-config>

</network-security-config>
```

Reference it in AndroidManifest.xml:

```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    android:usesCleartextTraffic="false"
    ... >
</application>
```

**Important:** Avoid custom TrustManager implementations that accept every certificate or HostnameVerifier implementations that accept every hostname.

## 4. Secure API Communication

Secure API communication combines HTTPS, certificate validation, authentication, and proper network configuration.

### Best Practices

1. Always use HTTPS.
2. Never disable certificate validation.
3. Use SSL pinning when justified by the security requirements.
4. Store tokens securely.
5. Send access tokens using the Authorization header.
6. Avoid logging sensitive API information.
7. Configure connection and read timeouts.
8. Handle network errors safely.
9. Validate API responses.
10. Keep Retrofit and OkHttp dependencies updated.

### Example – Secure OkHttp Configuration

```kotlin
val okHttpClient = OkHttpClient.Builder()

    .connectTimeout(30, TimeUnit.SECONDS)

    .readTimeout(30, TimeUnit.SECONDS)

    .writeTimeout(30, TimeUnit.SECONDS)

    .addInterceptor { chain ->

        val request = chain.request()
            .newBuilder()
            .header(
                "Authorization",
                "Bearer $accessToken"
            )
            .build()

        chain.proceed(request)
    }

    .build()
```

For production applications, obtain the access token from a secure token provider rather than hardcoding it.

### Retrofit Configuration

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl("https://api.example.com/")
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

## 5. Common Network Security Attacks

| Attack | Description |
|---|---|
| MITM Attack | Attacker intercepts communication |
| Eavesdropping | Reads sensitive network data |
| Certificate Spoofing | Uses a fraudulent certificate |
| Token Leakage | Exposes authentication tokens |
| DNS Spoofing | Redirects requests to malicious servers |

## 6. TLS vs Certificate Validation vs SSL Pinning

| Feature | HTTPS/TLS | Certificate Validation | SSL Pinning |
|---|---|---|---|
| Purpose | Encrypt communication | Verify server identity | Restrict accepted identities |
| Encryption | Yes | No, validation mechanism | No, additional identity check |
| MITM protection | Yes | Yes, through trust validation | Additional protection |
| Default Android behavior | Yes, with HTTPS | Yes | No |
| Implementation | HTTPS URL | Platform TLS | OkHttp CertificatePinner |

## 7. Important Interview Questions

1. What is HTTPS?
2. What is TLS and how does it work?
3. What is the difference between SSL and TLS?
4. What happens during a TLS handshake?
5. What is a Man-in-the-Middle attack?
6. What is SSL Pinning?
7. Why do we need SSL Pinning?
8. How do you implement SSL Pinning using OkHttp?
9. What is CertificatePinner?
10. What happens when a pinned certificate expires?
11. What is certificate chain validation?
12. What is hostname verification?
13. What is Android Network Security Configuration?
14. How do you prevent cleartext HTTP traffic?
15. How do you securely pass authentication tokens?
16. What happens if certificate validation fails?
17. What are the disadvantages of SSL Pinning?
18. How do you handle certificate rotation without breaking the application?

## 8. Key Takeaways

```text
HTTPS
    = HTTP + TLS Encryption

TLS
    = Confidentiality + Integrity + Authentication

SSL Pinning
    = Additional Server Identity Verification

Certificate Validation
    = Verify Certificate Chain + Expiry + Hostname

CertificatePinner
    = OkHttp SSL Pinning

Network Security Config
    = Android Network Security Policies

MITM Attack
    = Intercept Network Communication

Secure API Communication
    = HTTPS + TLS + Authentication + Validation
```

## 9. Real-World Android Interview Scenario

**Question: How would you secure API communication in a banking or payment Android application?**

**Answer:**

1. Use HTTPS for all API communication.
2. Rely on standard Android TLS certificate validation.
3. Implement SSL pinning when required by the security architecture.
4. Maintain backup public-key pins for certificate rotation.
5. Store access and refresh tokens securely.
6. Add authentication headers through OkHttp interceptors.
7. Configure appropriate network timeouts.
8. Avoid logging sensitive information.
9. Handle certificate validation failures safely.
10. Monitor and update networking dependencies.

### Architecture

```text
       Jetpack Compose UI
               |
               v
          ViewModel
               |
               v
           Repository
               |
               v
            Retrofit
               |
               v
         OkHttp Client
               |
        +------+------+
        |             |
        v             v
   TLS Validation  SSL Pinning
        |             |
        +------+------+
               |
               v
          Secure API
```

## 10. Interview Preparation Priority

| Topic | Priority |
|---|---|
| HTTPS and TLS | High |
| SSL Pinning | High |
| Certificate Validation | High |
| MITM Attacks | High |
| OkHttp CertificatePinner | High |
| Network Security Config | High |
| Certificate Rotation | Medium |
| Secure API Communication | High |

**Final Thought:**

Secure Android networking requires more than simply using HTTPS. Understand TLS, certificate validation, SSL pinning, token protection, and secure OkHttp/Retrofit configuration. Be prepared to explain how these concepts work together in a real-world Android application.