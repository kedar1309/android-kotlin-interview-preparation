# Kotlin Flow – Android

<img src="images/Android Kotlin Flow Guide.png"
alt="Android Kotlin Flow Guide"
width="900"/>

## 1. What is Kotlin Flow?

**Kotlin Flow** is an asynchronous data stream API provided by Kotlin Coroutines.

It allows developers to emit multiple values sequentially over time and process them asynchronously.

Flow is commonly used in Android applications for:

- API responses.
- Database observations using Room.
- UI state management.
- Search functionality.
- Real-time data updates.
- Reactive programming.

### Why do we need Flow?

Traditional function calls return a single result.

However, modern Android applications frequently need continuous updates.

For example:
- Search results change as the user types.
- Database records change when data is updated.
- Network connectivity changes.
- UI state changes over time.

Flow provides a structured and coroutine-based approach to handle these asynchronous streams.

## 2. Key Characteristics of Flow

1. **Cold Stream:** Flow starts executing when collected.
2. **Multiple Values:** Can emit multiple values over time.
3. **Asynchronous:** Supports asynchronous data processing.
4. **Sequential:** Values are processed sequentially by default.
5. **Operators:** Supports map, filter, debounce, combine, etc.
6. **Cancellation:** Supports coroutine cancellation.
7. **Exception Handling:** Supports catch and other error-handling mechanisms.
8. **Backpressure:** Supports suspending emission and configurable buffering.

## 3. How Flow Works

```text
       Data Source
      (API / Room DB)
             |
             v
         Flow<T>
       (Emit Values)
             |
             v
       Flow Operators
     (map / filter / etc.)
             |
             v
         Collector
      (collect / launchIn)
             |
             v
       Process Data
```

Flow is cold by default.

This means the flow builder does not execute its upstream code until a collector starts collecting it.

## 4. Create a Flow

The `flow {}` builder creates a cold Flow.

```kotlin
fun getNumbers(): Flow<Int> = flow {

    emit(1)
    emit(2)
    emit(3)
    emit(4)
    emit(5)
}
```

### Collect Flow

```kotlin
viewModelScope.launch {

    getNumbers().collect { value ->
        println(value)
    }
}
```

Output:

```text
1
2
3
4
5
```

The `emit()` function sends values downstream, while `collect()` receives them.

## 5. Flow Builders

Kotlin provides different builders to create Flow streams.

| Builder | Description |
|---|---|
| `flow {}` | Creates a custom cold Flow |
| `flowOf()` | Creates a Flow from fixed values |
| `asFlow()` | Converts collections or sequences into Flow |
| `channelFlow {}` | Supports concurrent emissions using a channel |
| `callbackFlow {}` | Converts callback-based APIs into Flow |

### A. flow {}

```kotlin
fun getUsers(): Flow<List<User>> = flow {

    emit(apiService.getUsers())
}
```

Useful for creating custom asynchronous streams.

### B. flowOf()

```kotlin
val numbers = flowOf(1, 2, 3, 4, 5)
```

Useful for emitting a fixed set of values.

### C. asFlow()

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)
    .asFlow()
```

Converts a collection into a Flow.

### D. channelFlow()

```kotlin
fun getMessages(): Flow<String> = channelFlow {

    launch {
        send("Message 1")
    }

    launch {
        send("Message 2")
    }
}
```

Useful when multiple coroutines need to send values concurrently.

The emission order is not guaranteed in this example.

### E. callbackFlow()

```kotlin
fun observeConnectivity(): Flow<Boolean> =
    callbackFlow {

        val listener = object : NetworkListener {

            override fun onConnected() {
                trySend(true)
            }

            override fun onDisconnected() {
                trySend(false)
            }
        }

        registerListener(listener)

        awaitClose {
            unregisterListener(listener)
        }
    }
```

Useful for converting callback-based APIs into Flow.

`awaitClose` ensures that the listener is removed when collection is cancelled.

## 6. Common Flow Operators

Flow operators transform, filter, combine, and control emitted values.

### A. map()

Transforms each emitted value.

```kotlin
flowOf(1, 2, 3)
    .map { it * 2 }
    .collect { println(it) }
```

Output:

```text
2
4
6
```

### B. filter()

Emits only values that satisfy a condition.

```kotlin
flowOf(1, 2, 3, 4, 5)
    .filter { it % 2 == 0 }
    .collect { println(it) }
```

Output:

```text
2
4
```

### C. transform()

Allows emitting zero, one, or multiple values for each upstream value.

```kotlin
flowOf(1, 2, 3)
    .transform { value ->
        emit(value)
        emit(value * 10)
    }
    .collect { println(it) }
