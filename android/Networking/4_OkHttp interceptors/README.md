
<img src="images/OkHttp.png"
alt="Android API Caching Guide"
width="900"/>
# OkHttp Interceptor – Android (Kotlin)

## 1. What is an OkHttp Interceptor?

An **OkHttp Interceptor** is a powerful mechanism that allows developers to intercept, inspect, and modify HTTP requests and responses.

It provides a centralized way to handle common networking operations without duplicating code across API calls.

OkHttp Interceptors are commonly used with Retrofit in Android applications.

### Why do we need Interceptors?

Without interceptors, developers may need to manually handle common networking tasks in every API call.

Interceptors help centralize:

- Authentication token injection.
- Common HTTP headers.
- Request and response logging.
- Network retry policies.
- Request modification.
- Response inspection.
- Caching behavior.

## 2. How Does an Interceptor Work?

OkHttp uses an interceptor chain to process HTTP requests.

```text
       Android Application
                |
                v
          Retrofit API
                |
                v
       OkHttp Interceptor Chain
                |
                v
       +--------------------+
       | Authentication     |
       | Interceptor        |
       +--------------------+
                |
                v
       +--------------------+
       | Logging            |
       | Interceptor        |
       +--------------------+
                |
                v
       +--------------------+
       | Custom             |
       | Interceptor        |
       +--------------------+
                |
                v
          Network Server
                |
                v
          API Response
                |
                v
       Response travels back
       through the chain
                |
                v
          Retrofit
                |
                v
          Application
```

**Important:** Requests travel through interceptors in the order they are added. Responses travel back through the chain in reverse order.

## 3. Types of OkHttp Interceptors

OkHttp provides two main types of interceptors.

### A. Application Interceptor

Application interceptors operate at the application level.

Characteristics:

- Execute once per logical call.
- Can observe the original request and final response.
- Do not automatically process intermediate redirects or retries individually.
- Can modify requests before they reach the network.
- Useful for authentication, logging, and common headers.

Example:

```kotlin
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()
            .newBuilder()
            .apply {
                tokenProvider()?.let { token ->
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

### B. Network Interceptor

Network interceptors operate closer to the actual network communication.

Characteristics:

- Execute for individual network exchanges.
- Can inspect network-level request and response details.
- May execute multiple times for redirects or follow-ups.
- Have access to the actual network connection.
- Useful for network-specific monitoring and modifications.

Example:

```kotlin
val networkInterceptor = Interceptor { chain ->

    val request = chain.request()

    val response = chain.proceed(request)

    println(
        "Network response: ${response.code}"
    )

    response
}
```

### Application vs Network Interceptor

| Feature | Application | Network |
|---|---|---|
| Execution | Once per logical call | Per network exchange |
| Redirects | Does not see each intermediate response | Can see intermediate exchanges |
| Retry visibility | Operates above network retries | Operates closer to network retries |
| Connection access | No direct connection access | Has connection access |
| Use cases | Auth, headers, logging | Network monitoring, connection details |

## 4. Custom Authentication Interceptor

One of the most common use cases is adding an access token to every authenticated API request.

```kotlin
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val token = tokenProvider()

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

### What happens here?

1. Interceptor receives the original request.
2. Reads the access token from TokenStore.
3. Adds the Authorization header.
4. Creates an updated request.
5. Calls `chain.proceed(request)`.
6. Returns the server response.

Example HTTP header:

```http
Authorization: Bearer ACCESS_TOKEN
Content-Type: application/json
```

## 5. Logging Interceptor

OkHttp provides `HttpLoggingInterceptor` for debugging HTTP requests and responses.

### Add Dependency

```kotlin
implementation(
    "com.squareup.okhttp3:logging-interceptor:<version>"
)
```

### Configure Logging

```kotlin
val loggingInterceptor =
    HttpLoggingInterceptor().apply {

        level = HttpLoggingInterceptor.Level.BODY
    }
```

### Logging Levels

| Level | Description |
|---|---|
| NONE | No logging |
| BASIC | Request and response information |
| HEADERS | Request and response headers |
| BODY | Headers and message bodies |

**Best Practice:** Use BODY logging only in development or controlled debugging environments. Never expose access tokens, passwords, or sensitive personal information in production logs.

## 6. Custom Header Interceptor

Interceptors can add common headers to every request.

```kotlin
class HeaderInterceptor : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()
            .newBuilder()
            .header(
                "Accept",
                "application/json"
            )
            .header(
                "Content-Type",
                "application/json"
            )
            .header(
                "App-Version",
                "1.0"
            )
            .build()

        return chain.proceed(request)
    }
}
```

Use `.header()` to replace an existing header value. Use `.addHeader()` when multiple values for the same header are intended.

## 7. Retry Interceptor

A custom interceptor can retry certain failed requests.

Example:

```kotlin
class RetryInterceptor(
    private val maxRetries: Int = 3
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()
        var attempt = 0

        while (true) {

            val response = try {
                chain.proceed(request)
            } catch (e: IOException) {
                if (attempt >= maxRetries) {
                    throw e
                }

                attempt++
                continue
            }

            if (
                response.isSuccessful ||
                response.code !in
                    listOf(429, 500, 502, 503, 504) ||
                attempt >= maxRetries
            ) {
                return response
            }

            // Close the previous response before retrying.
            response.close()

            attempt++
        }
    }
}
```

