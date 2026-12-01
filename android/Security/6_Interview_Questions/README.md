# Android Security – Interview Questions

## 1. Android Security Fundamentals

**Q1. What is Android Application Sandbox?**

Android runs applications in isolated environments with separate Linux UIDs, preventing applications from directly accessing each other's private data.

**Q2. What is the Principle of Least Privilege?**

An application should request only the permissions and access required to perform its functionality.

**Q3. What are the different Android permission types?**

- Normal permissions.
- Dangerous permissions.
- Signature permissions.
- Special permissions.

**Q4. How do you secure Android components?**

- Set `android:exported` appropriately.
- Protect sensitive components with permissions.
- Validate incoming Intents.
- Avoid exposing unnecessary components.

**Q5. What is AndroidManifest security?**

It involves configuring application permissions, exported components, backup behavior, network security, and component access.

---

## 2. Secure Data Storage

**Q6. Why should we not store tokens in plain SharedPreferences?**

Plain SharedPreferences does not encrypt stored values. Sensitive information can be exposed if application data is compromised.

**Q7. What is Android Keystore?**

Android Keystore securely generates and manages cryptographic keys. It can provide hardware-backed protection when supported by the device.

**Q8. What is EncryptedSharedPreferences?**

An AndroidX Security Crypto API designed to encrypt SharedPreferences keys and values. It is deprecated in AndroidX Security Crypto 1.1.0, so understand it mainly for legacy applications.

**Q9. How do you securely store access and refresh tokens?**

- Generate or manage encryption keys using Android Keystore.
- Encrypt sensitive token data.
- Store encrypted values in private application storage.
- Avoid logging tokens.
- Clear credentials during logout.

**Q10. What is AES-GCM?**

AES-GCM is an authenticated encryption algorithm that provides confidentiality and integrity.

**Q11. What is an Initialization Vector (IV)?**

An IV is an input used by a cryptographic algorithm. For AES-GCM, a unique IV must be used with each encryption operation under the same key.

**Q12. What happens to Android Keystore keys after application uninstall?**

Application-specific Keystore keys are generally removed when the application is uninstalled. Do not assume they can be recovered after reinstalling.

---

## 3. Network Security

**Q13. What is HTTPS?**

HTTPS is HTTP communication protected using TLS encryption.

**Q14. What is TLS?**

Transport Layer Security protects network communication by providing encryption, integrity, and server authentication.

**Q15. What is a Man-in-the-Middle (MITM) attack?**

An attacker intercepts communication between a client and server, potentially reading or modifying transmitted information.

**Q16. What is SSL Pinning?**

SSL pinning restricts accepted server certificates or public keys to known pins, adding protection against certain MITM attacks.

**Q17. How do you implement SSL Pinning in Android?**

Using OkHttp's `CertificatePinner`.

```kotlin
val