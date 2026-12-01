# Design a Robust Networking Layer – Android (Kotlin)

<img src="images/Android Robust Networking Layer Guide.png"
alt="Android Robust Networking Layer Architecture Guide"
width="900"/>

## 1. Introduction

A **Robust Networking Layer** is a centralized and reusable architecture responsible for handling API communication, authentication, caching, retries, error handling, and network reliability in an Android application.

In production Android applications, simply making API calls using Retrofit is not enough.

A well-designed networking layer should handle:

- API communication using Retrofit.
- HTTP request management using OkHttp.
- Authentication and token refresh.
- Automatic retries with exponential backoff.
- API response caching.
- Centralized error handling.
- Network connectivity failures.
- Request and response logging.
- Dependency Injection.
- Testability and scalability.

The objective is to build a networking architecture that is reliable, maintainable, secure, and easy to test.

## 2. Goals of a Robust Networking Layer

A production-ready networking layer should provide:

1. **Reliability:** Handle temporary network failures.
2. **Security:** Manage access tokens and authentication.
3. **Performance:** Reduce unnecessary network requests.
4. **Scalability:** Support multiple API services.
5. **Maintainability:** Keep networking logic separate from UI.
6. **Testability:** Allow easy unit and integration testing.
7. **Consistency:** Provide standardized API responses and errors.

## 3. High-Level Architecture

A recommended architecture using MVVM and Clean Architecture:

```text
              UI Layer
        (Jetpack Compose / XML)
                  |
                  v
               ViewModel
          (StateFlow / LiveData)
                  |
                  v
              Repository
           (Data Orchestration)
                  |
                  v
           Networking Layer
                  |
          +-------+-------+
          |               |
          v               v
       Retrofit         Room DB
          |
          v
        OkHttp
          |
    +-----+-------------------+
    |                         |
    v                         v
Interceptor              Authenticator
    |                         |
    v                         v
Headers / Logging         Token Refresh
    |
    v
 REST API Server
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| UI | Displays data and handles user interactions |
| ViewModel | Manages UI state |
| Repository | Coordinates local and remote data |
| Retrofit | Defines and executes API calls |
| OkHttp | Handles HTTP communication |
| Interceptor | Adds headers, authentication, logging |
| Authenticator | Handles 401 token refresh |
| Room | Stores structured local data |
| Error Handler | Converts failures into consistent errors |

## 4. Core Building Blocks

| Component | Purpose |
|---|---|
| Retrofit | Type-safe REST API communication |
| OkHttp | HTTP client |
| AuthInterceptor | Adds access token |
| Authenticator | Refreshes expired token |
| HttpLoggingInterceptor | Logs network requests |
| Cache | Stores HTTP responses |
| Retry Policy | Handles transient failures |
| NetworkResult | Standardizes API results |
| Hilt | Dependency Injection |
| Room | Offline-first data storage |

## 5. Recommended Project Structure

```text
com.example.app
|
+-- data/
|   |
|   +-- remote/
|   |   |
|   |   +-- api/
|   |   |   +-- UserApi.kt
|   |   |   +-- AuthApi.kt
|   |   |
|   |   +-- model/
|   |   |   +-- UserResponse.kt
|   |   |
|   |   +-- interceptor/
|   |   |   +-- AuthInterceptor.kt
|   |   |   +-- LoggingInterceptor.kt
|   |   |
|   |   +-- authenticator/
|   |   |   +-- TokenAuthenticator.kt
|   |   |
|   |   +-- network/
|   |       +-- RetrofitClient.kt
|   |       +-- NetworkResult.kt
|   |       +-- RetryPolicy.kt
|   |
|   +-- local/
|   |   +-- UserDao.kt
|   |   +-- AppDatabase.kt
|   |
|   +-- repository/
|       +-- UserRepositoryImpl.kt
|
+-- domain/
|   +-- model/
|   +-- repository/
|   +-- usecase/
|
+-- presentation/
|   +-- user/
|       +-- UserViewModel.kt
|       +-- UserScreen.kt
|
+-- di/
    +-- NetworkModule.kt
    +-- DatabaseModule.kt
    +-- RepositoryModule.kt