This is a simplified retry example.

For production implementations:
- Add exponential backoff and jitter.
- Respect the server's `Retry-After` header.
- Retry only safe or idempotent operations.
- Consider request deadlines and cancellation.
- Avoid retrying authentication failures here; use an Authenticator for 401 challenges.

## 8. Interceptor vs Authenticator

Both are important in Android networking, but their responsibilities differ.

| Feature | Interceptor | Authenticator |
|---|---|---|
| Purpose | Inspect and modify requests/responses | Recover from authentication challenges |
| Execution | During normal request processing | When authentication is challenged |
| Common use | Add token, logging, headers | Refresh expired token |
| HTTP 401 | Can inspect response | Specifically designed to handle it |
| Retry | Can implement custom retries | Can return an authenticated retry request |

**Remember:**

- Interceptor = Add access token.
- Authenticator = Refresh expired access token after a 401 challenge.

## 9. Configure OkHttp with Retrofit

Combine authentication and logging interceptors using OkHttpClient.

```kotlin
val authInterceptor = AuthInterceptor {
    tokenStore.getAccessToken()
}

val loggingInterceptor =
    HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(authInterceptor)
    .addInterceptor(loggingInterceptor)
    .build()
```

### Create Retrofit Instance

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()

val apiService =
    retrofit.create(ApiService::class.java)
```

The same configured OkHttpClient can be reused across multiple Retrofit API services.

## 10. Common Use Cases

| Use Case | Implementation |
|---|---|
| Authentication | Add Bearer token |
| Logging | Log requests and responses |
| Common Headers | Add app version and content type |
| Retry | Retry selected transient failures |
| Caching | Configure cache headers and policies |
| Monitoring | Track request duration and response codes |
| Debugging | Inspect API requests and responses |

## 11. Best Practices

1. **Keep Interceptors Small:** Each interceptor should have a single responsibility.

2. **Reuse OkHttpClient:** Avoid creating a new client for every API request.

3. **Protect Sensitive Data:** Never log access tokens, passwords, or personal information.

4. **Use Authenticator for 401:** Avoid implementing complex token refresh logic in a regular interceptor.

5. **Avoid Infinite Retries:** Always configure retry limits.

6. **Handle Response Bodies Correctly:** Close responses before retrying requests.

7. **Separate Concerns:** Keep authentication, logging, and retry logic independent.

8. **Avoid Blocking Operations:** Do not perform long-running database or network operations unnecessarily inside interceptors.

9. **Use Appropriate Interceptor Types:** Choose application or network interceptors based on the required execution behavior.

10. **Test Networking Logic:** Test headers, error handling, retries, and authentication behavior.

## 12. Common Interview Questions

### Q1. What is an OkHttp Interceptor?

An interceptor is a mechanism that allows developers to inspect and modify HTTP requests and responses in the OkHttp networking pipeline.

### Q2. What are the two types of interceptors?

- Application Interceptor.
- Network Interceptor.

### Q3. What is the difference between Application and Network Interceptors?

Application interceptors operate at the application level and execute once per logical call. Network interceptors operate closer to network communication and can observe individual network exchanges.

### Q4. What is chain.proceed()?

`chain.proceed()` passes the modified request to the next interceptor or network layer and returns the resulting HTTP response.

It must be called to continue processing the request.

### Q5. Can we modify the response inside an interceptor?

Yes. An interceptor can inspect the response and create a modified response using `response.newBuilder()` when appropriate.

### Q6. How do you add an authentication token?

Create an application interceptor, read the token from TokenStore, and add it using the Authorization header.

### Q7. What is the difference between Interceptor and Authenticator?

An interceptor handles general request and response processing. An authenticator handles authentication challenges, such as an expired access token resulting in HTTP 401.

### Q8. Can we use multiple interceptors?

Yes. Multiple interceptors can be registered in OkHttpClient. They execute in the order in which they are added, with responses returning in reverse order.

### Q9. What happens if chain.proceed() is called multiple times?

An interceptor can perform multiple network calls, but it must close previous response bodies before proceeding again. Retry logic should be carefully controlled to avoid resource leaks and duplicate operations.

### Q10. Where is OkHttp used in Retrofit?

Retrofit uses OkHttp as its underlying HTTP client. We configure interceptors through OkHttpClient and provide that client to Retrofit using `.client()`.

## 13. Key Takeaways

- OkHttp Interceptors provide centralized HTTP request and response processing.
- Application Interceptors handle common application-level networking logic.
- Network Interceptors provide visibility into network exchanges.
- Authentication tokens can be added using an interceptor.
- LoggingInterceptor simplifies debugging.
- Authenticator handles HTTP authentication challenges.
- Retrofit integrates seamlessly with OkHttp.
- Proper interceptor design improves maintainability and scalability.

**Remember:**

```text
OkHttp Interceptor = Inspect / Modify Request & Response

Application Interceptor = Application-level processing

Network Interceptor = Network-level processing

Authenticator = Handle 401 Authentication Challenge

chain.proceed() = Continue HTTP Request Processing

Retrofit + OkHttp = Clean Android Networking Architecture
```