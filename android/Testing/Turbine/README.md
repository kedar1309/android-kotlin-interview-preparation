
# Turbine – Testing Kotlin Flow and StateFlow in Android

<img src="images/Turbine.png"
alt="Turbine - Testing Kotlin Flow and StateFlow in Android"
width="900"/>

## 1. What is Turbine?

Turbine is a Kotlin library that makes testing Kotlin Flow easier.

It provides a simple API to collect Flow emissions and assert their values, order, completion, and errors.

In Android applications, we commonly use:
- Flow
- StateFlow
- SharedFlow
- Kotlin Coroutines
- ViewModels exposing UI state

Testing these asynchronous streams using ordinary collection can be difficult because Flow may emit multiple values over time.

Turbine simplifies this by allowing us to test emissions using `awaitItem()`, `awaitComplete()`, and `awaitError()`.

### Why do we need Turbine?

Without Turbine:
- Testing asynchronous Flow emissions can be complicated.
- We need to manage collection manually.
- Timing and cancellation can make tests difficult.
- Verifying emission order requires extra code.

With Turbine:
- Collect Flow emissions easily.
- Verify exact values and order.
- Test StateFlow updates.
- Test completion and errors.
- Write readable coroutine tests.

---

## 2. Gradle Dependencies

Add Turbine and coroutine testing dependencies.

```kotlin
dependencies {
    testImplementation("app.cash.turbine:turbine:<version>")

    testImplementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>"
    )

    testImplementation("junit:junit:4.13.2")
}
```

Use versions compatible with your Kotlin and Coroutines setup.

Official repository:

https://github.com/cashapp/turbine

---

## 3. Basic Flow Testing

Let's start with a simple Flow.

### Production code

```kotlin
class UserRepository {

    fun getUserNames(): Flow<String> = flow {
        emit("Kedar")
        emit("John")
        emit("David")
    }
}
```

### Test using Turbine

```kotlin
@Test
fun `getUserNames should emit expected names`() = runTest {

    val repository = UserRepository()

    repository.getUserNames().test {

        assertEquals("Kedar", awaitItem())
        assertEquals("John", awaitItem())
        assertEquals("David", awaitItem())

        awaitComplete()
    }
}
```

### Execution flow

```text
Start Test
    |
    v
Collect Flow using test {}
    |
    v
Receive first emission
    |
    v
awaitItem() -> Kedar
    |
    v
awaitItem() -> John
    |
    v
awaitItem() -> David
    |
    v
awaitComplete()
    |
    v
Test Passed
```

Turbine automatically manages Flow collection within the test block.

---

## 4. Important Turbine APIs

| API | Purpose |
|---|---|
| `test { }` | Collect a Flow and make assertions |
| `awaitItem()` | Wait for the next emitted value |
| `expectItem()` | Assert that the next item is immediately available |
| `awaitComplete()` | Wait for Flow completion |
| `awaitError()` | Wait for and return the Flow error |
| `expectNoEvents()` | Verify that no event is immediately available |
| `cancelAndIgnoreRemainingEvents()` | Cancel collection and ignore remaining events |
| `ensureAllEventsConsumed()` | Verify that all events have been consumed |

### 4.1 awaitItem()

Waits for the next emitted value.

```kotlin
flowOf(10, 20, 30).test {

    assertEquals(10, awaitItem())
    assertEquals(20, awaitItem())
    assertEquals(30, awaitItem())
}
```

### 4.2 awaitComplete()

Verifies that the Flow completes.

```kotlin
flowOf("Android", "Kotlin").test {

    assertEquals("Android", awaitItem())
    assertEquals("Kotlin", awaitItem())

    awaitComplete()
}
```

### 4.3 awaitError()

Verifies that the Flow terminates with an error.

```kotlin
@Test
fun `flow should emit error`() = runTest {

    val exception = RuntimeException("Something went wrong")

    flow<String> {
        throw exception
    }.test {

        val error = awaitError()

        assertEquals(exception, error)
    }
}
```

### 4.4 expectNoEvents()

Verifies that there are no immediately available events.

```kotlin
flowOf(1).test {

    assertEquals(1, awaitItem())

    expectNoEvents()
}
```

This is useful when testing event ordering and ensuring no unexpected emissions are available.

