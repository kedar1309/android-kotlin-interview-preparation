<img src="images/Android Token Refresh Flow Guide.png"
alt="Retrofit Android Infographic and README LinkedIn Post"
width="900"/>

# Authentication Token Refresh – Android (Kotlin + Retrofit + OkHttp)

## 1. What is Authentication Token Refresh?

Authentication Token Refresh is a mechanism used to obtain a new access token when the existing access token expires.

Instead of asking users to log in again, the application uses a refresh token to request a new access token from the authentication server.

This process allows users to continue using the application without interruption.

### Why do we need Token Refresh?

- Access tokens have a limited lifetime.
- Expired tokens result in `401 Unauthorized` responses.
- Users should not need to log in repeatedly.
- Refresh tokens allow applications to obtain new access tokens securely.
- API requests can be retried automatically after refreshing the token.

## 2. Access Token vs Refresh Token

| Feature | Access Token | Refresh Token |
|---|---|---|
| Purpose | Access protected APIs | Obtain a new access token |
| Lifetime | Short-lived | Usually longer-lived |
| Usage | Sent with API requests | Sent to refresh endpoint |
| Storage | Secure storage | Secure storage |
| Expiration | Yes | Yes |
| Security | Must be protected | Requires especially careful protection |

**Important:** Refresh tokens should only be sent to the authentication endpoint, never attached to every API request.

## 3. Token Refresh Flow

```text
       Android Application
               |
               |
       API Request
               |
               v
      Add Access Token
               |
               v
          API Server
               |
               v
      Is Token Valid?
               |
         +-----+-----+
         |           |
        YES          NO
         |           |
         v           v
      200 OK     401 Unauthorized
         |           |
         |           v
         |      Authenticator
         |           |
         |           v
         |     Refresh Token API
         |           |
         |           v
         |     Receive New Token
         |           |
         |           v
         |      Save New Token
         |           |
         |           v
         |      Retry Original
         |         Request
         |           |
         |           v
         |         200 OK
         |
         v
       Success
```

## 4. Key Components

| Component | Responsibility |
|---|---|
| AuthInterceptor | Adds access token to outgoing requests |
| Authenticator | Handles 401 responses and refreshes tokens |
| TokenStore | Securely stores access and refresh tokens |
| AuthApi | Defines refresh-token endpoint |
| Retrofit | Handles API communication |
| OkHttp | Handles HTTP requests and authentication retries |

### Interceptor vs Authenticator

**Interceptor**
- Executes before the request reaches the server.
- Adds Authorization headers.
- Can add common headers and logging.

**Authenticator**
- Executes when the server responds with `401 Unauthorized`.
- Attempts to obtain a new access token.
- Retries the original request with the new token.
- Returns null if authentication cannot be recovered.

## 5. Token Model

```kotlin
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long
)

data class RefreshTokenRequest(
    val refreshToken: String
)
```

Actual property names should match the backend API response.

## 6. TokenStore

TokenStore provides a single abstraction for reading and updating authentication credentials.

```kotlin
interface TokenStore {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?

    fun saveTokens(
        accessToken: String,
        refreshToken: String
    )

    fun clearTokens()
}
```

Implementation considerations:

- Use AndroidX Security Crypto where supported, or an appropriate secure storage solution.
- Use encrypted storage for sensitive credentials.
- Avoid logging tokens.
- Clear credentials when the session is invalidated.
- Keep token updates atomic where possible.

## 7. Create Auth API

The refresh endpoint is responsible for generating a new access token.

```kotlin
interface AuthApi {

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): TokenResponse
}
```

The endpoint and request format depend on your backend implementation.

## 8. AuthInterceptor – Add Access Token

The interceptor adds the access token to every authenticated API request.

```kotlin
class AuthInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val token = tokenStore.getAccessToken()

        val request = chain.request()
            .newBuilder()
            .apply {
                if (!token.isNullOrBlank()) {
                    header(
                        "Authorization",
                        "Bearer $token"
                    )
                }
            }
            .build()

        return chain.proceed(request)
    }
}
```

## 9. Authenticator – Refresh Expired Token

OkHttp Authenticator handles authentication challenges.

Important requirements:
- Prevent infinite retry loops.
- Avoid refreshing the same expired token multiple times.
- Handle simultaneous 401 responses.
- Return null when refresh fails.

```kotlin
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authApi: AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {

        // Prevent infinite authentication retries.
        if (responseCount(response) >= 2) {
            return null
        }

        val failedToken = response.request
            .header("Authorization")
            ?.removePrefix("Bearer ")

        synchronized(lock) {

            val currentToken =
                tokenStore.getAccessToken()

            // Another request may have already refreshed the token.
            if (!currentToken.isNullOrBlank() &&
                currentToken != failedToken
            ) {
                return response.request.newBuilder()
                    .header(
                        "Authorization",
                        "Bearer $currentToken"
                    )
                    .build()
            }

            val refreshToken =
                tokenStore.getRefreshToken()
                    ?: return null

            return try {
                // Blocking bridge because Authenticator is synchronous.
                val tokenResponse = runBlocking {
                    authApi.refreshToken(
                        RefreshTokenRequest(refreshToken)
                    )
                }

                // Save both tokens atomically.
                tokenStore.saveTokens(
                    accessToken =
                        tokenResponse.accessToken,
                    refreshToken =
                        tokenResponse.refreshToken
                )

                response.request.newBuilder()
                    .header(
                        "Authorization",
                        "Bearer ${tokenResponse.accessToken}"
                    )
                    .build()

            } catch (e: Exception) {
                tokenStore.clearTokens()
                null
            }
        }
    }

    private fun responseCount(
        response: Response
    ): Int {
        var count = 1
        var prior = response.priorResponse

        while (prior != null) {
            count++
            prior = prior.priorResponse
        }

        return count
    }
}
```

