# Kotlin Coroutines – Advanced Flow

<img src="images/Android Coroutine Flow Advanced Guide.png"
alt="Android Kotlin Coroutine Advanced Flow Guide"
width="900"/>

## 1. flatMapLatest()

`flatMapLatest()` switches to a new Flow whenever the upstream emits a new value. It cancels the previous inner Flow.

**Use cases:**
- Search functionality.
- Auto-complete suggestions.
- API calls based on user input.
- Avoiding outdated network requests.

### Example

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

**How it works:**

```text
Search: A
    |
    v
API Request A starts

Search: AB
    |
    v
Cancel API Request A
    |
    v
API Request AB starts
    |
    v
Return latest results
```

**Interview Tip:** `flatMapLatest()` cancels the previous inner Flow when a new upstream value arrives. The underlying operation must support cancellation for that cancellation to stop its work.

## 2. combine() vs zip()

Both operators combine values from multiple Flows, but their behavior is different.

### combine()

Combines the latest emitted values from each Flow.

```kotlin
val userFlow = flowOf("Kedar", "Adira")
val ageFlow = flowOf(35, 5)

combine(
    userFlow,
    ageFlow
) { name, age ->
    "$name - $age"
}.collect {
    println(it)
}
```

**Use cases:**
- Combining UI states.
- Form validation.
- User profile and settings.
- Multiple independent data sources.

### zip()

Pairs values from two Flows based on their emission order.

```kotlin
val names = flowOf("Kedar", "Adira")
val ages = flowOf(35, 5)

names.zip(ages) { name, age ->
    "$name - $age"
}.collect {
    println(it)
}
```

### Comparison

| Feature | combine() | zip() |
|---|---|---|
| Behavior | Latest values | Pairs emissions |
| Emission | Whenever either Flow emits after both have emitted | When both have a corresponding value |
| Pairing | No one-to-one pairing | One-to-one pairing |
| Use case | UI state combination | Matching corresponding values |
| Completion | Waits until all sources complete | Completes when either source completes |

**Remember:**

- `combine()` = Latest values.
- `zip()` = Pair corresponding values.

## 3. stateIn() vs shareIn()

Both operators convert a cold Flow into a hot Flow within a CoroutineScope.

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

**Characteristics:**
- Requires an initial value.
- Always maintains the latest value.
- New collectors receive the latest state.
- Best for UI state management.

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

**Characteristics:**
- Does not require an initial value.
- Supports multiple collectors.
- Configurable replay.
- Best for sharing events and data streams.

### Comparison

| Feature | stateIn() | shareIn() |
|---|---|---|
| Returns | StateFlow | SharedFlow |
| Initial Value | Required | Not required |
| Latest State | Always maintained | Depends on replay |
| Replay | Latest value | Configurable |
| Use Case | UI state | Shared events |

### SharingStarted Strategies

| Strategy | Behavior |
|---|---|
| Eagerly | Starts immediately |
| Lazily | Starts with first subscriber and remains active |
| WhileSubscribed | Starts with subscribers and stops after the configured timeout |

**Interview Tip:** Use `stateIn()` for UI state and `shareIn()` for shared streams or events.

## 4. Channel vs Flow

Both Channel and Flow support asynchronous communication, but their purposes are different.

### Channel

Channel is a coroutine communication primitive used to send and receive values between coroutines.

```kotlin
val channel = Channel<String>()

// Producer
launch {
    channel.send("Hello")
    channel.send("Android")
    channel.close()
}

// Consumer
launch {
    for (message in channel) {
        println(message)
    }
}
```

**Characteristics:**
- Supports send and receive operations.
- Can suspend when sending or receiving.
- Supports configurable buffering.
- Useful for producer-consumer communication.
- Multiple receivers compete to receive elements; each element is received by one receiver.

### Flow

Flow is an asynchronous data stream used to emit and collect values.

```kotlin
val flow = flow {
    emit("Hello")
    emit("Android")
}

// Collector
launch {
    flow.collect { value ->
        println(value)
    }
}
```

**Characteristics:**
- Cold by default.
- Supports multiple collectors.
- Provides operators such as map, filter and combine.
- Useful for reactive data streams.
- Each collector normally triggers its own upstream execution.

### Comparison

| Feature | Channel | Flow |
|---|---|---|
| Type | Communication primitive | Asynchronous stream API |
| Nature | Hot communication mechanism | Cold by default |
| Producer | send() | emit() |
| Consumer | receive() | collect() |
| Multiple Consumers | Competing receivers | Each collector gets its own stream |
| Buffering | Configurable | Supports buffering operators |
| Use Case | Producer-consumer | Reactive data processing |

**Interview Tip:**

- Channel = Send and receive communication.
- Flow = Asynchronous data stream.
- SharedFlow = Broadcast values to multiple collectors.

## 5. Important Interview Questions

1. What is flatMapLatest() and when would you use it?
2. What is the difference between flatMapLatest() and flatMapMerge()?
3. What is the difference between combine() and zip()?
4. When does combine() start emitting values?
5. What is the difference between stateIn() and shareIn()?
6. What are the three SharingStarted strategies?
7. What is the difference between Channel and Flow?
8. Can multiple collectors receive the same Channel element?
9. Why would you use Channel instead of SharedFlow?
10. How would you implement search using debounce() and flatMapLatest()?

## 6. Key Takeaways

```text
flatMapLatest()
    = Cancel Previous Flow, Switch to Latest

combine()
    = Combine Latest Values

zip()
    = Pair Corresponding Values

stateIn()
    = Flow to StateFlow

shareIn()
    = Flow to SharedFlow

Channel
    = Producer-Consumer Communication

Flow
    = Asynchronous Data Stream

SharedFlow
    = Broadcast to Multiple Collectors
```

**Final Thought:**

These advanced Flow operators are important for building reactive Android applications. Focus on understanding cancellation, combining multiple streams, sharing upstream flows, and choosing between Channel and Flow based on the communication requirement.