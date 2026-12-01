# Android Dependency Injection – Basics

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. What is Dependency Injection (DI)?

**Dependency Injection** is a design pattern where a class receives its dependencies from outside instead of creating them itself.

### Without Dependency Injection

```kotlin
class UserViewModel {

    private val repository = UserRepository()

}
```

Here, ViewModel creates its own dependency.

### With Dependency Injection

```kotlin
class UserViewModel(
    private val repository: UserRepository
)
```

Here, the dependency is provided externally.

### Benefits of DI

- Loose coupling.
- Better testability.
- Code reusability.
- Easier maintenance.
- Better scalability.

## 2. Constructor Injection

Dependencies are provided through the class constructor.

It is the preferred approach because dependencies are explicit and can be immutable.

### Example

```kotlin
class UserRepository @Inject constructor(
    private val apiService: ApiService
)

class UserViewModel @Inject constructor(
    private val repository: UserRepository
)
```

With Hilt ViewModel:

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel()
```

### Advantages

- Dependencies are clearly visible.
- Supports immutable properties using `val`.
- Easy to unit test.
- Makes required dependencies explicit.
- Encourages loose coupling.

## 3. Field Injection

Dependencies are injected directly into class properties.

Commonly used for Android framework classes such as Activity, Fragment, and Service.

### Example using Hilt

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: UserRepository

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        // Use repository
    }
}
```

### Advantages

- Useful for Android framework classes.
- Dependencies are provided automatically by Hilt.
- Avoids manually creating dependencies.

### Limitations

- Dependencies are less explicit.
- Requires mutable properties such as `lateinit var`.
- Harder to test compared with constructor injection.
- Cannot use constructor injection directly for framework-created Android components.

## 4. Constructor Injection vs Field Injection

| Feature | Constructor Injection | Field Injection |
|---|---|---|
| Injection | Constructor | Class property |
| Dependencies | Explicit | Less explicit |
| Immutability | Supports val | Usually var |
| Testability | Easier | Comparatively harder |
| Required dependencies | Clearly defined | Can be unavailable before injection |
| Recommended | Yes | Android framework use cases |

## 5. Important Interview Questions

1. What is Dependency Injection?
2. Why do we need DI in Android?
3. What is the difference between Dependency Injection and Dependency Inversion?
4. What is Constructor Injection?
5. What is Field Injection?
6. Constructor Injection vs Field Injection?
7. Why is Constructor Injection preferred?
8. Why do we use `lateinit var` in Field Injection?
9. Can we use Constructor Injection in Activity?
10. How does Hilt provide dependencies?
11. How does DI improve unit testing?
12. What is the difference between manual DI and Hilt?

## 6. Key Takeaways

```text
Dependency Injection
    = Provide Dependencies Externally

Constructor Injection
    = Inject Through Constructor

Field Injection
    = Inject Through Class Properties

Constructor Injection
    = Preferred Approach

Field Injection
    = Useful for Android Framework Classes

Hilt
    = Dependency Injection Framework

Main Benefits
    = Loose Coupling + Testability + Maintainability
```

**Final Thought:**

Dependency Injection helps build loosely coupled, testable, and maintainable Android applications. Prefer Constructor Injection for regular classes and use Field Injection when working with Android framework components managed by the system.