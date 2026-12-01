# Hilt – Dependency Injection Scopes (Android)

<img src="images/Android Hilt Scopes Guide.png"
alt="Android Hilt Dependency Injection Scopes – Singleton, ActivityRetainedScoped and ViewModelScoped"
width="900"/>

## 1. What are Scopes in Hilt?

Scopes define how long a dependency instance lives and how long it is shared within a Hilt component.

Hilt uses scopes to manage dependency lifetimes and avoid unnecessary object creation.

Three important scopes:

- `@Singleton`
- `@ActivityRetainedScoped`
- `@ViewModelScoped`

## 2. @Singleton

`@Singleton` creates one dependency instance per SingletonComponent instance, typically for the lifetime of the application process.

**Use cases:**
- Retrofit
- OkHttpClient
- Room Database
- Shared Repository
- Application-level dependencies

### Example

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiService(): ApiService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .build()
            .create(ApiService::class.java)
    }
}
```

**Remember:** One shared instance across the application within the same SingletonComponent.

## 3. @ActivityRetainedScoped

`@ActivityRetainedScoped` creates one instance per ActivityRetainedComponent.

The instance survives Activity configuration changes, such as screen rotation.

It is shared by ViewModels belonging to the same Activity.

**Use cases:**
- User session management
- In-memory cache
- Activity-level shared data
- Objects that should survive configuration changes

### Example

```kotlin
@Module
@InstallIn(ActivityRetainedComponent::class)
object SessionModule {

    @Provides
    @ActivityRetainedScoped
    fun provideUserSession(): UserSession {
        return UserSession()
    }
}
```

**Remember:** Survives configuration changes but is cleared when the Activity is permanently finished.

## 4. @ViewModelScoped

`@ViewModelScoped` creates one dependency instance per Hilt ViewModelComponent.

The same dependency instance is shared within that ViewModel's dependency graph.

It is cleared when the ViewModel is cleared.

**Use cases:**
- ViewModel-specific use cases
- Screen-specific helpers
- ViewModel-level data managers
- Dependencies shared within one ViewModel

### Example

```kotlin
@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {

    @Provides
    @ViewModelScoped
    fun provideGetUserUseCase(
        repository: UserRepository
    ): GetUserUseCase {
        return GetUserUseCase(repository)
    }
}
```

**Remember:** One instance per ViewModel, not shared across different ViewModels.

## 5. Hilt Component Hierarchy

```text
SingletonComponent
    |
    | @Singleton
    |
    v
ActivityRetainedComponent
    |
    | @ActivityRetainedScoped
    |
    v
ViewModelComponent
    |
    | @ViewModelScoped
    |
    v
ViewModel
```

Each component has its own lifecycle and scope.

## 6. Scope Comparison

| Feature | @Singleton | @ActivityRetainedScoped | @ViewModelScoped |
|---|---|---|---|
| Component | SingletonComponent | ActivityRetainedComponent | ViewModelComponent |
| Instance lifetime | Application process | Activity retained lifetime | ViewModel lifetime |
| Shared across | Entire app | ViewModels of same Activity | Same ViewModel graph |
| Screen rotation | Survives | Survives | Survives |
| Activity finished | Remains while app process lives | Cleared when retained Activity is destroyed | Depends on ViewModel lifecycle |
| Use case | Retrofit, Room | Session, cache | Use cases, helpers |

## 7. Important Lifecycle Differences

| Event | Singleton | ActivityRetained | ViewModel |
|---|---|---|---|
| App launch | Created | Created when needed | Created when needed |
| Screen rotation | Same instance | Same instance | Same ViewModel instance |
| Activity finish | Same instance | Cleared when retained Activity is destroyed | Cleared when ViewModel is cleared |
| App process death | Destroyed | Destroyed | Destroyed |

**Important:** These scopes do not persist objects across application process death.

## 8. Important Interview Questions

1. What are scopes in Hilt?
2. What is the difference between @Singleton and @ActivityRetainedScoped?
3. What is the difference between @ActivityRetainedScoped and @ViewModelScoped?
4. Does @Singleton survive Activity recreation?
5. Does @ActivityRetainedScoped survive screen rotation?
6. Is @ViewModelScoped shared between multiple ViewModels?
7. When is ViewModelComponent destroyed?
8. Which scope would you use for Retrofit?
9. Which scope would you use for a user session?
10. Which scope would you use for a ViewModel-specific use case?

## 9. Key Takeaways

```text
@Singleton
    = One Instance Per Application Component

@ActivityRetainedScoped
    = One Instance Per Retained Activity

@ViewModelScoped
    = One Instance Per ViewModel

Screen Rotation
    = All Three Can Retain Their Instances

Activity Finished
    = ActivityRetained Scope Ends

ViewModel Cleared
    = ViewModel Scope Ends

Process Death
    = All Instances Destroyed
```

**Final Thought:**

Choose the Hilt scope based on the expected lifetime and sharing requirements of the dependency.

- Use `@Singleton` for application-wide dependencies.
- Use `@ActivityRetainedScoped` for dependencies shared across ViewModels of the same Activity.
- Use `@ViewModelScoped` for dependencies specific to one ViewModel.