**Important:** The AuthApi used by the Authenticator must use a separate OkHttp client without the same Authenticator. Otherwise, refresh failures can cause recursive authentication attempts.

The example uses a synchronized blocking refresh for simplicity. For production applications, carefully consider blocking behavior, timeout policies, cancellation, and refresh-token rotation.

## 10. Configure OkHttp Client

Connect the interceptor and authenticator.

```kotlin
val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(
        AuthInterceptor(tokenStore)
    )
    .authenticator(
        TokenAuthenticator(
            tokenStore,
            authApi
        )
    )
    .build()
```

Use a separate authentication client for the refresh API.

## 11. Configure Retrofit

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

Create API services using:

```kotlin
val apiService =
    retrofit.create(ApiService::class.java)
```

## 12. Handling Multiple Simultaneous API Requests

This is one of the most important interview topics.

### Problem Scenario

Imagine the application makes five API requests simultaneously.

All five requests use an expired access token.

```text
Request 1 ---- 401
Request 2 ---- 401
Request 3 ---- 401
Request 4 ---- 401
Request 5 ---- 401
```

Without synchronization, each request might independently call the refresh API.

This creates:
- Multiple refresh API calls.
- Race conditions.
- Possible refresh-token rotation failures.
- Inconsistent token storage.
- Unnecessary network traffic.

### Solution: Synchronization + Token Comparison

Use a shared synchronization mechanism.

```text
Request 1 ---- 401
Request 2 ---- 401
Request 3 ---- 401
Request 4 ---- 401
Request 5 ---- 401
                   |
                   v
             Synchronization
                   |
                   v
           Request 1 Refreshes
                   |
                   v
             New Token Saved
                   |
          +--------+--------+
          |        |        |
          v        v        v
       Request 2 Request 3 Request 4
       Uses New   Uses New   Uses New
       Token      Token      Token
```

The key logic is:

```kotlin
synchronized(lock) {

    val currentToken =
        tokenStore.getAccessToken()

    if (currentToken != failedToken) {
        // Another request already refreshed the token.
        // Reuse the latest access token.
    } else {
        // Refresh the token only once.
    }
}
```

This prevents multiple refresh calls for the same expired token within the shared authenticator instance.

## 13. Important Production Considerations

1. **Separate Refresh Client:** Avoid using the same authenticator for the refresh endpoint.

2. **Token Rotation:** Save the new access and refresh tokens together.

3. **Retry Limit:** Never retry indefinitely.

4. **Secure Storage:** Protect access and refresh tokens.

5. **Refresh Failure:** Clear the session and initiate the appropriate logout flow when refresh is permanently rejected.

6. **Concurrency:** Use a shared lock or a single-flight refresh mechanism.

7. **Timeouts:** Configure appropriate connection, read, and call timeouts.

8. **Error Handling:** Distinguish network errors, server errors, and invalid refresh credentials.

9. **Multi-Process Apps:** An in-memory synchronization lock does not coordinate different Android processes.

10. **Cancellation:** Avoid allowing one cancelled API request to cancel a refresh needed by other requests.

## 14. Common Interview Questions

### Q1. What is the difference between Interceptor and Authenticator?

Interceptor modifies requests before execution. Authenticator handles authentication challenges, such as HTTP 401, and can return a new request with updated credentials.

### Q2. Why should we use Authenticator instead of Interceptor for token refresh?

Authenticator is specifically designed for HTTP authentication challenges. It provides a natural mechanism for retrying a request after authentication recovery.

### Q3. How do you handle five simultaneous 401 responses?

Use synchronization and compare the failed request's token with the latest stored token. Only the first request refreshes the token; subsequent requests reuse the updated token.

### Q4. What happens if the refresh token also expires?

The refresh API fails. The application should invalidate the session, clear credentials, and navigate the user to login.

### Q5. How do you prevent infinite retry loops?

Track the response chain and limit authentication retries. Return null when the retry limit is reached.

### Q6. Why is runBlocking used inside Authenticator?

OkHttp's Authenticator API is synchronous, whereas Retrofit's refresh endpoint can be a suspend function. `runBlocking` bridges the synchronous and coroutine APIs.

However, it blocks the calling thread, so production implementations must account for this behavior.

### Q7. What if the backend rotates refresh tokens?

Persist the newly returned access token and refresh token together. Never continue using the old refresh token after successful rotation.

## 15. Key Takeaways

- AuthInterceptor adds the access token to requests.
- Authenticator handles 401 authentication challenges.
- Refresh API generates new access tokens.
- TokenStore securely manages credentials.
- Synchronization prevents duplicate refresh operations.
- Token comparison prevents unnecessary refresh calls.
- Retry limits prevent infinite authentication loops.
- Refresh failure should be handled with proper session invalidation.

**Remember:**

```text
Interceptor   = Add Access Token
Authenticator = Handle 401
Refresh API   = Generate New Token
TokenStore    = Save Tokens
Retry         = Execute Original Request Again
```

**Interview Tip:** Be prepared to explain how you handle 10 simultaneous API requests returning 401. The important concepts are synchronization, token comparison, refresh-token rotation, and retry prevention.