```

### D. debounce()

Emits a value only after a specified period of inactivity.

Commonly used in search functionality.

```kotlin
searchQuery
    .debounce(300)
    .collectLatest { query ->
        searchUsers(query)
    }
```

Useful for avoiding unnecessary API requests while typing.

### E. distinctUntilChanged()

Prevents consecutive duplicate values.

```kotlin
flowOf(1, 1, 2, 2, 3)
    .distinctUntilChanged()
    .collect { println(it) }
```

Output:

```text
1
2
3
```

### F. flatMapLatest()

Switches to a new Flow and cancels the previous Flow when a new value arrives.

```kotlin
searchQuery
    .flatMapLatest { query ->
        repository.searchUsers(query)
    }
    .collect { users ->
        updateUI(users)
    }
```

Very useful for search screens and autocomplete functionality.

### G. combine()

Combines the latest values from multiple Flows.

```kotlin
combine(
    userFlow,
    settingsFlow
) { user, settings ->

    UserScreenState(
        user = user,
        settings = settings
    )

}.collect { state ->
    updateUI(state)
}
```

### H. zip()

Pairs values from two Flows based on their emission order.

```kotlin
val flow1 = flowOf(1, 2, 3)
val flow2 = flowOf("A", "B", "C")

flow1.zip(flow2) { number, letter ->
    "$number-$letter"
}.collect {
    println(it)
}
```

Output:

```text
1-A
2-B
3-C
```

### I. catch()

Handles upstream exceptions.

```kotlin
getUsers()
    .catch { exception ->
        emit(emptyList())
    }
    .collect { users ->
        updateUI(users)
    }
```

`catch` handles upstream exceptions, not exceptions thrown downstream by the collector.

### J. onStart()

Executes an action before upstream emissions.

```kotlin
getUsers()
    .onStart {
        showLoading()
    }
    .collect {
        hideLoading()
    }
```

### K. onEach()

Performs an action for every emitted value without changing the emitted value.

```kotlin
getUsers()
    .onEach {
        println("Received users")
    }
    .collect()
```

## 7. Cold Flow vs Hot Flow

One of the most important Kotlin Flow interview topics.

### Cold Flow

- Starts when collected.
- Each collector triggers a new execution.
- Does not automatically share emissions.
- Example: `flow {}`.

```kotlin
val numbers = flow {

    println("Flow Started")

    emit(1)
    emit(2)
}
```

Every new collector starts the flow again.

### Hot Flow

- Exists independently of individual collectors.
- Can share emissions between multiple collectors.
- Does not restart its upstream independently for each collector.
- Examples: StateFlow and SharedFlow.

| Feature | Cold Flow | Hot Flow |
|---|---|---|
| Execution | On collection | Independent of collector |
| Sharing | No automatic sharing | Can share emissions |
| Multiple collectors | Separate upstream collection | Shared stream |
| Initial value | Not required | Depends on type |
| Examples | Flow | StateFlow, SharedFlow |

## 8. StateFlow

StateFlow is a hot Flow designed to represent and expose state.

Characteristics:

- Requires an initial value.
- Always holds the latest value.
- Replays the latest value to new collectors.
- Emits updates when its value changes.
- Useful for UI state management.

### Example

```kotlin
class UserViewModel : ViewModel() {

    private val _userName =
        MutableStateFlow("Guest")

    val userName = _userName.asStateFlow()

    fun updateUserName(name: String) {
        _userName.value = name
    }
}
```

Collect StateFlow:

```kotlin
viewModelScope.launch {

    userName.collect { name ->
        println(name)
    }
}
```

StateFlow uses equality-based conflation. Assigning a value equal to the current value does not produce another emission.

## 9. SharedFlow

SharedFlow is a hot Flow used to broadcast values to multiple collectors.

Characteristics:

- Does not require an initial value.
- Supports configurable replay.
- Supports multiple collectors.
- Useful for events and shared streams.
- Can configure extra buffer capacity.

### Example

```kotlin
class UserViewModel : ViewModel() {

    private val _events =
        MutableSharedFlow<String>()

    val events = _events.asSharedFlow()