### 4.5 cancelAndIgnoreRemainingEvents()

Useful for infinite or long-running Flows.

```kotlin
flow {
    repeat(100) {
        emit(it)
    }
}.test {

    assertEquals(0, awaitItem())
    assertEquals(1, awaitItem())

    cancelAndIgnoreRemainingEvents()
}
```

Use it when the test intentionally does not need to consume every remaining event.

---

## 5. Testing StateFlow

StateFlow always has an initial value.

Suppose we have a CounterViewModel.

### ViewModel

```kotlin
class CounterViewModel : ViewModel() {

    private val _count = MutableStateFlow(0)

    val count: StateFlow<Int> = _count

    fun increment() {
        _count.value++
    }
}
```

### Test using Turbine

```kotlin
@Test
fun `count should emit updated values`() = runTest {

    val viewModel = CounterViewModel()

    viewModel.count.test {

        // Initial value
        assertEquals(0, awaitItem())

        // Update state
        viewModel.increment()

        // Updated value
        assertEquals(1, awaitItem())

        viewModel.increment()

        assertEquals(2, awaitItem())

        cancelAndIgnoreRemainingEvents()
    }
}
```

### Expected emissions

```text
Initial State
     |
     v
    0
     |
     v
increment()
     |
     v
    1
     |
     v
increment()
     |
     v
    2
```

### Important StateFlow behavior

StateFlow:
- Always has an initial value.
- Replays the latest value to new collectors.
- Conflates equal consecutive values.
- Is hot and does not complete normally.

Because StateFlow is conflated, a slow collector may not receive every intermediate update.

Tests should assert the state behavior the application actually requires, rather than assuming every assignment becomes a separate emission.

---

## 6. Testing SharedFlow

SharedFlow is useful for broadcasting events to multiple collectors.

Example:

```kotlin
class EventViewModel {

    private val _events = MutableSharedFlow<String>()

    val events = _events.asSharedFlow()

    suspend fun sendEvent(event: String) {
        _events.emit(event)
    }
}
```

Test:

```kotlin
@Test
fun `events should be emitted correctly`() = runTest {

    val viewModel = EventViewModel()

    viewModel.events.test {

        viewModel.sendEvent("Navigate")
        assertEquals("Navigate", awaitItem())

        viewModel.sendEvent("ShowMessage")
        assertEquals("ShowMessage", awaitItem())

        cancelAndIgnoreRemainingEvents()
    }
}
```

Important: A default `MutableSharedFlow()` has no replay and no extra buffer. Emissions made before a subscriber starts collecting may not be received.

Start collection before emitting events when testing this behavior.

---

## 7. Testing Flow Transformations

Turbine is also useful for testing Flow operators.

### map()

```kotlin
@Test
fun `map should transform values`() = runTest {

    flowOf(1, 2, 3)
        .map { it * 2 }
        .test {

            assertEquals(2, awaitItem())
            assertEquals(4, awaitItem())
            assertEquals(6, awaitItem())

            awaitComplete()
        }
}
```

### filter()

```kotlin
@Test
fun `filter should return even numbers`() = runTest {

    flowOf(1, 2, 3, 4, 5, 6)
        .filter { it % 2 == 0 }
        .test {

            assertEquals(2, awaitItem())
            assertEquals(4, awaitItem())
            assertEquals(6, awaitItem())

            awaitComplete()
        }
}
```

### debounce()

For time-dependent operators, use virtual time.

```kotlin
@Test
fun `debounce should emit latest value`() = runTest {

    flow {
        emit("A")
        delay(100)
        emit("AB")
        delay(100)
        emit("ABC")
    }
        .debounce(200)
        .test {

            advanceTimeBy(300)

            assertEquals("ABC", awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
}
```

Virtual-time tests should advance the test scheduler enough to trigger the operator's timer and pending collection work. Avoid real `Thread.sleep()` calls.

---

## 8. Turbine with ViewModel and Repository

Consider a typical Android architecture:

```text
Compose UI
    |
    v
ViewModel
    |
    v
Repository
    |
    v
Remote API
```

We want to test the ViewModel without making real network requests.

### Repository

```kotlin
interface UserRepository {
    fun getUsers(): Flow<List<String>>
}
```

### ViewModel

