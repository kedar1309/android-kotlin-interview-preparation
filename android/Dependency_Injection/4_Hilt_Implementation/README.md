# Hilt – Implementation (Android)

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. Hilt Setup

Hilt is a dependency injection library built on top of Dagger that simplifies dependency injection in Android applications.

### Step 1: Add Dependencies

In `build.gradle.kts`:

```kotlin
plugins {
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("com.google.dagger:hilt-android:<version>")
    ksp("com.google.dagger:hilt-android-compiler:<version>")
}
```

Use compatible Hilt and KSP versions.

### Step 2: Create Application Class

```kotlin
@HiltAndroidApp
class MyApplication : Application()
```

Register it in `AndroidManifest.xml`:

```xml
<application
    android:name=".MyApplication"
    ... >
</application>
```

### Step 3: Annotate Activity

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
```

**Important Annotations:**

| Annotation | Purpose |
|---|---|
| `@HiltAndroidApp` | Initializes Hilt |
| `@AndroidEntryPoint` | Enables injection into Android classes |
| `@Inject` | Requests or declares dependencies |
| `@Module` | Defines dependency providers |
| `@InstallIn` | Defines component installation |

## 2. Hilt with Retrofit

Hilt can provide Retrofit, OkHttpClient, and API service dependencies.

### Step 1: Create API Service

```kotlin
interface ApiService {

    @GET("users")
    suspend fun getUsers(): List<User>
}
```

### Step 2: Create Network Module

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .build()
    }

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
    fun provideApiService(
        retrofit: Retrofit
    ): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}
```

**Why @Singleton?**

It provides one shared instance within the SingletonComponent for dependencies such as Retrofit and OkHttpClient.

## 3. Hilt with Repository

Use constructor injection to provide dependencies to the Repository.

### Repository Interface

```kotlin
interface UserRepository {
    suspend fun getUsers(): List<User>
}
```

### Repository Implementation

```kotlin
class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    override suspend fun getUsers(): List<User> {
        return apiService.getUsers()
    }
}
```

### Bind Repository

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository
}
```

## 4. Hilt with ViewModel

Use `@HiltViewModel` and `@Inject` to inject dependencies into ViewModel.

### ViewModel

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _users =
        MutableStateFlow<List<User>>(emptyList())

    val users = _users.asStateFlow()

    fun loadUsers() {