    fun sendEvent() {

        viewModelScope.launch {
            _events.emit("User Saved")
        }
    }
}
```

Collect SharedFlow:

```kotlin
viewModelScope.launch {

    events.collect { event ->
        println(event)
    }
}
```

With the default replay value of zero, a new collector does not receive previously emitted values.

## 10. StateFlow vs SharedFlow

| Feature | StateFlow | SharedFlow |
|---|---|---|
| Type | Hot Flow | Hot Flow |
| Initial Value | Required | Not required |
| Latest Value | Always available | Depends on replay |
| Replay | Always 1 | Configurable |
| Use Case | UI State | Events / Shared Streams |
| Duplicate Values | Equality-conflated | Depends on configuration |

### When to use StateFlow?

Use StateFlow for:
- Loading state.
- API response state.
- User profile state.
- Screen state.
- Form state.

### When to use SharedFlow?

Use SharedFlow for:
- Navigation events.
- Snackbar messages.
- One-time UI events.
- Broadcasting events to multiple collectors.

## 11. stateIn() vs shareIn()

Both operators convert a cold Flow into a hot Flow within a given CoroutineScope.

### stateIn()

Converts Flow into StateFlow.

```kotlin
val users: StateFlow<List<User>> =
    repository.getUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
```

Characteristics:
- Maintains the latest state.
- Requires an initial value.
- Replays the latest value.
- Useful for UI state.

### shareIn()

Converts Flow into SharedFlow.

```kotlin
val events: SharedFlow<String> =
    repository.getEvents()
        .shareIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            replay = 0
        )
```

Characteristics:
- Shares upstream emissions.
- Supports configurable replay.
- Does not require an initial value.
- Useful for shared events and streams.

### Comparison

| Feature | stateIn() | shareIn() |
|---|---|---|
| Returns | StateFlow | SharedFlow |
| Initial Value | Required | Not required |
| Latest State | Yes | Depends on replay |
| Replay | Always latest value | Configurable |
| Typical Use | UI state | Events and streams |

## 12. SharingStarted Strategies

Both `stateIn()` and `shareIn()` support different sharing strategies.

### Eagerly

Starts upstream immediately and keeps it active for the lifetime of the sharing scope.

```kotlin
SharingStarted.Eagerly
```

### Lazily

Starts upstream when the first subscriber appears and keeps it active afterward.

```kotlin
SharingStarted.Lazily
```

### WhileSubscribed

Starts upstream when there is at least one subscriber and stops it after the configured timeout when there are no subscribers.

```kotlin
SharingStarted.WhileSubscribed(
    stopTimeoutMillis = 5000
)
```

Commonly used for ViewModel UI state.

## 13. Flow with Retrofit and Repository

Retrofit supports Kotlin Coroutines and suspend functions.

A Repository can expose a Flow to represent application data.

### API Interface

```kotlin
interface UserApi {

    @GET("users")
    suspend fun getUsers(): List<User>
}
```

### Repository

```kotlin
class UserRepository(
    private val apiService: UserApi
) {

    fun getUsers(): Flow<List<User>> = flow {

        val users = apiService.getUsers()

        emit(users)
    }
}
```

### ViewModel

```kotlin
class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    val users: StateFlow<List<User>> =
        repository.getUsers()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
}
```

This example starts the upstream request when collection begins. In production, model loading, success, and error states explicitly rather than using an empty list for every initial or failure state.

## 14. Flow with Jetpack Compose

Use lifecycle-aware collection when observing Flow in Jetpack Compose.

```kotlin
@Composable
fun UserScreen(
    viewModel: UserViewModel
) {

    val users by viewModel.users
        .collectAsStateWithLifecycle()

    LazyColumn {

        items(users) { user ->

            Text(text = user.name)
        }
    }
}
```

Dependency:

```kotlin
implementation(
    "androidx.lifecycle:lifecycle-runtime-compose:<version>"
)
```

`collectAsStateWithLifecycle()` collects state in a lifecycle-aware manner and is recommended for Android UI state.

## 15. Flow Exception Handling

Flow provides operators for exception handling.

### catch()

Handles upstream exceptions.

```kotlin
repository.getUsers()
    .catch { exception ->
        emit(emptyList())
    }
    .collect { users ->
        updateUI(users)
    }
```

### retry()

Retries upstream collection when an exception occurs.

```kotlin
repository.getUsers()
    .retry(3)
    .catch { exception ->
        emit(emptyList())
    }
    .collect { users ->
        updateUI(users)
    }
```

### retryWhen()

Provides control over retry conditions.

```kotlin
repository.getUsers()
    .retryWhen { cause, attempt ->

        cause is IOException && attempt < 3
    }
    .catch {
        emit(emptyList())
    }
    .collect { users ->
        updateUI(users)
    }
