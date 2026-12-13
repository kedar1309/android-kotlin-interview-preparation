
# MockK vs Mockito – Mocking Frameworks for Android Unit Testing

<img src="images/MockK_Mockito.png"
alt="MockK and Mockito - Mocking Frameworks for Android Unit Testing"
width="900"/>

## 1. What are MockK and Mockito?

MockK and Mockito are mocking frameworks used in unit testing.

They allow us to create fake objects for dependencies so that we can test a class in isolation.

For example, consider a ViewModel that depends on a Repository.

The Repository makes an API call. During a unit test, we don't want to make a real network request.

Instead, we create a mock Repository and define its behavior.

```text
ViewModel
    |
    v
Repository Interface
    |
    v
Mock Repository
    |
    v
Returns predefined test data
```

### Why do we need mocking?

- Avoid real network calls.
- Avoid database dependencies.
- Control dependency behavior.
- Test success and failure scenarios.
- Make unit tests faster and predictable.
- Test classes independently.

---

## 2. Mock vs Stub vs Fake vs Spy

These terms are important in interviews.

| Type | Meaning |
|---|---|
| Mock | An object used to verify interactions with dependencies. |
| Stub | An object configured to return predefined values. |
| Fake | A working but simplified implementation. |
| Spy | A wrapper around a real object that allows selected behavior to be monitored or replaced. |

### Example

Suppose a ViewModel calls a UserRepository.

- Mock: Verify that `getUser()` was called.
- Stub: Return a predefined user.
- Fake: Use an in-memory repository implementation.
- Spy: Execute real repository behavior while observing selected interactions.

A mocking framework can support multiple testing styles.

---

## 3. What is MockK?

MockK is a mocking library designed specifically for Kotlin.

It provides Kotlin-friendly syntax and supports:

- Classes and interfaces.
- Final classes and methods.
- Object and static mocking.
- Extension function mocking (with limitations).
- Coroutine suspend functions.
- Argument matching and capturing.
- Verification of method calls.

### Gradle dependency

```kotlin
dependencies {
    testImplementation("io.mockk:mockk:<version>")
}
```

Use a version compatible with your Kotlin and Gradle setup.

### Create a mock

```kotlin
val repository = mockk<UserRepository>()
```

### Define behavior

```kotlin
every {
    repository.getUser()
} returns User(
    id = 1,
    name = "John"
)
```

### Verify interaction

```kotlin
verify {
    repository.getUser()
}
```

---

## 4. What is Mockito?

Mockito is a widely used mocking framework in Java projects and also supports Kotlin.

It allows us to:

- Create mock objects.
- Define return values.
- Verify interactions.
- Capture method arguments.
- Throw exceptions from mocked methods.
- Test classes independently.

### Gradle dependency

```kotlin
dependencies {
    testImplementation("org.mockito:mockito-core:<version>")
}
```

For Kotlin-friendly APIs, Mockito-Kotlin can be used:

```kotlin
dependencies {
    testImplementation("org.mockito.kotlin:mockito-kotlin:<version>")
}
```

### Create a mock

```kotlin
val repository = mock<UserRepository>()
```

### Define behavior

```kotlin
whenever(repository.getUser()).thenReturn(
    User(
        id = 1,
        name = "John"
    )
)
```

### Verify interaction

```kotlin
verify(repository).getUser()
```

---

## 5. MockK vs Mockito

| Feature | MockK | Mockito |
|---|---|---|
| Language focus | Kotlin-first | Java-first, also supports Kotlin |
| Kotlin syntax | Very concise | Mockito-Kotlin improves syntax |
| Final classes | Supported by default | Depends on mock maker/configuration |
| Coroutines | Built-in suspend support | Requires appropriate setup |
| Mock creation | `mockk<T>()` | `mock<T>()` |
| Stubbing | `every { } returns` | `whenever().thenReturn()` |
| Verification | `verify { }` | `verify()` |
| Object mocking | `mockkObject()` | Static/object support requires configuration |
| Ecosystem | Kotlin-focused | Broad Java ecosystem |

### Which one should you choose?

**Choose MockK when:**
- Your project is Kotlin-first.
- You use suspend functions extensively.
- You want Kotlin-friendly mocking syntax.
- You need to mock Kotlin objects or final classes.

**Choose Mockito when:**
- Your project already uses Mockito.
- You work with Java and Kotlin together.
- Your team is familiar with the Mockito ecosystem.
- You want to follow an established Java testing setup.