```kotlin
class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    val users: StateFlow<List<String>> =
        repository.getUsers()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
}
```

### Test with a fake repository

```kotlin
class FakeUserRepository : UserRepository {

    override fun getUsers(): Flow<List<String>> = flow {
        emit(listOf("Kedar", "John"))
        emit(listOf("Kedar", "John", "David"))
    }
}
```

Test:

```kotlin
@Test
fun `users should emit repository updates`() = runTest {

    val repository = FakeUserRepository()

    val viewModel = UserViewModel(repository)

    viewModel.users.test {

        // Initial StateFlow value
        assertEquals(emptyList<String>(), awaitItem())

        // First repository emission
        assertEquals(
            listOf("Kedar", "John"),
            awaitItem()
        )

        // Second repository emission
        assertEquals(
            listOf("Kedar", "John", "David"),
            awaitItem()
        )

        cancelAndIgnoreRemainingEvents()
    }
}
```

Note: `WhileSubscribed` starts upstream collection when a subscriber is active. Turbine's `test {}` block provides that collector.

---

## 9. Turbine vs Manual Flow Testing

| Feature | Manual Flow Testing | Turbine |
|---|---|---|
| Collection | Manual collector | `test {}` |
| Assertions | Manual synchronization | `awaitItem()` |
| Emission order | More setup | Straightforward |
| Completion | Manual handling | `awaitComplete()` |
| Errors | Manual handling | `awaitError()` |
| Readability | Can become verbose | Concise |
| Coroutine testing | Requires test utilities | Works with coroutine test utilities |

Turbine does not replace JUnit or `kotlinx-coroutines-test`.

They work together:

- JUnit runs the test.
- `kotlinx-coroutines-test` controls coroutine execution and virtual time.
- Turbine collects Flow emissions and provides assertions.

---

## 10. Best Practices

1. Use `runTest` for coroutine-based unit tests.
2. Prefer `test {}` for collecting Flow emissions.
3. Assert emissions in the expected order.
4. Test initial StateFlow values.
5. Remember that StateFlow conflates equal values.
6. Test errors and completion explicitly.
7. Use `cancelAndIgnoreRemainingEvents()` when intentionally stopping collection.
8. Avoid real delays and `Thread.sleep()`.
9. Use virtual time for debounce, timeout, and delay tests.
10. Use fake repositories when they make tests simpler and more realistic.

---

## 11. Common Interview Questions

### Basic

1. What is Turbine?
2. Why do we use Turbine?
3. What is the purpose of `awaitItem()`?
4. What is the difference between `awaitComplete()` and `awaitError()`?
5. Can Turbine test StateFlow?

### Intermediate

1. How do you test a Flow with multiple emissions?
2. How do you test a StateFlow's initial value?
3. How do you test SharedFlow?
4. How do you test Flow transformations?
5. What is the difference between `expectItem()` and `awaitItem()`?
6. How do you cancel Flow collection in a test?

### Advanced

1. How do you test a ViewModel exposing StateFlow?
2. How do you test debounce using virtual time?
3. How do you test a Flow that never completes?
4. How does StateFlow conflation affect tests?
5. How do you test a Flow that emits an exception?
6. How do you test `stateIn()` and `shareIn()`?
7. How do you avoid flaky coroutine tests?
8. What is the relationship between Turbine and `kotlinx-coroutines-test`?

---

## 12. References

### Official Documentation

- [Turbine GitHub Repository](https://github.com/cashapp/turbine)
- [Turbine README and Usage Examples](https://github.com/cashapp/turbine#readme)
- [Kotlin Coroutines Testing](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)
- [Kotlin Flow Documentation](https://kotlinlang.org/docs/flow.html)
- [Android Developers – Testing](https://developer.android.com/training/testing)

---

## 13. Key Takeaways

- Turbine simplifies testing Kotlin Flow, StateFlow, and SharedFlow.
- `test {}` collects the Flow and provides a test scope.
- `awaitItem()` verifies the next emitted value.
- `awaitComplete()` and `awaitError()` verify terminal events.
- `runTest` and virtual time help make coroutine tests deterministic.
- Turbine works alongside JUnit and `kotlinx-coroutines-test`.

**Remember:** Turbine helps you test not just what a Flow emits, but also when, in what order, and how it completes or fails.
