# API Caching – Android (Kotlin + Retrofit + OkHttp)

<img src="images/Android API Caching Guide.png"
alt="Android API Caching Guide"
width="900"/>

## 1. What is API Caching?

**API Caching** is a technique used to store API responses locally so that the application can reuse previously fetched data instead of making unnecessary network requests.

In Android, API caching can be implemented using:

- OkHttp Cache
- Room Database
- DataStore (for small key-value data)
- In-memory caching
- HTTP Cache-Control headers

### Why do we need API Caching?

Without caching, every API request may require a network call, even when the same data was recently fetched.

API caching helps:

- Improve application performance.
- Reduce API response time.
- Reduce unnecessary network requests.
- Reduce server load.
- Support offline functionality.
- Improve user experience.
- Reduce mobile data consumption.

## 2. How API Caching Works

```text
        Android Application
                 |
                 v
             API Request
                 |
                 v
           Check Local Cache
                 |
           +-----+-----+
           |           |
         Cache       Cache
         Found       Missing
           |           |
           v           v
      Return Cached   Call API
          Data          |
                        v
                    API Server
                        |
                        v
                   API Response
                        |
                        v
                  Save in Cache
                        |
                        v
                  Return Data
```

When valid cached data is available, the application can return it without making another network request.

If cached data is missing or stale, the application fetches fresh data from the server.

## 3. Types of API Caching Strategies

### A. Cache-First Strategy

The application checks the local cache first.

- If cached data exists and is valid, return it.
- Otherwise, fetch data from the network.
- Save the network response in the cache.

```text
Request
   |
   v
Check Cache
   |
   +---- Cache Available ----> Return Cached Data
   |
   +---- Cache Missing ------> API Request
                                    |
                                    v
                               Save Cache
                                    |
                                    v
                               Return Data
```

**Use cases:**
- Static configuration.
- Frequently accessed reference data.
- Data that does not change frequently.

### B. Network-First Strategy

The application tries to fetch fresh data from the server first.

- If the network request succeeds, update the cache.
- If the network request fails, return cached data when available.

```text
Request
   |
   v
Call API
   |
   +---- Success ----> Update Cache
   |                       |
   |                       v
   |                   Return Data
   |
   +---- Failure ----> Read Cache
                           |
                           v
                      Return Cached Data
```

**Use cases:**
- User profiles.
- Account information.
- Frequently changing content.

### C. Time-Based Caching

Cached data is reused for a defined duration.

Example:

```text
Cache TTL = 5 Minutes

0 - 5 Minutes  -> Use Cache
After 5 Minutes -> Fetch Fresh Data
```

TTL (Time To Live) determines how long cached data remains fresh.

## 4. HTTP Cache Headers

HTTP caching is often controlled by response headers sent by the backend.

| Header | Purpose |
|---|---|
| Cache-Control | Defines caching rules |
| max-age | Defines cache freshness duration |
| ETag | Identifies a resource version |
| Last-Modified | Indicates last modification time |
| Expires | Defines expiration date |

### Important Cache-Control Directives

| Directive | Meaning |
|---|---|
| max-age=300 | Response is fresh for 5 minutes |
| no-cache | Must validate before reuse |
| no-store | Do not store the response |
| private | Intended for a single user's cache |
| public | May be stored by shared caches |
| must-revalidate | Revalidate when stale |

**Important:**

`no-cache` does not mean do not store. It means the cached response must be validated before reuse.

`no-store` means the response should not be stored.

## 5. Configure OkHttp Cache

OkHttp provides built-in HTTP caching support.

### Step 1: Create Cache Directory

```kotlin
val cacheSize = 10L * 1024 * 1024 // 10 MB

val cache = Cache(
    File(context.cacheDir, "http_cache"),
    cacheSize
)
```

### Step 2: Configure OkHttpClient

```kotlin
val okHttpClient = OkHttpClient.Builder()
    .cache(cache)
    .build()
```

