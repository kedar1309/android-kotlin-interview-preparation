# Jetpack Compose – Side Effects

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. What are Side Effects?

Side Effects in Jetpack Compose allow us to perform operations outside the normal composable execution.

Composable functions should ideally remain side-effect-free because they can execute multiple times during recomposition.

Side effects help manage operations such as:
- API calls.
- Collecting Flow.
- Registering listeners.
- Updating external objects.
- Managing lifecycle-related resources.

## 2. LaunchedEffect

`LaunchedEffect` launches a coroutine when it enters the composition.

It is cancelled when it leaves the composition or when its keys change.

**Use cases:**
- API calls.
- Collecting Flow.
- One-time operations.
- Animations.

### Example

```kotlin
@Composable
fun UserScreen(userId: String) {

    LaunchedEffect(userId) {
        viewModel.loadUser(userId)
    }
}
```

**Important:**
- Executes when entering composition.
- Restarts when the key changes.
- Automatically cancels when leaving composition.
- Supports suspend functions.

## 3. DisposableEffect

`DisposableEffect` is used when an operation requires cleanup.

It provides an `onDispose` block to release resources.

**Use cases:**
- Registering listeners.
- Broadcast receivers.
- Lifecycle observers.
- Sensor listeners.

### Example

```kotlin
@Composable
fun LocationScreen() {

    DisposableEffect(Unit) {

        val listener = LocationListener {
            // Handle location update
        }

        locationManager.register(listener)

        onDispose {
            locationManager.unregister(listener)
        }
    }
}
```

**Important:**
- Executes when entering composition.
- Runs cleanup when leaving composition.
- Restarts when its keys change.
- Does not support suspend functions directly.

## 4. SideEffect

`SideEffect` executes a non-suspending block after every successful recomposition.

It is useful for synchronizing Compose state with external objects.

**Use cases:**
- Updating analytics.
- Logging.
- Updating external state.
- Synchronizing non-Compose objects.

### Example

```kotlin
@Composable
fun AnalyticsScreen(userType: String) {

    SideEffect {
        analytics.setUserType(userType)
    }
}
```

**Important:**
- Runs after every successful recomposition.
- Does not support suspend functions.
- Does not provide cleanup.
- Avoid expensive operations inside SideEffect.

## 5. LaunchedEffect vs DisposableEffect vs SideEffect

| Feature | LaunchedEffect | DisposableEffect | SideEffect |
|---|---|---|---|
| Coroutine support | Yes | No | No |
| Cleanup | Automatic cancellation | onDispose | No |
| Execution | Enter composition | Enter composition | After successful recomposition |
| Key change | Cancels and restarts | Disposes and restarts | Not applicable |
| Main purpose | Suspend operations | Setup and cleanup | External synchronization |

## 6. Important Interview Questions

1. What are Side Effects in Jetpack Compose?
2. What is LaunchedEffect?
3. When does LaunchedEffect restart?
4. What happens when LaunchedEffect leaves composition?
5. What is DisposableEffect?
6. Why do we need onDispose()?
7. What is SideEffect?
8. When does SideEffect execute?
9. What is the difference between LaunchedEffect and DisposableEffect?
10. What is the difference between SideEffect and LaunchedEffect?
11. Can we call suspend functions inside DisposableEffect?
12. Which effect would you use to register and unregister a listener?

## 7. Key Takeaways

```text
LaunchedEffect
    = Coroutine-Based Side Effect

DisposableEffect
    = Setup + Cleanup

onDispose()
    = Release Resources

SideEffect
    = Execute After Successful Recomposition

LaunchedEffect(key)
    = Restarts When Key Changes

DisposableEffect(key)
    = Cleanup and Restart When Key Changes
```

**Final Thought:**

- Use `LaunchedEffect` for coroutine-based operations.
- Use `DisposableEffect` when setup and cleanup are required.
- Use `SideEffect` to synchronize Compose state with external objects after successful recomposition.

Choose the effect based on the lifecycle and behavior required.