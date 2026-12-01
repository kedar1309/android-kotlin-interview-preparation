# Android Security – Authentication

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. OAuth 2.0

**OAuth 2.0** is an authorization framework that allows applications to access protected resources without directly handling the user's password.

It is commonly used for:
- Google Sign-In.
- Social login.
- Banking applications.
- Third-party API access.
- Secure mobile application authentication flows.

### Important Components

| Component | Description |
|---|---|
| Resource Owner | User |
| Client | Android application |
| Authorization Server | Issues access tokens |
| Resource Server | Hosts protected APIs |

### Authorization Code Flow with PKCE

PKCE (Proof Key for Code Exchange) adds protection against authorization code interception.

**Flow:**

```text
Android Application
       |
       v
Authorization Request
       |
       v
Authorization Server
       |
       v
User Login & Consent
       |
       v
Authorization Code
       |
       v
Android Application
       |
       v
Exchange Code + Code Verifier
       |
       v
Access Token + Refresh Token
       |
       v
Call Protected API
```

### Important OAuth Concepts

- Authorization Code Flow: Recommended for native mobile applications.
- PKCE: Protects authorization code exchange.
- Access Token: Used to access protected resources.
- Refresh Token: Used to obtain new access tokens.
- Scope: Defines the permissions requested.

**Interview Tip:** For Android applications, use Authorization Code Flow with PKCE rather than embedding client secrets in the application.

## 2. JWT (JSON Web Token)

JWT is a compact, URL-safe token format used to securely transmit claims between parties.

It is commonly used for authentication and authorization.

### JWT Structure

A JWT consists of three parts:

```text
Header.Payload.Signature
```

Example:

```text
xxxxx.yyyyy.zzzzz
```

### 1. Header

Contains token type and signing algorithm.

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

### 2. Payload

Contains claims such as user ID, role, and expiration.

```json
{
  "sub": "12345",
  "role": "admin",
  "exp": 1790000000
}
```

### 3. Signature

Verifies that the token has not been modified and was signed using the expected key.

### JWT Flow

```text
User Login
    |
    v
Authentication Server
    |
    v
Generate JWT
    |
    v
Android Application
    |
    v
Store Token Securely
    |
    v
Send Token with API Request
    |
    v
Server Validates Signature
    |
    v
Access Granted / Denied
```

### Important JWT Claims

| Claim | Description |
|---|---|
| sub | Subject / User ID |
| iss | Issuer |
| aud | Intended audience |
| exp | Expiration time |
| iat | Issued at |
| nbf | Not valid before |
| jti | Unique token identifier |

**Important Interview Points:**

- JWT is Base64URL encoded, not encrypted by default.
- Anyone possessing a JWT can generally decode its header and payload.
- Never store passwords or sensitive information in JWT payloads.
- Always validate signature, issuer, audience, and expiration on the server.
- Use HTTPS for token transmission.

## 3. Access Token vs Refresh Token

Access tokens and refresh tokens are used to maintain authenticated sessions.

### Access Token

A short-lived token used to access protected APIs.

**Characteristics:**
- Short expiration time.
- Sent with API requests.
- Usually passed in the Authorization header.
- Used for authentication and authorization at the API.

### Refresh Token

A longer-lived credential used to obtain a new access token without requiring the user to log in again.

**Characteristics:**
- Longer lifetime.
- Should be stored securely.
- Used only with the authorization server.
- Should support rotation and revocation where applicable.

### Comparison

| Feature | Access Token | Refresh Token |
|---|---|---|
| Purpose | Access APIs | Obtain new access token |
| Lifetime | Short | Longer |
| Usage | Every protected API call | When access token expires |
| Storage | Secure storage | Secure storage |
| Sent to | Resource server | Authorization server |
| Rotation | Usually renewed | Should be rotated when supported |

### Token Refresh Flow

```text
Android Application
       |
       v
   API Request
       |
       v
  Access Token
