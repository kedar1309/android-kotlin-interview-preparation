# Kotlin Coroutines – Basics (Android)

<img src="images/Android Coroutine Basics Guide.png"
alt="Android Kotlin Coroutines Basics – launch vs async, Dispatchers, CoroutineScope and Structured Concurrency"
width="900"/>

## 1. What are Kotlin Coroutines?

Kotlin Coroutines provide a lightweight way to perform asynchronous and non-blocking operations.

They help execute long-running tasks without blocking the main thread.

**Common use cases:**
- API calls
- Database operations
- Background processing
- Parallel tasks
- UI updates

## 2. launch vs async

Both are coroutine builders used to start coroutines.

| Feature | launch | async |
|---|---|---|
| Returns | Job | Deferred<T> |
| Result | No result | Returns result |
| Get result | Not applicable | await() |
| Use case | Fire and forget | Result required |
| Exception | Propagated through coroutine hierarchy | Propagated when result is awaited or coroutine completes |

### launch Example

```kotlin
viewModelScope.launch {
    repository.saveUser()
}
```

Use `launch` when you don't need a return value.

### async Example

```kotlin
viewModelScope.launch {

    val result = async {
        repository.getUser()
    }

    val user = result.await()
}
```

Use `async` when you need a result.

**Interview Tip:** `async` is useful for concurrent operations when results are required. Don't use it unnecessarily for simple sequential work.

## 3. Dispatchers

Dispatchers determine which thread or execution context a coroutine uses.

| Dispatcher | Purpose | Example |
|---|---|---|
| Main | UI operations | Update UI |
| IO | I/O operations | API, Database, Files |
| Default | CPU-intensive work | Sorting, Calculations |
| Unconfined | Starts in caller context; resumes in context selected by suspension | Rarely used |

### Example

```kotlin
viewModelScope.launch(Dispatchers.IO) {

    val users = repository.getUsers()

    withContext(Dispatchers.Main) {
        updateUI(users)
    }
}
```

**Important:** `withContext()` switches the coroutine context for a specific block and returns its result.

## 4. CoroutineScope

CoroutineScope defines the lifecycle and context of coroutines.

It controls how long coroutines remain active and supports cancellation.

### Common CoroutineScopes

| Scope | Usage |
|---|---|
| viewModelScope | ViewModel lifecycle |
| lifecycleScope | Activity / Fragment lifecycle |
| coroutineScope {} | Structured child scope |
| GlobalScope | Application-wide, unmanaged lifetime; generally avoid |

### Example: viewModelScope

```kotlin
class UserViewModel : ViewModel() {

    fun fetchUsers() {

        viewModelScope.launch {
            val users = repository.getUsers()
        }
    }
}
```

When the ViewModel is cleared, its viewModelScope is cancelled.

## 5. Structured Concurrency

Structured Concurrency ensures that coroutines follow a parent-child hierarchy.

**Key benefits:**
- Parent-child relationship.
- Automatic cancellation.
- Better exception handling.
- Prevents coroutine leaks.
- Predictable lifecycle management.

### Example

```kotlin
suspend fun loadData() = coroutineScope {

    launch {
        fetchUsers()
    }

    launch {
        fetchProducts()
    }
}
```

The `coroutineScope` block does not complete until its child coroutines complete.

If the parent is cancelled, its children are cancelled as well.

### coroutineScope vs supervisorScope

| Feature | coroutineScope | supervisorScope |
|---|---|---|
| Child failure | Cancels siblings | Does not automatically cancel siblings |
| Parent cancellation | Cancels children | Cancels children |
| Use case | Related tasks | Independent tasks |

## 6. Important Interview Questions

**Q1. What is the difference between launch and async?**

launch returns Job and does not return a result. async returns Deferred and provides a result through await().

**Q2. What is the difference between Dispatchers.IO and Dispatchers.Default?**

IO is optimized for blocking I/O operations. Default is intended for CPU-intensive work.

**Q3. What is CoroutineScope?**

It defines the lifecycle and context in which coroutines execute.

**Q4. What happens when viewModelScope is cancelled?**

All child coroutines launched in that scope are cancelled.

**Q5. What is Structured Concurrency?**

It manages coroutines using parent-child relationships, providing predictable cancellation and lifecycle management.

**Q6. What is the difference between coroutineScope and supervisorScope?**

coroutineScope propagates child failures to the parent and cancels siblings. supervisorScope allows child failures to be handled independently without automatically cancelling siblings.

**Q7. Can we update UI from Dispatchers.IO?**

UI updates should happen on Main. Use withContext(Dispatchers.Main) when necessary.

**Q8. Does async always execute in parallel?**

No. It starts a coroutine that can execute concurrently with other work. Actual parallel execution depends on the dispatcher and available resources.

## 7. Key Takeaways

```text
launch              = Fire and Forget

async               = Returns Result

await()             = Get Deferred Result

Dispatchers.Main    = UI Operations

Dispatchers.IO      = I/O Operations

Dispatchers.Default = CPU Operations

CoroutineScope      = Coroutine Lifecycle

viewModelScope      = ViewModel Lifecycle

lifecycleScope      = Lifecycle Owner Scope

coroutineScope      = Structured Child Scope

supervisorScope     = Independent Child Failures

Structured Concurrency = Parent-Child Management
```

**Remember:** Understand `launch vs async`, Dispatchers, CoroutineScope, and Structured Concurrency thoroughly. These are fundamental Kotlin Coroutines interview topics.