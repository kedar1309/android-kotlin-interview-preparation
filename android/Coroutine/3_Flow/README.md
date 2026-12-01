# Kotlin Coroutines – Flow (Android)

<img src="images/Android Coroutine Flow Guide.png"
alt="Android Kotlin Coroutine Flow Guide"
width="900"/>

## 1. Flow Basics

**Kotlin Flow** is an asynchronous data stream that emits multiple values sequentially over time.

Common use cases:
- API responses
- Room database updates
- Search functionality
- Real-time data updates
- UI state management

### Create Flow

```kotlin
fun getNumbers(): Flow<Int> = flow {
    emit(1)
    emit(2)
    emit(3)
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

### Cold Flow vs Hot Flow

| Cold Flow | Hot Flow |
|---|---|
| Starts when collected | Exists independently of collectors |
| Each collector triggers upstream execution | Can share emissions |
| No automatic sharing | Supports multiple collectors |
| Example: Flow | Example: StateFlow, SharedFlow |

## 2. Important Flow Operators

| Operator | Purpose |
|---|---|
| map() | Transform emitted values |
| filter() | Filter values |
| flatMapLatest() | Cancel previous Flow and switch to latest |
| flatMapMerge() | Collect multiple inner Flows concurrently |
| flatMapConcat() | Collect inner Flows sequentially |
| combine() | Combine latest values from multiple Flows |
| zip() | Pair values from two Flows |
| debounce() | Wait for inactivity before emitting |
| distinctUntilChanged() | Remove consecutive duplicates |
| collectLatest() | Cancel previous collector processing |
| catch() | Handle upstream exceptions |
| flowOn() | Change upstream coroutine context |
| onStart() | Execute before upstream emissions |
| retry() | Retry upstream collection |

### Example: map()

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

### Example: flatMapLatest()

Commonly used in search functionality.

```kotlin
searchQuery
    .debounce(300)
    .flatMapLatest { query ->
        repository.searchUsers(query)
    }
    .collect { users ->
        updateUI(users)
    }
```

When a new search query arrives, the previous inner Flow is cancelled.

### Example: combine()

```kotlin
combine(
    userFlow,
    settingsFlow
) { user, settings ->
    UserScreenState(user, settings)
}.collect { state ->
    updateUI(state)
}
```

Combines the latest values from multiple Flows.

## 3. StateFlow

**StateFlow** is a hot Flow that holds and exposes the latest state value.

Characteristics:
- Requires an initial value.
- Always maintains the latest value.
- New collectors immediately receive the latest value.
- Uses equality-based conflation.
- Ideal for UI state management.

### Example

```kotlin
private val _uiState =
    MutableStateFlow("Loading")

val uiState = _uiState.asStateFlow()

fun updateState() {
    _uiState.value = "Success"
}
```

### StateFlow with ViewModel

```kotlin
class UserViewModel : ViewModel() {

    private val _users =
        MutableStateFlow<List<User>>(emptyList())

    val users = _users.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _users.value = repository.getUsers()
        }
    }
}
```

### StateFlow with Compose

```kotlin
val users by viewModel.users
    .collect