Both are valid choices. Follow the conventions already used by your project unless there is a reason to change.

---

## 6. MockK – Important Operations

### 6.1 Create a mock

```kotlin
val api = mockk<UserApi>()
```

### 6.2 Stub a method

```kotlin
every {
    api.getUser(1)
} returns User(1, "John")
```

### 6.3 Return different values

```kotlin
every {
    api.getUser(any())
} returns User(1, "John")
```

### 6.4 Throw an exception

```kotlin
every {
    api.getUser(1)
} throws RuntimeException("Network error")
```

### 6.5 Verify a method call

```kotlin
verify {
    api.getUser(1)
}
```

### 6.6 Verify call count

```kotlin
verify(exactly = 1) {
    api.getUser(1)
}
```

### 6.7 Relaxed mock

```kotlin
val api = mockk<UserApi>(relaxed = true)
```

A relaxed mock provides default return values for many calls, reducing the need to stub every method.

Use it carefully: it can hide missing test setup.

### 6.8 Capture arguments

```kotlin
val slot = slot<Int>()

every {
    api.getUser(capture(slot))
} returns User(1, "John")

api.getUser(10)

assertEquals(10, slot.captured)
```

---

## 7. Mockito – Important Operations

### 7.1 Create a mock

```kotlin
val api = mock<UserApi>()
```

### 7.2 Stub a method

```kotlin
whenever(api.getUser(1)).thenReturn(
    User(1, "John")
)
```

### 7.3 Return different values

```kotlin
whenever(api.getUser(any())).thenReturn(
    User(1, "John")
)
```

### 7.4 Throw an exception

```kotlin
whenever(api.getUser(1)).thenThrow(
    RuntimeException("Network error")
)
```

### 7.5 Verify a method call

```kotlin
verify(api).getUser(1)
```

### 7.6 Verify call count

```kotlin
verify(api, times(1)).getUser(1)
```

### 7.7 Capture arguments

```kotlin
val captor = argumentCaptor<Int>()

verify(api).getUser(captor.capture())

assertEquals(10, captor.firstValue)
```

For suspend functions, use the appropriate coroutine-aware APIs and test setup.

---

## 8. MockK vs Mockito – Quick Syntax Comparison

| Operation | MockK | Mockito-Kotlin |
|---|---|---|
| Create mock | `mockk<T>()` | `mock<T>()` |
| Stub | `every { ... } returns value` | `whenever(...).thenReturn(value)` |
| Verify | `verify { ... }` | `verify(mock).method()` |
| Throw exception | `throws exception` | `thenThrow(exception)` |
| Any argument | `any()` | `any()` |
| Capture | `slot<T>()` | `argumentCaptor<T>()` |
| Call count | `verify(exactly = 1)` | `times(1)` |

---

## 9. Real Android Example – ViewModel Testing with MockK

Consider an application with this architecture:

```text
        UI (Compose)
             |
             v
          ViewModel
             |
             v
        Repository
             |
             v
          Retrofit
             |
             v
         Remote API
```

During a unit test, we should not call the real API.

Instead, we mock the Repository.

### User model

```kotlin
data class User(
    val id: Int,
    val name: String
)
```

### Repository

```kotlin
interface UserRepository {
    suspend fun getUser(): User
}
```

### ViewModel

```kotlin
class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)

    val user: StateFlow<User?> = _user

    fun loadUser() {
        viewModelScope.launch {
            _user.value = repository.getUser()
        }
    }
}
```

### Unit test using MockK

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    private val repository = mockk<UserRepository>()

    private lateinit var viewModel: UserViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(
            StandardTestDispatcher()
        )

        viewModel = UserViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadUser should update user state`() = runTest {

        // Arrange
        val expectedUser = User(
            id = 1,
            name = "John"
        )

        coEvery {
            repository.getUser()
        } returns expectedUser

        // Act
        viewModel.loadUser()

        advanceUntilIdle()

        // Assert
        assertEquals(
            expectedUser,
            viewModel.user.value
        )

        coVerify(exactly = 1) {
            repository.getUser()
        }
    }
}
```

### Important dependencies

```kotlin
dependencies {
    testImplementation("io.mockk:mockk:<version>")

    testImplementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>"
    )

    testImplementation("junit:junit:4.13.2")
}
```