```

## 6. Dependencies

Example dependencies for an Android Kotlin project:

```kotlin
dependencies {

    // Retrofit
    implementation(
        "com.squareup.retrofit2:retrofit:<version>"
    )

    implementation(
        "com.squareup.retrofit2:converter-gson:<version>"
    )

    // OkHttp
    implementation(
        "com.squareup.okhttp3:okhttp:<version>"
    )

    implementation(
        "com.squareup.okhttp3:logging-interceptor:<version>"
    )

    // Kotlin Coroutines
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:<version>"
    )

    // Hilt
    implementation(
        "com.google.dagger:hilt-android:<version>"
    )

    // Room
    implementation(
        "androidx.room:room-runtime:<version>"
    )

    implementation(
        "androidx.room:room-ktx:<version>"
    )
}
```

Use compatible versions from your project's version catalog.

## 7. Configure OkHttp Client

OkHttp is responsible for HTTP communication.

It provides:
- Interceptors.
- Authentication handling.
- HTTP caching.
- Connection management.
- Request and response handling.
- Timeout configuration.

```kotlin
@Provides
@Singleton
fun provideOkHttpClient(
    authInterceptor: AuthInterceptor,
    loggingInterceptor: HttpLoggingInterceptor,
    authenticator: TokenAuthenticator
): OkHttpClient {

    return OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)

        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)

        .authenticator(authenticator)

        .build()
}
```

For production, configure logging carefully and never expose authentication tokens or sensitive response data.

## 8. Authentication Interceptor

The authentication interceptor adds the access token to every authenticated API request.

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

### Responsibilities

- Retrieve access token.
- Add Authorization header.
- Handle common request headers.
- Avoid duplicating authentication logic across API services.

## 9. Automatic Token Refresh

Access tokens expire. When the server returns HTTP 401, OkHttp Authenticator can refresh the token and retry the original request.

```text
API Request
     |
     v
Server Returns 401
     |
     v
Authenticator
     |
     v
Refresh Token API
     |
     v
Save New Access Token
     |
     v
Retry Original Request
     |
     v
Return API Response
```

### Important Considerations

- Prevent multiple simultaneous refresh calls.
- Use synchronization or single-flight refresh.
- Compare the failed token with the latest stored token.
- Save rotated refresh tokens securely.
- Prevent infinite retry loops.
- Clear the session when refresh permanently fails.

**Interview Tip:** Be prepared to explain how you handle 10 simultaneous API requests returning 401 without making 10 refresh API calls.

## 10. Exponential Backoff Retry Policy

Temporary network failures should not immediately trigger repeated API requests.

Exponential Backoff increases the waiting time after each failed attempt.

### Formula

```text
delay = min(
    baseDelay * 2^retryAttempt,
    maxDelay
)
```

Example:

| Retry Attempt | Delay |
|---|---|
| 1 | 1 second |
| 2 | 2 seconds |
| 3 | 4 seconds |
| 4 | 8 seconds |
| 5 | 16 seconds |

### Kotlin Implementation

```kotlin
suspend fun <T> retryWithBackoff(
    maxRetries: Int = 3,
    block: suspend () -> T
): T {

    var attempt = 0

    while (true) {

        try {
            return block()

        } catch (e: IOException) {

            if (attempt >= maxRetries) {
                throw e
            }

            val delayTime = minOf(
                1000L * (1L shl attempt),
                30000L
            )

            val jitter = Random.nextLong(
                0L,
                delayTime + 1
            )

            delay(jitter)

            attempt++
        }
    }
}
```

### Best Practices

- Retry only transient failures.
- Add randomized jitter.
- Set maximum retry attempts.
- Respect HTTP Retry-After headers.
- Avoid retrying non-idempotent requests without safeguards.
- Never swallow coroutine cancellation.
- Avoid nested retry mechanisms.

## 11. API Caching

Caching reduces unnecessary network requests and improves application performance.

Two common approaches:

### A. OkHttp Cache

Useful for HTTP response caching.

```kotlin
val cache = Cache(
    File(context.cacheDir, "http_cache"),
    10L * 1024 * 1024
)

val okHttpClient = OkHttpClient.Builder()
    .cache(cache)
    .build()
```

Caching behavior depends on HTTP response headers such as:

```http
Cache-Control: public, max-age=300
ETag: "user-v1"
```

### B. Room Database

Useful for structured local data and offline-first applications.

```text
Repository
    |
    +---- Room Database
    |
    +---- Retrofit API
```

Recommended approach:

- Use Room for application-level local data.
- Use OkHttp for HTTP response caching.
- Let the Repository coordinate local and remote data.
- Implement appropriate cache invalidation.

## 12. Centralized Error Handling

Different API failures should be represented consistently.

Common errors:

| Error | Meaning |
|---|---|
| IOException | Network connectivity failure |
| HTTP 400 | Bad Request |
| HTTP 401 | Unauthorized |
| HTTP 403 | Forbidden |
| HTTP 404 | Not Found |
| HTTP 429 | Too Many Requests |
| HTTP 500 | Internal Server Error |
| HTTP 503 | Service Unavailable |
| Parsing Error | Invalid response format |

### NetworkResult Sealed Class

```kotlin
sealed interface NetworkResult<out T> {

    data class Success<T>(
        val data: T
    ) : NetworkResult<T>

    data class HttpError(
        val code: Int,
        val message: String
    ) : NetworkResult<Nothing>

    data class NetworkError(
        val exception: IOException
    ) : NetworkResult<Nothing>

    data class ParsingError(
        val exception: Exception
    ) : NetworkResult<Nothing>

