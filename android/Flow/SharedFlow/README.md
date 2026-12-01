# Kotlin SharedFlow – Android

<img src="images/Android Kotlin SharedFlow Guide.png"
alt="Android Kotlin SharedFlow Guide"
width="900"/>

## 1. What is SharedFlow?

**SharedFlow** is a hot asynchronous data stream provided by Kotlin Coroutines that allows multiple collectors to receive emitted values from a shared source.

Unlike a regular Flow, SharedFlow exists independently of individual collectors.

It is commonly used for:
- One-time UI events.
- Navigation events.
- Snackbar and Toast messages.
- Broadcasting application events.
- Real-time updates.
- Sharing data between multiple collectors.

### Why do we need SharedFlow?

In Android applications, sometimes multiple components need to observe the same event.

For example:
- A ViewModel broadcasts a notification.
- Multiple screens observe application events.
- A component sends a navigation event.
- Multiple collectors receive updates from a shared stream.

SharedFlow provides a way to broadcast these events to multiple collectors.

## 2. Key Characteristics of SharedFlow

1. **Hot Flow:** Exists independently of collectors.
2. **Multiple Collectors:** Supports multiple subscribers.
3. **No Initial Value:** Unlike StateFlow, an initial value is not required.
4. **Replay:** Can replay previously emitted values to new collectors.
5. **Buffering:** Supports extra buffer capacity.
6. **Configurable Overflow:** Supports different buffer overflow strategies.
7. **Thread-Safe:** Supports concurrent access to its operations.
8. **Coroutine Integration:** Works seamlessly with Kotlin Coroutines.

## 3. How SharedFlow Works

```text
           Producer
             |
             |
           emit()
             |
             v
      MutableSharedFlow
       (Shared Stream)
             |
       +-----+-----+
       |     |     |
       v     v     v
   Collector 1   Collector 2   Collector 3
       |            |            |
       v            v            v
    Receive      Receive      Receive
     Event        Event        Event
```

A producer emits an event into SharedFlow, and multiple active collectors can receive that event.

## 4. Create SharedFlow

SharedFlow is generally created using `MutableSharedFlow`.

```kotlin
private val _events =
    MutableSharedFlow<String>()

val events: SharedFlow<String> =
    _events.asSharedFlow()
```

Here:

- `MutableSharedFlow` allows emitting values.
- `SharedFlow` exposes a read-only stream.
- `asSharedFlow()` prevents external modification.

## 5. Emit Values Using emit()

The `emit()` function sends a value to active collectors.

```kotlin
class EventViewModel : ViewModel() {

    private val _events =
        MutableSharedFlow<String>()

    val events = _events.asSharedFlow()

    fun sendEvent(message: String) {

        viewModelScope.launch {
            _events.emit(message)
        }
    }
}
```

When `sendEvent()` is called, active collectors receive the message.

### tryEmit()

SharedFlow also provides `tryEmit()`.

```kotlin
fun sendEvent(message: String) {
    val emitted = _events.tryEmit(message)
}
```

Difference:

| emit() | tryEmit() |
|---|---|
| Suspending function | Non-suspending |
| Can suspend until buffer space is available | Returns immediately |
| Useful in coroutines | Useful when suspension is not possible |
| Returns Unit | Returns Boolean |

**Important:** With the default SharedFlow configuration (`replay = 0`, `extraBufferCapacity = 0`), `emit()` with no active collectors returns immediately and the value is lost. `tryEmit()` can return true in this case, even though no collector receives the event.

## 6. SharedFlow Configuration

MutableSharedFlow supports three important parameters.

```kotlin
MutableSharedFlow<T>(
    replay = 0,
    extraBufferCapacity = 0,
    onBufferOverflow = BufferOverflow.SUSPEND
)
```

### A. replay

Defines how many previous values are replayed to new collectors.

```kotlin
val events = MutableSharedFlow<String>(
    replay = 2
)
```

Example:

```text
Producer emits:

Event 1
Event 2
Event 3

New Collector subscribes

Receives:
Event 2
Event 3
```

Only the latest two replayed values are received.

Default value: `0`.

### B. extraBufferCapacity

Defines additional buffer capacity for emissions when collectors cannot keep up.

