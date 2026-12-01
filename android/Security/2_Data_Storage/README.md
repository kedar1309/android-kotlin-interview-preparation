# Android Security – Secure Data Storage

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. EncryptedSharedPreferences

`EncryptedSharedPreferences` is an AndroidX Security Crypto API that encrypts SharedPreferences keys and values.

It was designed to securely store small, sensitive key-value data.

**Use cases:**
- Access tokens.
- Refresh tokens.
- User preferences containing sensitive information.
- Small application secrets.

### Important Note

`EncryptedSharedPreferences` was deprecated in AndroidX Security Crypto 1.1.0.

For interview preparation, understand its purpose and legacy implementation, but avoid choosing it for new projects without evaluating current alternatives.

### Legacy Kotlin Example

```kotlin
val masterKey = MasterKey.Builder(context)
    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
    .build()

val sharedPreferences =
    EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

// Store token
sharedPreferences.edit()
    .putString("access_token", token)
    .apply()

// Retrieve token
val token = sharedPreferences.getString(
    "access_token",
    null
)
```

**Interview Tip:** Never store sensitive tokens in plain SharedPreferences.

## 2. Android Keystore

Android Keystore is a secure system for generating, storing, and managing cryptographic keys.

It helps prevent secret key material from being extracted from the application process.

### Key Features

- Secure cryptographic key storage.
- Key generation and management.
- Encryption and decryption operations.
- Digital signatures.
- Optional hardware-backed protection.
- User authentication requirements for key usage.

### How Android Keystore Works

```text
       Android Application
               |
               v
       Request Encryption
               |
               v
        Android Keystore
               |
               v
        Secure Key Storage
               |
               v
        Encryption / Decryption
               |
               v
          Encrypted Data
```

### Kotlin Example – Generate AES Key

```kotlin
fun generateSecretKey() {

    val keyGenerator = KeyGenerator.getInstance(
        KeyProperties.KEY_ALGORITHM_AES,
        "AndroidKeyStore"
    )

    val keySpec = KeyGenParameterSpec.Builder(
        "app_secret_key",
        KeyProperties.PURPOSE_ENCRYPT or
            KeyProperties.PURPOSE_DECRYPT
    )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(
            KeyProperties.ENCRYPTION_PADDING_NONE
        )
        .setKeySize(256)
        .build()

    keyGenerator.init(keySpec)
    keyGenerator.generateKey()
}
```

### Retrieve Key from Android Keystore

```kotlin
fun getSecretKey(): SecretKey {

    val keyStore = KeyStore.getInstance(
        "AndroidKeyStore"
    ).apply {
        load(null)
    }

    return keyStore.getKey(
        "app_secret_key",
        null
    ) as SecretKey
}
```

### Encrypt Data Using AES-GCM

```kotlin
fun encryptData(
    plainText: String,
    secretKey: SecretKey
): Pair<ByteArray, ByteArray> {

    val cipher = Cipher.getInstance(
        "AES/GCM/NoPadding"
    )

    cipher.init(
        Cipher.ENCRYPT_MODE,
        secretKey
    )

    val encryptedData = cipher.doFinal(
        plainText.toByteArray(Charsets.UTF_8)
    )

    return Pair(
        encryptedData,
        cipher.iv
    )
}
```

### Decrypt Data

```kotlin
fun decryptData(
    encryptedData: ByteArray,
    iv: ByteArray,
    secretKey: SecretKey
): String {

    val cipher = Cipher.getInstance(
        "AES/GCM/NoPadding"
    )

    val spec = GCMParameterSpec(128, iv)

    cipher.init(
        Cipher.DECRYPT_MODE,
        secretKey,
        spec
    )

    return String(
        cipher.doFinal(encryptedData),
        Charsets.UTF_8
    )
}
```

**Important:**
- Never hardcode encryption keys.
- Never store encryption keys alongside encrypted data.
- Store the IV with the ciphertext.
- Never reuse a GCM IV with the same key.
- Use authenticated encryption such as AES-GCM.
- Hardware-backed key storage depends on device capabilities.

## 3. Secure Local Storage

Secure Local Storage means protecting sensitive application data stored on the device.

Choose the storage mechanism based on the data type and security requirements.

### Common Storage Options

| Storage | Recommended Usage |
|---|---|
| DataStore | Application preferences |
| SharedPreferences | Non-sensitive key-value data |
| Android Keystore | Cryptographic keys |
| Encrypted Files | Sensitive file data |
| Room | Structured local database |
| SQLCipher | Encrypted SQLite database |

### 1. Secure Token Storage

- Avoid plain-text token storage.
- Use cryptographic keys managed by Android Keystore.
- Encrypt sensitive values before persisting them.
- Implement token expiration and refresh mechanisms.
- Clear credentials during logout.

### 2. Secure Database Storage

For sensitive database information:

- Use encrypted database solutions such as SQLCipher.
- Protect database encryption keys using Android Keystore.
- Avoid storing encryption keys in the database itself.
- Apply proper database access controls.

### 3. Secure File Storage

- Prefer internal application storage.
- Encrypt sensitive files before writing them.
- Avoid storing sensitive information in public external storage.
- Protect encryption keys separately.

## 4. EncryptedSharedPreferences vs Android Keystore

| Feature | EncryptedSharedPreferences | Android Keystore |
|---|---|---|
| Purpose | Encrypted key-value storage | Cryptographic key management |
| Stores data | Yes | No, stores keys |
| Encryption | Built-in | Provides cryptographic operations |
| Hardware-backed keys | Uses Keystore underneath | Supported when available |
| Best use | Legacy encrypted preferences | Secure key management |

## 5. Common Security Mistakes

1. Storing access tokens in plain SharedPreferences.
2. Hard