    data class UnknownError(
        val exception: Throwable
    ) : NetworkResult<Nothing>
}
```

### Why Use a Sealed Class?

- Provides type-safe error handling.
- Makes all result states explicit.
- Avoids passing raw exceptions throughout the application.
- Makes UI state management easier.
- Improves testability.

## 13. Repository Layer

The Repository acts as the single source of data orchestration.

It communicates with Retrofit and Room and exposes application-friendly results.

```kotlin
class UserRepository(
    private val apiService: UserApi
) {

    suspend fun getUsers():
        NetworkResult<List<User>> {

        return try {

            val response = apiService.getUsers()

            NetworkResult.Success(response)

        } catch (e: IOException) {

            NetworkResult.NetworkError(e)

        } catch (e: HttpException) {

            NetworkResult.HttpError(
                code = e.code(),
                message = e.message()
            )

        } catch (e: Exception) {

            NetworkResult.UnknownError(e)
        }
    }
}
```

In a production implementation, also distinguish response parsing errors and ensure retry and authentication policies are applied at the appropriate layer.

## 14. ViewModel Integration with StateFlow

The ViewModel exposes network results to the UI.

```kotlin
class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _users =
        MutableStateFlow<List<User>>(emptyList())

    val users = _users.asStateFlow()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading = _isLoading.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    fun fetchUsers() {

        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            when (val result = repository.getUsers()) {

                is NetworkResult.Success -> {
                    _users.value = result.data
                }

                is NetworkResult.HttpError -> {
                    _error.value = result.message
                }

                is NetworkResult.NetworkError -> {
                    _error.value = "Network connection failed"
                }

                is NetworkResult.ParsingError -> {
                    _error.value = "Unable to parse response"
                }

                is NetworkResult.UnknownError -> {
                    _error.value = "Something went wrong"
                }
            }

            _isLoading.value = false
        }
    }
}
```

## 15. Dependency Injection Using Hilt

Hilt helps provide reusable networking components throughout the application.

Recommended modules:

| Module | Responsibility |
|---|---|
| NetworkModule | Provides Retrofit and OkHttp |
| AuthModule | Provides authentication components |
| DatabaseModule | Provides Room |
| RepositoryModule | Provides repository implementations |

Example:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApi(
        retrofit: Retrofit
    ): UserApi {

        return retrofit.create(UserApi::class.java)
    }
}
```

Use constructor injection for components such as repositories and interceptors wherever appropriate.

## 16. Testing Networking Layer

A robust networking architecture should be easy to test.

Recommended testing tools:

- JUnit – Unit testing.
- MockWebServer – Simulating HTTP responses.
- Mockito or MockK – Mocking dependencies.
- Turbine – Testing Kotlin Flow.
- Kotlin Coroutines Test – Testing suspend functions.

### Important Test Scenarios

| Scenario | Expected Result |
|---|---|
| HTTP 200 | Return success |
| HTTP 401 | Refresh token and retry |
| HTTP 403 | Return authorization error |
| HTTP 404 | Return not-found error |
| HTTP 500 | Apply retry policy if appropriate |
| Network timeout | Retry with backoff |
| No internet | Return network error |
| Expired cache | Fetch or validate fresh data |
| Multiple 401 responses | Single refresh operation |
| Refresh token expired | Clear session |

## 17. Production Best Practices

1. Use Retrofit with OkHttp for HTTP communication.
2. Keep API interfaces separate from Repository classes.
3. Use application interceptors for authentication and headers.
4. Use Authenticator for HTTP 401 token refresh.
5. Handle concurrent token refresh safely.
6. Apply exponential backoff with jitter.
7. Retry only transient and safe operations.
8. Use OkHttp caching and Room appropriately.
9. Centralize network error handling.
10. Use Kotlin Coroutines and StateFlow.
11. Use Hilt for Dependency Injection.
12. Configure connection, read, and write timeouts.
13. Protect tokens and sensitive data.
14. Avoid logging credentials in production.
15. Test networking components independently.
16. Keep networking logic independent of the UI layer.

## 18. Common Senior Android Interview Questions

### Q1. How would you design a robust networking layer?

Use Retrofit and OkHttp with separate interceptors, an Authenticator for token refresh, retry policies, centralized error handling, and a Repository layer. Integrate Room for offline-first functionality and Hilt for dependency management.

### Q2. What is the difference between Interceptor and Authenticator?

Interceptor handles general request and response processing. Authenticator handles authentication challenges such as HTTP 401.

### Q3. How do you handle multiple simultaneous 401 responses?

Use synchronization or a single-flight mechanism to ensure only one refresh request is performed. Other requests reuse the updated token.

### Q4. How do you prevent unnecessary network calls?

Use HTTP caching, Room, appropriate TTL values, and repository-level cache strategies.

### Q5. How do you handle network failures?

Classify failures into network, HTTP, parsing, and unknown errors. Retry eligible transient failures using exponential backoff