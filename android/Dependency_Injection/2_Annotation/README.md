# Hilt – Dependency Injection Annotations

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. @Inject

`@Inject` tells Hilt/Dagger how to create or inject a dependency.

It is commonly used for constructor injection and field injection.

### Constructor Injection

```kotlin
class UserRepository @Inject constructor(
    private val apiService: ApiService
)
```

### ViewModel Injection

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel()
```

### Field Injection

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: UserRepository
}
```

**Remember:** Prefer constructor injection for regular classes.

## 2. @Provides

`@Provides` is used inside a Hilt module to manually provide dependency instances.

Use it when:
- Working with third-party classes.
- Constructor injection is not available.
- Custom object creation logic is required.
- Configuring Retrofit, OkHttp or Room.

### Example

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
}
```

**Remember:** `@Provides` contains the actual object creation logic.

## 3. @Binds

`@Binds` is used to tell Hilt which implementation should be provided for an interface.

It is used inside an abstract module with an abstract function.

### Example

```kotlin
interface UserRepository {
    suspend fun getUsers(): List<User>
}
```

Implementation:

```kotlin
class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    override suspend fun getUsers(): List<User> {
        return apiService.getUsers()
    }
}
```

Hilt Module:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository
}
```

**Remember:**
- `@Binds` maps an interface to its implementation.
- Does not require manual object creation.
- The implementation must itself be constructible by Hilt.

## 4. @Module

`@Module` identifies a class or object that groups dependency provider methods.

It is commonly used with `@Provides` and `@Binds`.

### Example

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppName(): String {
        return "Android Application"
    }
}
```

### What is @InstallIn?

`@InstallIn` specifies which Hilt component owns the module and its provided dependencies.

Example:

```kotlin
@InstallIn(SingletonComponent::class)
```

This makes the module available in the application-level SingletonComponent and its child components.

## 5. @Provides vs @Binds

| Feature | @Provides | @Binds |
|---|---|---|
| Purpose | Creates dependency | Maps interface to implementation |
| Function | Concrete function | Abstract function |
| Module | Object/class module | Abstract module |
| Custom logic | Supported | Not supported |
| Use case | Retrofit, OkHttp, Room | Repository interface |

## 6. Quick Annotation Comparison

| Annotation | Purpose |
|---|---|
| `@Inject` | Constructor or field injection |
| `@Provides` | Manually create dependency |
| `@Binds` | Bind interface to implementation |
| `@Module` | Group dependency providers |
| `@InstallIn` | Specify Hilt component |
| `@Singleton` | Scope dependency to component lifetime |

## 7