```kotlin
val events = MutableSharedFlow<String>(
    replay = 0,
    extraBufferCapacity = 5
)
```

This provides additional room for pending emissions when subscribers are temporarily slow.

Default value: `0`.

### C. onBufferOverflow

Defines what happens when the buffer is full.

Available strategies:

| Strategy | Behavior |
|---|---|
| SUSPEND | Suspend emitter until space becomes available |
| DROP_OLDEST | Remove oldest buffered value |
| DROP_LATEST | Drop the newly emitted value |

Example:

```kotlin
val events = MutableSharedFlow<String>(
    replay = 0,
    extraBufferCapacity = 5,
    onBufferOverflow = BufferOverflow.DROP_OLDEST
)
```

**Important:** Non-default overflow strategies require a positive replay or extra buffer capacity.

## 7. Replay Example

```kotlin
val sharedFlow = MutableSharedFlow<Int>(
    replay = 2
)

viewModelScope.launch {

    sharedFlow.emit(1)
    sharedFlow.emit(2)
    sharedFlow.emit(3)
}
```

When a new collector subscribes, it receives:

```text
2
3
```

Because the replay cache stores the last two emitted values.

## 8. SharedFlow vs StateFlow

This is one of the most important Kotlin Coroutines interview topics.

| Feature | SharedFlow | StateFlow |
|---|---|---|
| Type | Hot Flow | Hot Flow |
| Initial Value | Not required | Required |
| Latest Value | Not inherently maintained | Always maintained |
| Replay | Configurable | Always 1 |
| Multiple Collectors | Yes | Yes |
| Duplicate Values | Allowed | Equality-conflated |
| Buffering | Configurable | Conflated state |
| Primary Use | Events | UI State |

### When to use SharedFlow?

Use SharedFlow for:
- Navigation events.
- Snackbar messages.
- Toast notifications.
- One-time events.
- Broadcasting updates.
- Shared event streams.

### When to use StateFlow?

Use StateFlow for:
- Loading state.
- API response state.
- User profile.
- Screen state.
- Form state.

**Remember:**

SharedFlow = Events

StateFlow = State

## 9. SharedFlow in ViewModel

A common Android use case is sending one-time UI events from ViewModel to Jetpack Compose.

```kotlin
class LoginViewModel : ViewModel() {

    private val _events =
        MutableSharedFlow<LoginEvent>()

    val events = _events.asSharedFlow()

    fun login() {

        viewModelScope.launch {

            // Perform login operation.

            _events.emit(
                LoginEvent.LoginSuccess
            )
        }
    }
}

sealed interface LoginEvent {

    data object LoginSuccess : LoginEvent

    data class ShowError(
        val message: String
    ) : LoginEvent
}
```

## 10. Collect SharedFlow in Jetpack Compose

Use `LaunchedEffect` to collect one-time events.

```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateHome: () -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(viewModel) {

        viewModel.events.collect { event ->

            when (event) {

                LoginEvent.LoginSuccess -> {
                    onNavigateHome()
                }

                is LoginEvent.ShowError -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
```

The collector runs within the composition lifecycle.

For navigation, consider using a navigation event that is consumed by the UI, and ensure the ViewModel's event delivery behavior matches the required lifecycle and delivery guarantees.

## 11. Multiple Collectors Example

One SharedFlow can broadcast events to multiple collectors.

```kotlin
val sharedFlow = MutableSharedFlow<String>()

// Collector 1
viewModelScope.launch {

    sharedFlow.collect { event ->
        println("Collector 1: $event")
    }
}

// Collector 2
viewModelScope.launch {

    sharedFlow.collect { event ->
        println("Collector 2: $event")
    }
}

// Producer
viewModelScope.launch {
    sharedFlow.emit("User Logged In")
}
```

Output:

```text
Collector 1: User Logged In
Collector 2: User Logged In
```

Both active collectors receive the same emission.

## 12. SharedFlow vs Channel

Both SharedFlow and Channel support communication between coroutines, but they have different semantics.

| Feature | SharedFlow | Channel |
|---|---|---|
| Purpose | Broadcast | Send/receive |
| Multiple Collectors | Broadcasts to all active collectors | Competing receivers consume elements |
| Replay | Configurable | No replay cache |
| Hot Stream | Yes | Communication primitive |
| Typical Use | Events and updates | Producer-consumer communication |

