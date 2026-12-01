# Kotlin StateFlow – Android

<img src="images/Android Kotlin StateFlow Guide.png"
alt="Android Kotlin StateFlow Guide"
width="900"/>

## 1. What is StateFlow?

**StateFlow** is a hot asynchronous data stream provided by Kotlin Coroutines that holds and exposes the latest state value to multiple collectors.

It is commonly used in Android applications to manage and observe UI state in ViewModel and Jetpack Compose.

StateFlow is part of Kotlin Coroutines and is designed to replace many traditional LiveData-based state management use cases.

### Why do we need StateFlow?

Modern Android applications need to continuously observe changes in application state.

For example:
- Loading indicators.
- API response data.
- Error messages.
- User profile information.
- Login and logout states.
- Search filters.
- Form validation.

StateFlow provides a lifecycle-friendly way to expose state from ViewModel to UI.

## 2. Key Characteristics of StateFlow

1. **Hot Flow:** Exists independently of collectors while its owning scope is active.
2. **Initial Value:** Requires an initial value.
3. **Latest Value:** Always holds the latest state.
4. **Replay:** New collectors immediately receive the latest value.
5. **Multiple Collectors:** Supports multiple subscribers.
6. **Conflation:** Emits updates based on equality comparison.
7. **Thread-Safe:** Supports concurrent state updates.
8. **Coroutine Integration:** Works seamlessly with Kotlin Coroutines.
9. **UI State Management:** Ideal for MVVM and Jetpack Compose.

## 3. How StateFlow Works

```text
          ViewModel
              |
              v
       MutableStateFlow
        (Mutable State)
              |
              v
        Update State
        value = newState
              |
              v
         StateFlow
        (Read-Only)
              |
        +-----+-----+
        |           |
        v           v
    Collector 1  Collector 2
        |           |
        v           v
      Latest      Latest
       State       State
```

When the state changes, active collectors receive the updated value.

New collectors immediately receive the latest available state.

## 4. Create StateFlow

StateFlow is generally created using `MutableStateFlow`.

```kotlin
private val _userName =
    MutableStateFlow("Guest")

val userName: StateFlow<String> =
    _userName.asStateFlow()
```

Here:

- `MutableStateFlow` allows modifying the state.
- `StateFlow` exposes a read-only state.
- `asStateFlow()` prevents external modification.

### Why use MutableStateFlow and StateFlow separately?

This follows encapsulation principles.

Only the ViewModel should modify the state, while the UI should only observe it.

## 5. Updating StateFlow

There are two common ways to update StateFlow.

### A. Using value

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

The `value` property updates the current state.

### B. Using update {}

The `update {}` extension is useful for updating state atomically.

```kotlin
private val _count = MutableStateFlow(0)

val count = _count.asStateFlow()

fun increment() {
    _count.update { currentValue ->
        currentValue + 1
    }
}
```

**Important:** Prefer `update {}` for read-modify-write operations when concurrent updates are possible. Its lambda may be evaluated more than once, so avoid side effects inside it.

## 6. StateFlow with Data Class

For complex UI states, use a data class.

```kotlin
data class UserUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null
)
```

ViewModel:

```kotlin
class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(UserUiState())

    val uiState = _uiState.asStateFlow()

    fun loadUsers() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {

                val users = repository.getUsers()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        users = users
                    )
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}
```

### Why use Data Classes?

- Keeps related UI state together.
- Makes state updates predictable.
- Supports immutable state management.
- Simplifies UI rendering.
- Reduces multiple MutableStateFlow variables.

Use `copy()` to create updated state objects instead of modifying existing state.

## 7. StateFlow with Jetpack Compose

Jetpack Compose provides lifecycle-aware StateFlow collection.