### Step 3: Configure Retrofit

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

Now OkHttp can cache eligible HTTP responses according to the server's caching headers.

## 6. Cache-Control Using Server Headers

The preferred approach is to let the backend define the caching policy.

Example response:

```http
HTTP/1.1 200 OK
Cache-Control: public, max-age=300
ETag: "user-v1"
Content-Type: application/json
```

This allows eligible clients to reuse the response while it remains fresh.

### Conditional Requests with ETag

When a cached response becomes stale, the client can validate it using its ETag.

```http
If-None-Match: "user-v1"
```

If the resource has not changed, the server can respond:

```http
HTTP/1.1 304 Not Modified
```

The client can then reuse its cached response instead of downloading the full content again.

OkHttp handles standard HTTP cache validation automatically when the response and request headers permit it.

## 7. Force Cache and Network Behavior

Sometimes applications need to control cache behavior for specific use cases.

### Force Cache

```kotlin
val request = Request.Builder()
    .url("https://api.example.com/users")
    .cacheControl(
        CacheControl.Builder()
            .onlyIfCached()
            .maxStale(5, TimeUnit.MINUTES)
            .build()
    )
    .build()
```

This requests cached data only, allowing a response up to five minutes stale. If no acceptable cached response exists, OkHttp returns HTTP 504.

### Force Network

```kotlin
val request = Request.Builder()
    .url("https://api.example.com/users")
    .cacheControl(
        CacheControl.FORCE_NETWORK
    )
    .build()
```

This bypasses the cached response for the request.

## 8. Custom Cache Interceptor

A network interceptor can modify cache-related response headers when appropriate.

```kotlin
class CacheInterceptor : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val response = chain.proceed(
            chain.request()
        )

        return response.newBuilder()
            .header(
                "Cache-Control",
                "public, max-age=300"
            )
            .build()
    }
}
```

Register it:

```kotlin
val okHttpClient = OkHttpClient.Builder()
    .cache(cache)
    .addNetworkInterceptor(
        CacheInterceptor()
    )
    .build()
```

**Important:** This is an illustrative example for responses that are safe to cache. Do not override server cache policies indiscriminately, especially for authenticated or user-specific data.

## 9. OkHttp Cache vs Room Database

Both can be used for caching, but they solve different problems.

| Feature | OkHttp Cache | Room Database |
|---|---|---|
| Storage | HTTP response cache | Structured local database |
| Data | HTTP responses | Application entities |
| Offline support | Cached HTTP responses | Explicit offline data access |
| Query support | No application-level SQL queries | SQL queries |
| Expiration | HTTP cache directives | Custom application logic |
| Best use | Network response caching | Offline-first applications |

### When should we use Room?

Use Room when the application needs:

- Structured local data.
- Offline-first architecture.
- Database queries and filtering.
- Data synchronization.
- Persistent application state.
- Local data updates.

### Recommended Architecture

```text
        Jetpack Compose UI
                 |
                 v
             ViewModel
                 |
                 v
             Repository
                 |
          +------+------+
          |             |
          v             v
       Room DB       Retrofit
          |             |
          |             v
          |          OkHttp
          |             |
          |             v
          |          REST API
          |             |
          +<------------+
          |
          v
      Return Data
```

The Repository decides whether to return local data, fetch remote data, or synchronize both.

## 10. Network-First with Room Example

A simplified Repository implementation:

```kotlin
class UserRepository(
    private val apiService: UserApi,
    private val userDao: UserDao
) {

    fun getUsers(): Flow<List<UserEntity>> =
        flow {

            // Emit cached data first.
            emitAll(userDao.getUsers())

            try {
                // Fetch fresh data.
                val users = apiService.getUsers()

                // Update local database.
                userDao.insertUsers(users.map {
                    UserEntity(
                        id = it.id,
                        name = it.name,
                        email = it.email
                    )
                })

            } catch (e: IOException) {
                // Keep showing cached data.
                // Handle or report network failure as needed.
            }
        }
}
```