Use SharedFlow when multiple collectors should observe the same event.

Use Channel when elements should generally be received by one consumer.

## 13. Real-World Use Cases

### A. Snackbar Events

```kotlin
private val _snackbarEvents =
    MutableSharedFlow<String>()

val snackbarEvents = _snackbarEvents.asSharedFlow()

fun showMessage(message: String) {

    viewModelScope.launch {
        _snackbarEvents.emit(message)
    }
}
```

### B. Navigation Events

```kotlin
private val _navigationEvents =
    MutableSharedFlow<String>()

val navigationEvents =
    _navigationEvents.asSharedFlow()

fun navigateToProfile() {

    viewModelScope.launch {
        _navigationEvents.emit("profile")
    }
}
```

### C. Application-Wide Events

SharedFlow can be used to broadcast events such as:

- User logged out.
- Session expired.
- Network connectivity changed.
- Data synchronization completed.

For application-wide events, manage the SharedFlow in an appropriately scoped singleton or event manager.

## 14. Best Practices

1. Use SharedFlow for events rather than persistent UI state.
2. Use StateFlow when the latest state must always be available.
3. Keep MutableSharedFlow private.
4. Expose SharedFlow using `asSharedFlow()`.
5. Configure replay carefully.
6. Use extraBufferCapacity when appropriate.
7. Select the correct buffer overflow strategy.
8. Remember that replay = 0 does not retain events for future collectors.
9. Collect streams using lifecycle-aware coroutine scopes.
10. Avoid unnecessary replay for navigation events.
11. Consider event loss and delivery guarantees during lifecycle transitions.
12. Test multiple collectors and buffer behavior.

## 15. Common Interview Questions

### Q1. What is SharedFlow?

SharedFlow is a hot asynchronous stream that broadcasts emitted values to multiple collectors.

### Q2. Is SharedFlow cold or hot?

SharedFlow is always hot. It exists independently of individual collectors.

### Q3. Does SharedFlow require an initial value?

No. Unlike StateFlow, SharedFlow does not require an initial value.

### Q4. What is replay in SharedFlow?

Replay defines how many previously emitted values are stored and delivered to new collectors.

### Q5. What is extraBufferCapacity?

It defines additional buffer space for emissions when collectors cannot keep up.

### Q6. What is the difference between emit() and tryEmit()?

emit() is a suspending operation that can wait for buffer space. tryEmit() is non-suspending and immediately returns whether the emission was accepted.

### Q7. What happens when replay = 0?

New collectors do not receive previous emissions. Only active collectors receive new emissions.

### Q8. What is the difference between SharedFlow and StateFlow?

SharedFlow is primarily designed for broadcasting events. StateFlow is designed to hold and expose the latest state.

### Q9. Can SharedFlow have multiple collectors?

Yes. All active collectors receive the same emitted values, subject to buffering and overflow configuration.

### Q10. What is DROP_OLDEST?

It removes the oldest buffered value when the buffer is full to make room for a new emission.

### Q11. What happens when there are no collectors?

With replay = 0, emissions are not retained for future collectors. With replay greater than zero, the latest replayed values are retained.

### Q12. Can SharedFlow be used for navigation?

Yes. It can communicate navigation events from ViewModel to UI, but lifecycle changes and event delivery guarantees must be handled carefully.

## 16. Key Takeaways

```text
SharedFlow = Hot Event Stream

MutableSharedFlow = Mutable Producer

SharedFlow = Read-Only Stream

emit() = Suspend and Emit

tryEmit() = Non-Suspending Emit

replay = Previous Values for New Collectors

extraBufferCapacity = Additional Buffer Space

SUSPEND = Wait for Buffer Space

DROP_OLDEST = Remove Oldest Buffered Value

DROP_LATEST = Drop Newest Emission

StateFlow = Latest UI State

SharedFlow = Shared Events
```

**Final Thought:**

SharedFlow is an important part of modern Android development. It provides a flexible way to broadcast events across multiple collectors and works especially well with ViewModel, Kotlin Coroutines, and Jetpack Compose.

Choose SharedFlow for event streams and StateFlow for observable UI state.