Use versions compatible with your project.

**Important:** The example uses JUnit 4, MockK, and coroutine test utilities. It demonstrates ViewModel behavior without making a real network request.

---

## 10. Testing Suspend Functions

One important difference when testing Kotlin coroutines is that suspend functions need coroutine-aware mocking.

### MockK

Use `coEvery` to stub suspend functions.

```kotlin
coEvery {
    repository.getUser()
} returns User(1, "John")
```

Use `coVerify` to verify suspend calls.

```kotlin
coVerify {
    repository.getUser()
}
```

### Mockito

With Mockito-Kotlin, use coroutine-compatible stubbing and verification inside a coroutine test.

```kotlin
@Test
fun `load user test`() = runTest {

    whenever(repository.getUser()).thenReturn(
        User(1, "John")
    )

    val result = repository.getUser()

    assertEquals("John", result.name)

    verify(repository).getUser()
}
```

For suspend methods, ensure your Mockito and Mockito-Kotlin versions support the APIs you use. Use `runTest` to control coroutine execution.

---

## 11. Common Mistakes

### Mistake 1: Mocking everything

Don't mock simple data classes or every object in your application.

Mock dependencies at meaningful boundaries.

### Mistake 2: Testing implementation details

Prefer testing observable behavior instead of private methods or internal implementation.

### Mistake 3: Forgetting to verify interactions

When interaction is important, verify that the expected dependency method was called.

### Mistake 4: Using relaxed mocks everywhere

Relaxed mocks can hide missing stubbing and unexpected calls.

### Mistake 5: Not testing failure scenarios

Test:
- Successful responses.
- Network errors.
- Empty responses.
- Invalid input.
- Unexpected exceptions.

### Mistake 6: Mixing real and mocked dependencies unnecessarily

Keep unit tests isolated and deterministic.

---

## 12. Common Interview Questions

### Basic

1. What is mocking?
2. What is the difference between MockK and Mockito?
3. What is the difference between a mock and a stub?
4. What is a relaxed mock?
5. What is the purpose of `every { }`?
6. What is the purpose of `verify { }`?

### Intermediate

1. How do you mock a suspend function in MockK?
2. What is the difference between `every` and `coEvery`?
3. What is the difference between `verify` and `coVerify`?
4. How do you capture arguments using MockK?
5. How do you mock a Repository in ViewModel tests?
6. How do you test API failures without making real network calls?

### Advanced

1. How do you test a ViewModel that uses StateFlow?
2. How do you test concurrent coroutine operations?
3. How do you mock Kotlin object declarations?
4. What are the risks of relaxed mocks?
5. When should you use a fake instead of a mock?
6. How do you avoid flaky unit tests?
7. How do you test retry and token-refresh behavior?
8. How do you test a Repository that combines Room and Retrofit?

---

## 13. Best Practices

1. Mock external dependencies, not every class.
2. Prefer behavior-based tests.
3. Use descriptive test names.
4. Keep each test independent.
5. Use `coEvery` and `coVerify` for MockK suspend functions.
6. Use coroutine test dispatchers for deterministic execution.
7. Test success, failure, and edge cases.
8. Avoid unnecessary relaxed mocks.
9. Use real implementations for simple value objects.
10. Keep tests fast and maintainable.

---

## 14. References

### Official Documentation

**MockK**
- [MockK GitHub Repository](https://github.com/mockk/mockk)
- [MockK Documentation](https://mockk.io/)

**Mockito**
- [Mockito GitHub Repository](https://github.com/mockito/mockito)
- [Mockito Documentation](https://site.mockito.org/)
- [Mockito-Kotlin GitHub Repository](https://github.com/mockito/mockito-kotlin)

**Android Testing**
- [Android Developers – Testing](https://developer.android.com/training/testing)
- [Android Developers – Local Unit Tests](https://developer.android.com/training/testing/local-tests)
- [Kotlin Coroutines Testing](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)

---

## 15. Key Takeaways

- MockK and Mockito help isolate the class under test from its dependencies.
- MockK provides Kotlin-friendly syntax and built-in coroutine mocking.
- Mockito is widely used across Java and Kotlin projects.
- Use mocks to control dependency behavior and verify important interactions.
- Combine JUnit, MockK or Mockito, and coroutine test utilities for effective Android unit testing.

**Remember:** A good unit test should verify the behavior of your code, not simply verify that a method was called.