The Room Flow emits updated data automatically when the database changes.

In production, handle HTTP errors separately from network exceptions and expose loading, freshness, and error states to the UI.

## 11. Cache Invalidation

Cache invalidation means removing or updating cached data when it is no longer valid.

Example scenarios:

- User updates their profile.
- Product information changes.
- User logs out.
- Account information changes.
- Backend data is updated.

Common strategies:

1. Time-based expiration.
2. ETag validation.
3. Manual cache invalidation.
4. Database updates.
5. Cache replacement after successful API calls.

**Important:** Be careful when clearing OkHttp cache. For application-specific data invalidation, Room or another repository-managed cache may provide more precise control.

## 12. Best Practices

1. **Define Cache Policies:** Set appropriate TTL values for different API responses.

2. **Use HTTP Headers:** Prefer server-controlled Cache-Control and ETag policies.

3. **Choose the Right Strategy:** Use cache-first or network-first depending on business requirements.

4. **Use Room for Offline-First:** Store important application data in a structured local database.

5. **Handle Cache Invalidation:** Update or remove stale data when server data changes.

6. **Avoid Caching Sensitive Data:** Be careful with authentication and personal information.

7. **Set Cache Size:** Configure a reasonable OkHttp cache size.

8. **Monitor Cache Performance:** Track cache hits, misses, and network usage.

9. **Handle Offline Scenarios:** Provide meaningful fallback behavior.

10. **Avoid Duplicate Caching Layers:** Define clear responsibilities for OkHttp and Room.

## 13. Common Interview Questions

### Q1. What is API Caching?

API caching stores previously fetched API responses locally to reduce network calls and improve performance.

### Q2. What is the difference between Cache-First and Network-First?

Cache-First checks local storage before making a network request. Network-First attempts to fetch fresh data and falls back to cached data when appropriate.

### Q3. How does OkHttp caching work?

OkHttp uses HTTP caching rules and response headers to determine whether a cached response can be reused or needs network validation.

### Q4. What is the difference between no-cache and no-store?

- no-cache: The response can be stored but must be validated before reuse.
- no-store: The response should not be stored.

### Q5. What is an ETag?

ETag is an HTTP response header that identifies a particular version of a resource. It supports conditional requests and reduces unnecessary data transfer.

### Q6. What is a 304 response?

HTTP 304 Not Modified indicates that the resource has not changed since the client's cached version. The client can reuse its cached content.

### Q7. What is the difference between OkHttp Cache and Room?

OkHttp Cache stores HTTP responses based on HTTP caching rules. Room stores structured application data and supports database queries and offline-first architecture.

### Q8. How do you implement offline-first architecture?

Use Room as the local source of truth, expose data through Flow, fetch updates using Retrofit, and synchronize successful network responses back into Room.

### Q9. How do you handle stale cached data?

Use TTL, ETag validation, Last-Modified, or explicit cache invalidation depending on the API requirements.

### Q10. Can we cache authenticated API responses?

Yes, when the server and client caching policies explicitly permit it. User-specific data must be isolated and protected from unintended sharing.

## 14. Key Takeaways

- API caching improves application performance.
- OkHttp provides built-in HTTP response caching.
- Cache-Control defines HTTP caching behavior.
- ETag supports efficient response validation.
- Cache-First and Network-First are common caching strategies.
- Room is useful for structured offline-first applications.
- Repository manages local and remote data sources.
- Cache invalidation is essential for data consistency.

**Remember:**

```text
OkHttp Cache = HTTP Response Caching

Room Database = Structured Local Data

Cache-Control = HTTP Caching Rules

ETag = Resource Version Validation

TTL = Cache Freshness Duration

Repository = Local + Remote Data Management

Offline-First = Local Data + Network Synchronization
```