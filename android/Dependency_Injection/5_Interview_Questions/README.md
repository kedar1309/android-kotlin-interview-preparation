# Android Dependency Injection – Interview Questions

## 1. Dependency Injection Basics

**Q1. What is Dependency Injection (DI)?**

DI is a design pattern where a class receives its dependencies from outside instead of creating them internally.

**Q2. Why do we need Dependency Injection?**

- Loose coupling.
- Better testability.
- Code reusability.
- Easier maintenance.
- Better scalability.

**Q3. What is the difference between DI and Dependency Inversion?**

- DI is a technique for providing dependencies.
- Dependency Inversion is a SOLID principle that encourages high-level modules to depend on abstractions rather than concrete implementations.

**Q4. What are the types of Dependency Injection?**

1. Constructor Injection.
2. Field Injection.
3. Method Injection.

**Q5. Constructor Injection vs Field Injection?**

| Constructor Injection | Field Injection |
|---|---|
| Inject through constructor | Inject through properties |
| Dependencies are explicit | Dependencies are less explicit |
| Supports immutable properties | Usually requires mutable properties |
| Easier to test | Comparatively harder to test |
| Preferred approach | Useful for Android framework classes |

**Q6. What is Service Locator?**

Service Locator is a pattern where a class requests dependencies from a central registry instead of receiving them directly.

**Q7. DI vs Service Locator?**

- DI: Dependencies are provided externally.
- Service Locator: Classes actively request dependencies.

---

## 2. Dagger vs Hilt

**Q8. What is Dagger?**

Dagger is a compile-time dependency injection framework for Java and Kotlin applications.

**Q9. What is Hilt?**

Hilt is an Android dependency injection library built on top of Dagger. It simplifies dependency injection by providing predefined components and Android integration.

**Q10. Dagger vs Hilt?**

| Dagger | Hilt |
|---|---|
| General-purpose DI framework | Android-focused DI framework |
| Manual component setup | Predefined components |
| More configuration | Less boilerplate |
| Flexible component creation | Standardized Android lifecycle integration |

**Q11. Why use Hilt instead of manual DI?**

- Reduces boilerplate.
- Manages dependency lifecycles.
- Provides Android component integration.
- Simplifies ViewModel injection.
- Improves maintainability.

---

## 3. Hilt Annotations

**Q12. What is @Inject?**

Used for constructor injection and field injection.

```kotlin
class UserRepository @Inject constructor(
    private val apiService: ApiService
)
```

**Q13. What is @Module?**

Defines a class or object that groups dependency provider methods.

**Q14. What is @Provides?**

Used to manually create dependencies, especially third-party objects.

```kotlin
@Provides
@Singleton
fun provideRetrofit(): Retrofit {
    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .build()
}
```

**Q15. What is @Binds?**

Maps an interface to its implementation.

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindRepository(
        impl: UserRepositoryImpl
    ): UserRepository
}
```

**Q16. @Provides vs @Binds?**

| @Provides | @Binds |
|---|---|
| Creates dependency manually | Maps interface to implementation |
| Concrete function | Abstract function |
| Supports custom creation logic | No manual creation logic |
| Useful for Retrofit and Room | Useful for Repository interfaces |

**Q17. What is @InstallIn?**

Specifies the Hilt component in which