```

For production networking, combine retry decisions with exponential backoff, jitter, and appropriate HTTP error classification.

## 16. Flow Context and flowOn()

`flowOn()` changes the coroutine context of the upstream Flow.

```kotlin
flow {

    val users = loadUsers()

    emit(users)

}.flowOn(Dispatchers.IO)
```

Important:
- `flowOn()` affects upstream operators.
- It does not change the context of downstream collection.
- It is useful for moving blocking or CPU-intensive upstream work to an appropriate dispatcher.

## 17. collect() vs collectLatest()

### collect()

Processes every emitted value.

```kotlin
flow.collect { value ->
    process(value)
}
```

### collectLatest()

Cancels processing of the previous value when a new value arrives.

```kotlin
flow.collectLatest { value ->
    process(value)
}
```

| Feature | collect() | collectLatest() |
|---|---|---|
| Processing | Every emission | Latest emission |
| Previous work | Continues | Cancelled when possible |
| Use Case | Important sequential work | Search and UI updates |

## 18. Best Practices

1. Use Flow for asynchronous streams.
2. Use StateFlow for UI state management.
3. Use SharedFlow for shared events.
4. Use stateIn() to convert cold Flow into StateFlow.
5. Use shareIn() to share upstream Flow emissions.
6. Use debounce() for search input.
7. Use flatMapLatest() to cancel outdated requests.
8. Use combine() for multiple state streams.
9. Use catch() for upstream exception handling.
10. Use retryWhen() for controlled retry behavior.
11. Use flowOn() for appropriate upstream execution context.
12. Collect UI state using collectAsStateWithLifecycle().
13. Avoid unnecessary Flow conversions.
14. Preserve coroutine cancellation.
15. Prefer immutable Flow exposure using asStateFlow() and asSharedFlow().

## 19. Common Interview Questions

### Q1. What is Kotlin Flow?

Flow is an asynchronous stream API that emits multiple values sequentially over time using Kotlin Coroutines.

### Q2. What is the difference between Flow and StateFlow?

Flow is cold by default and executes when collected. StateFlow is hot, requires an initial value, and always maintains the latest state.

### Q3. What is the difference between StateFlow and SharedFlow?

StateFlow represents state and always holds the latest value. SharedFlow broadcasts events and supports configurable replay and buffering.

### Q4. What is the difference between map() and flatMapLatest()?

map() transforms each emitted value. flatMapLatest() switches to a new Flow and cancels the previous inner Flow when a new value arrives.

### Q5. What is debounce()?

Debounce waits for a period of inactivity before emitting a value. It is commonly used in search functionality.

### Q6. What is combine()?

combine() collects the latest values from multiple Flows and produces a new value whenever one of the upstream Flows emits.

### Q7. What is the difference between zip() and combine()?

zip() pairs values based on their emission order. combine() uses the latest available value from each Flow.

### Q8. What is the difference between collect() and collectLatest()?

collect() processes every emission. collectLatest() cancels the previous processing block when a new value arrives.

### Q9. What is stateIn()?

stateIn() converts a cold Flow into a StateFlow within a specified CoroutineScope.

### Q10. What is shareIn()?

shareIn() converts a cold Flow into a SharedFlow and shares upstream emissions among multiple subscribers.

### Q11. What is flowOn()?

flowOn() changes the coroutine context of upstream Flow operations.

### Q12. How do you handle exceptions in Flow?

Use catch() for upstream exceptions, retry() or retryWhen() for controlled retries, and preserve coroutine cancellation.

### Q13. Why use WhileSubscribed(5000)?

It keeps the upstream active briefly after the last subscriber disappears, avoiding unnecessary restarts during short lifecycle transitions.

### Q14. Is Flow lifecycle-aware?

Flow itself is not lifecycle-aware. Android lifecycle-aware collection can be implemented using repeatOnLifecycle() or collectAsStateWithLifecycle().

## 20. Key Takeaways

```text
Flow          = Cold Asynchronous Stream

StateFlow     = Hot State Holder

SharedFlow    = Hot Shared Stream

flow {}       = Create Custom Flow

flowOf()      = Create Flow from Values

asFlow()      = Convert Collection to Flow

map()         = Transform Values

filter()      = Filter Values

debounce()    = Wait for Inactivity

flatMapLatest = Switch to Latest Flow

combine()     = Combine Latest Values

zip()         = Pair Values

catch()       = Handle Upstream Exceptions

flowOn()      = Change Upstream Context

stateIn()     = Convert Flow to StateFlow

shareIn()     = Convert Flow to SharedFlow
```

**Final Thought:**

Kotlin Flow is an essential part of modern Android development. Combined with Coroutines, StateFlow, SharedFlow, Retrofit, Room, and Jetpack Compose, it provides a powerful foundation for building reactive and scalable Android applications.