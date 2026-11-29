<img src="images/Retrofit Android Infographic and README.png"
alt="Retrofit Android Infographic and README LinkedIn Post"
width="900"/>

# Retrofit – Android Networking Library

## 1. What is Retrofit?

**Retrofit** is a type-safe HTTP client for Android and Java developed by Square. It simplifies communication with REST APIs by converting HTTP API endpoints into Kotlin or Java interfaces.

It handles:
- Making HTTP requests (GET, POST, PUT, DELETE).
- Converting JSON responses into Kotlin data classes.
- Supporting Kotlin Coroutines and Flow-based architectures.
- Interceptors for authentication, logging, and custom headers.
- Error handling and response parsing.

## 2. Key Features

- **Type-safe API:** Define endpoints using Kotlin interfaces and annotations.
- **Coroutine Support:** Supports `suspend` functions for asynchronous API calls.
- **Converters:** Supports Gson, Moshi, and Kotlin Serialization.
- **Interceptors:** Add authentication tokens, logging, and headers.
- **Custom Configuration:** Configure timeouts, caching, and networking behavior.
- **RxJava Support:** Integrates with RxJava through appropriate adapters.

## 3. Architecture (MVVM + Retrofit)

A typical Android application uses Retrofit with MVVM and Repository patterns.

```text
UI Layer (Jetpack Compose / XML)
          |
          v
      ViewModel
          |
          v
      Repository
          |
          v
    Retrofit Service
          |
          v
       REST API
          |
          v
     JSON Response
```

**Responsibilities:**

- **UI:** Displays data and collects user interactions.
- **ViewModel:** Manages UI state using StateFlow or LiveData.
- **Repository:** Handles data operations and abstracts the data source.
- **Retrofit Service:** Defines API endpoints.
- **REST API:** Provides remote data.

## 4. Add Dependencies

Add the following dependencies to your app-level `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.squareup.retrofit2:retrofit:<version>")
    implementation("com.squareup.retrofit2:converter-gson:<version>")
    implementation("com.squareup.okhttp3:logging-interceptor:<version>")
}
```

Use compatible, current stable versions for Retrofit and OkHttp.

## 5. Create Data Model

Create a Kotlin data class matching the API response.

```kotlin
data class User(
    val id: Int,
    val name: String,
    val email: String
)
```

## 6. Create API Interface

Use Retrofit annotations to define API endpoints.

```kotlin
interface ApiService {

    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("users/{id}")
    suspend fun getUser(
        @Path("id") id: Int
    ): User

    @POST("users")
    suspend fun createUser(
        @Body user: User
    ): User
}
```

### Common Retrofit Annotations

| Annotation | Purpose |
|---|---|
| `@GET` | Retrieve data |
| `@POST` | Create data |
| `@PUT` | Update data |
| `@PATCH` | Partially update data |
| `@DELETE` | Delete data |
| `@Path` | Replace URL path parameter |
| `@Query` | Add query parameters |
| `@Body` | Send request body |
| `@Header` | Add request headers |
| `@Headers` | Define static headers |

## 7. Create Retrofit Instance

Use `Retrofit.Builder()` to configure the HTTP client.

```kotlin
object RetrofitClient {

    private const val BASE_URL =
        "https://jsonplaceholder.typicode.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
```

**Important:** The base URL must end with `/`.

## 8. Repository Layer

The Repository separates networking logic from the ViewModel.

```kotlin
class UserRepository(
    private val apiService: ApiService
) {
    suspend fun getUsers(): Result<List<User>> {
        return try {
            Result.success(apiService.getUsers())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

## 9. ViewModel Integration

Use Kotlin Coroutines and StateFlow to expose API results to the UI.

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

            repository.getUsers().fold(
                onSuccess = {
                    _users.value = it
                },
                onFailure = {
                    _error.value = it.message
                }
            )

            _isLoading.value = false
        }
    }
}
```

## 10. Common Converters

| Converter | Purpose |
|---|---|
| GsonConverterFactory | JSON serialization/deserialization using Gson |
| MoshiConverterFactory | JSON serialization/deserialization using Moshi |
| KotlinSerializationConverterFactory | Kotlin Serialization |
| SimpleXmlConverterFactory | XML conversion (legacy/third-party support) |

## 11. Interceptors

Interceptors allow you to inspect and modify HTTP requests and responses.

Common use cases:

- Adding authentication tokens.
- Logging request and response details.
- Adding common headers.
- Handling request configuration.

Example:

```kotlin
val loggingInterceptor =
    HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .build()

val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()
```

Avoid logging sensitive information such as access tokens in production.

## 12. Retrofit with Kotlin Coroutines

Retrofit supports Kotlin Coroutines natively.

```kotlin
@GET("users")
suspend fun getUsers(): List<User>
```

Benefits:

- No need for manual callbacks.
- Supports structured concurrency.
- Easy integration with `viewModelScope`.
- Cleaner asynchronous code.
- Cancellation support.

For continuous streams of data, you can expose results using Kotlin Flow from the Repository layer.

## 13. Error Handling

Common API failure scenarios:

| Error | Description |
|---|---|
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |
| IOException | Network connectivity failure |
| JsonDataException | JSON parsing issue (Moshi) |

Use `Response<T>` when you need access to HTTP status codes, headers, and error bodies.

```kotlin
@GET("users")
suspend fun getUsers(): Response<List<User>>
```

Handle HTTP errors separately from network exceptions.

## 14. Best Practices

- Keep API interfaces separate from Repository classes.
- Use MVVM or Clean Architecture.
- Use Kotlin Coroutines for asynchronous API calls.
- Use StateFlow to expose UI state.
- Add authentication using OkHttp interceptors.
- Implement proper error handling.
- Avoid making API calls directly from Composables.
- Keep API base URLs in build configuration.
- Reuse Retrofit and OkHttpClient instances.
- Never log sensitive authentication information.

## 15. Key Takeaways

- Retrofit is a type-safe HTTP client.
- It simplifies REST API integration in Android.
- API endpoints are defined using Kotlin interfaces.
- Converters transform JSON into Kotlin objects.
- OkHttp interceptors customize network requests.
- Kotlin Coroutines make asynchronous networking easier.
- Retrofit works well with MVVM, Repository, and Clean Architecture.

**Remember:**

Retrofit = API communication  
OkHttp = HTTP client and networking engine  
Converter = JSON serialization/deserialization  
Repository = Data abstraction  
ViewModel = UI state management