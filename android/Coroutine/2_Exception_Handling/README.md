# Kotlin Coroutines – Exception Handling (Android)

<img src="images/Coroutine1.png"
alt="Android Kotlin Coroutine Exception Handling Guide"
width="900"/>

<img src="images/Exception.png"
alt="Android Kotlin Coroutine Exception Handling Guide"
width="900"/>

## 1. try-catch

Used to handle exceptions inside a coroutine.

Best for handling expected errors such as API failures, network errors, and database exceptions.

### Example

```kotlin
viewModelScope.launch {
    try {
        val users = repository.getUsers()
        _uiState.value = UiState.Success(users)

    } catch (e: IOException) {
        _uiState.value = UiState.Error("Network error")

    } catch (e: Exception) {
        _uiState.value = UiState.Error(e.message)
    }
}
```

**Important:** Always rethrow `CancellationException` if catching broad exceptions.

```kotlin
catch (e: CancellationException) {
    throw e
}
```

## 2. CoroutineExceptionHandler

Used to handle uncaught exceptions in coroutines, particularly root `launch` coroutines.

### Example

```kotlin
val exceptionHandler = CoroutineExceptionHandler {
    _, exception ->
    Log.e("Coroutine", "Error: ${exception.message}")
}

viewModelScope.launch(exceptionHandler) {
    throw RuntimeException("Something went wrong")
}
```

**Important:**
- Works for uncaught exceptions in root `launch` coroutines.
- Does not replace try-catch.
- Does not handle exceptions from `async` when `await()` is called.
- Child coroutine exceptions follow structured concurrency rules.

## 3. SupervisorJob

SupervisorJob prevents one child coroutine failure from automatically cancelling its sibling coroutines.

Useful when running multiple independent tasks.

### Example

```kotlin
val scope = CoroutineScope(
    SupervisorJob() + Dispatchers.IO
)

scope.launch {
    throw RuntimeException("Child 1 failed")
}

scope.launch {
    println("Child 2 continues")
}
```

Here, failure of the first child does not automatically cancel the second child.

**Important:** SupervisorJob does not handle or suppress exceptions. Uncaught exceptions still need appropriate handling.

### SupervisorJob vs Job

| Feature | Job | SupervisorJob |
|---|---|---|
| Child failure | Cancels siblings | Siblings continue |
| Parent cancellation | Cancels children | Cancels children |
| Use case | Related tasks | Independent tasks |

## 4. try-catch vs CoroutineExceptionHandler vs SupervisorJob

| Feature | try-catch | ExceptionHandler | SupervisorJob |
|---|---|---|---|
| Purpose | Handle exceptions | Handle uncaught exceptions | Isolate child failures |
| Scope | Code block | Coroutine | Coroutine hierarchy |
| Works with launch | Yes | Yes, for uncaught root failures | Yes |
| Works with async | Yes, around await | Not for async result failures | Yes, with supervision |
| Main use | Expected errors | Logging/reporting | Independent tasks |

## 5. Important Interview Questions

**Q1. What is the difference between try-catch and CoroutineExceptionHandler?**

try-catch handles exceptions explicitly inside a code block. CoroutineExceptionHandler handles uncaught exceptions in eligible coroutines, especially root launch coroutines.

**Q2. Does CoroutineExceptionHandler work with async?**

No. Exceptions from async are stored in Deferred and are propagated through await().

**Q3. What is SupervisorJob?**

SupervisorJob allows child coroutines to fail independently without automatically cancelling their sibling coroutines.

**Q4. What happens when a child coroutine fails with a normal Job?**

The failure propagates to the parent and normally cancels sibling coroutines.

**Q5. What happens when a child coroutine fails with SupervisorJob?**

Other child coroutines continue running. The failed child's exception still needs to be handled appropriately.

**Q6. What is the difference between Job and SupervisorJob?**

Job propagates child failures through the parent hierarchy. SupervisorJob isolates child failures.

**Q7. Can we use try-catch with async?**

Yes. Wrap `await()` in try-catch to handle the exception.

**Q8. Why should CancellationException be rethrown?**

Because coroutine cancellation is part of structured concurrency. Swallowing it can prevent proper cancellation.

## 6. Key Takeaways

```text
try-catch
    = Handle Expected Exceptions

CoroutineExceptionHandler
    = Handle Uncaught Exceptions

SupervisorJob
    = Isolate Child Failures

Job
    = Parent-Child Failure Propagation

async
    = Exception Propagated Through await()

CancellationException
    = Always Preserve Cancellation
```

**Remember:**

- Use try-catch for expected API and database errors.
- Use CoroutineExceptionHandler for uncaught exception reporting.
- Use SupervisorJob for independent parallel tasks.
- Never swallow CancellationException.