```kotlin
@Composable
fun UserScreen(
    viewModel: UserViewModel
) {

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    when {

        uiState.isLoading -> {
            CircularProgressIndicator()
        }

        uiState.error != null -> {
            Text(uiState.error!!)
        }

        else -> {
            LazyColumn {
                items(uiState.users) { user ->
                    Text(user.name)
                }
            }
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

### Why use collectAsStateWithLifecycle()?

- Lifecycle-aware collection.
- Stops unnecessary collection when the UI is not active.
- Helps reduce unnecessary work.
- Converts Flow emissions into Compose State.
- Recommended for Android UI state collection.

## 8. StateFlow vs SharedFlow vs Flow

One of the most important Kotlin Coroutines interview topics.

| Feature | Flow | StateFlow | SharedFlow |
|---|---|---|---|
| Type | Cold | Hot | Hot |
| Initial Value | No | Required | No |
| Latest Value | No | Yes | Depends on replay |
| Replay | No | Always 1 | Configurable |
| Multiple Collectors | Yes | Yes | Yes |
| Main Purpose | Data streams | UI state | Events |
| Example | API stream | Loading state | Navigation event |

### When to use Flow?

Use Flow for:
- Database streams.
- API data streams.
- Asynchronous transformations.
- Continuous data updates.

### When to use StateFlow?

Use StateFlow for:
- Loading state.
- API response state.
- User profile.
- Screen state.
- Form state.

### When to use SharedFlow?

Use SharedFlow for:
- Navigation events.
- Snackbar messages.
- Toast notifications.
- One-time events.
- Broadcasting events.

**Remember:**

Flow = Data Stream

StateFlow = Latest State

SharedFlow = Shared Events

## 9. StateFlow vs LiveData

| Feature | StateFlow | LiveData |
|---|---|---|
| Type | Hot Flow | Lifecycle-aware observable |
| Initial Value | Required | Optional |
| Latest Value | Always available | Available |
| Coroutine Support | Native | Requires additional integration |
| Operators | Rich Flow operators | Limited transformations |
| Lifecycle | Lifecycle-aware collection required | Built-in lifecycle observation |
| Platform | Kotlin Multiplatform capable | Android-specific |
| UI Integration | Compose and XML | Compose and XML |

StateFlow is commonly preferred in modern Kotlin-based Android applications because of its integration with Coroutines and Flow operators.

## 10. StateFlow Conflation

StateFlow uses equality-based conflation.

This means collectors receive the latest state rather than every intermediate update.

Example:

```kotlin
val state = MutableStateFlow(0)

state.value = 1
state.value = 2
state.value = 3
```

A slow collector may skip intermediate values and observe only the latest value.

This behavior is useful for UI state because the UI usually needs the latest state rather than every historical update.

### Important: Equality Comparison

If the new value is equal to the current value, StateFlow does not emit another update.

```kotlin
val name = MutableStateFlow("Kedar")

name.value = "Kedar" // No new emission
name.value = "Adira" // New emission
```

For data classes, equality is determined by their generated `equals()` implementation.

## 11. StateFlow Operators

StateFlow supports many Flow operators.

### A. map()

Transforms the current state.

```kotlin
val userName: Flow<String> =
    userState.map { state ->
        state.name
    }
```

### B. filter()

Filters state updates.

```kotlin
userState
    .filter { it.isLoggedIn }
    .collect {
        println("User logged in")
    }
```

### C. combine()

Combines multiple StateFlows.

```kotlin
combine(
    userFlow,
    settingsFlow
) { user, settings ->

    ProfileUiState(
        user = user,
        settings = settings
    )

}.collect { state ->
    updateUI(state)
}
```

### D. distinctUntilChanged()

Prevents consecutive duplicate values.

StateFlow already performs equality-based conflation, so applying `distinctUntilChanged()` directly to a StateFlow has no additional effect.

### E. debounce()

Useful for search functionality.

```kotlin
searchQuery
    .debounce(300)
    .collectLatest { query ->
        repository.searchUsers(query)
    }
```

## 12. stateIn() – Convert Flow to StateFlow

`stateIn()` converts a cold Flow into a hot StateFlow.

It is particularly useful when exposing Repository data as UI state.

```kotlin
val users: StateFlow<List<User>> =
    repository.getUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
```

### Parameters

| Parameter | Purpose |
|---|---|
| scope | CoroutineScope that owns the shared state |
| started | Controls when upstream collection starts and stops |
| initialValue | Initial StateFlow value |

### SharingStarted Strategies

**A. Eagerly**

Starts upstream immediately and keeps it active for the lifetime of the sharing scope.

```kotlin
SharingStarted.Eagerly
```

**B. Lazily**

Starts upstream when the first subscriber appears and keeps it active afterward.

```kotlin
SharingStarted.Lazily
```

**C. WhileSubscribed**

Starts upstream while subscribers exist and stops after the configured timeout when there are no subscribers.

```kotlin
