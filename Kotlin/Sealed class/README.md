
<img src="images/Sealed.png"
alt="Sealed class"
width="900"/>

# Kotlin Sealed Class and Sealed Interface

## 1. What Is a Sealed Class?

A `sealed class` is a special Kotlin class used to represent a **restricted hierarchy of types**.

It allows us to define a fixed set of subclasses.

In simple terms, we know all the possible types that can inherit from a sealed class.

This is useful when we want to represent a limited number of states, such as:

- Loading
- Success
- Error

### Example

```kotlin
sealed class ApiResult

data class Success(val data: String) : ApiResult()

data class Error(val message: String) : ApiResult()

data object Loading : ApiResult()
```

Here:
- `ApiResult` is the parent sealed class.
- `Success`, `Error`, and `Loading` are its subclasses.
- We have a known set of possible API states.

### Using a sealed class with when

```kotlin
fun handleResult(result: ApiResult) {
    when (result) {
        is Success -> println("Data: ${result.data}")

        is Error -> println("Error: ${result.message}")

        Loading -> println("Loading...")
    }
}
```

**Output examples:**

```text
Data: User details
Error: Something went wrong
Loading...
```

Notice that we don't need an `else` branch because the compiler can verify that all possible cases have been handled.

This is one of the biggest advantages of sealed classes.

---

## 2. Why Do We Need Sealed Classes?

Consider an API response with three possible states:

```kotlin
const val SUCCESS = 1
const val ERROR = 2
const val LOADING = 3
```

Using integer constants has some disadvantages:
- We can accidentally pass an invalid integer.
- The compiler cannot guarantee that all cases are handled.
- We need additional logic to manage different states.

A sealed class provides a type-safe alternative.

```kotlin
sealed class UiState {
    data object Loading : UiState()
    data class Success(val data: String) : UiState()
    data class Error(val message: String) : UiState()
}
```

Now the compiler understands the possible states.

**Key benefit:** Sealed classes make state handling safer and easier to maintain.

---

## 3. What Is a Sealed Interface?

A `sealed interface` is an interface that restricts which types can directly implement it.

Like sealed classes, it represents a fixed set of possible types.

### Example

```kotlin
sealed interface PaymentResult

data class PaymentSuccess(
    val transactionId: String
) : PaymentResult

data class PaymentFailure(
    val reason: String
) : PaymentResult

data object PaymentPending : PaymentResult
```

Using it with `when`:

```kotlin
fun handlePayment(result: PaymentResult) {
    when (result) {
        is PaymentSuccess ->
            println("Transaction: ${result.transactionId}")

        is PaymentFailure ->
            println("Failed: ${result.reason}")

        PaymentPending ->
            println("Payment is pending")
    }
}
```

The compiler checks whether all possible cases are covered.

---

## 4. Sealed Class vs Sealed Interface

This is an important Kotlin interview topic.

| Feature | Sealed Class | Sealed Interface |
|---|---|---|
| Type | Class | Interface |
| Constructor | Can have constructors | Cannot have constructors |
| State | Can hold state and properties | Can declare properties, but cannot hold per-instance backing state |
| Inheritance | A class can directly extend only one class | A class can implement multiple interfaces |
| Multiple inheritance | Cannot extend multiple classes | Can implement multiple interfaces |
| Subtypes | Restricted direct subclasses | Restricted direct implementors |
| Use case | Shared base class with common state or behavior | Shared contract across different class hierarchies |

### Example: Sealed Class

```kotlin
sealed class Result(
    val timestamp: Long
)

data class Success(
    val data: String
) : Result(System.currentTimeMillis())
```

The sealed class can have a constructor and store common state.

### Example: Sealed Interface

```kotlin
sealed interface ClickEvent {
    val timestamp: Long
}

data class ButtonClick(
    override val timestamp: Long
) : ClickEvent

data class LinkClick(
    override val timestamp: Long
) : ClickEvent
```

The interface declares a property contract. Each implementing class provides the actual property.

### Important

A sealed interface does not prevent its implementing class from extending another class.

```kotlin
open class BaseEvent

sealed interface AppEvent

class LoginEvent : BaseEvent(), AppEvent
```

This flexibility is one reason to choose a sealed interface when multiple inheritance through interfaces is useful.

---

## 5. Important Rules of Sealed Classes and Interfaces

### Rule 1: Direct subclasses must be in the same package and module

Direct subclasses of a sealed class must be declared in the same package and module as the sealed class.

The same restriction applies to direct implementors of a sealed interface.

### Rule 2: Direct subclasses must have a qualified name

Direct subclasses cannot be local classes or anonymous objects.

### Rule 3: Indirect subclasses can be more flexible

A direct subclass can be non-sealed, such as an `open` or `abstract` class. Its own subclasses are not necessarily restricted to the same package and module.

### Rule 4: Sealed types work well with when

The compiler can check exhaustiveness when handling a sealed hierarchy.

```kotlin
fun process(result: ApiResult) {
    when (result) {
        is Success -> println(result.data)
        is Error -> println(result.message)
        Loading -> println("Loading")
    }
}
```

If a new direct subtype is added, the compiler can identify `when` expressions that need updating.

---

## 6. Real-World Android Example: API Response

One of the most common uses of sealed classes in Android development is representing API results.

### Step 1: Create a sealed class

```kotlin
sealed class ApiState<out T> {

    data object Loading : ApiState<Nothing>()

    data class Success<T>(
        val data: T
    ) : ApiState<T>()

    data class Error(
        val message: String
    ) : ApiState<Nothing>()
}
```

Why use generics?

Because different API calls return different data types.

For example:
- User API returns `User`.
- Product API returns `List<Product>`.
- Order API returns `List<Order>`.

The same sealed class can represent all these responses.

### Step 2: Define a data model

```kotlin
data class User(
    val id: Int,
    val name: String
)
```

### Step 3: Handle the API state

```kotlin
fun handleUserState(state: ApiState<User>) {

    when (state) {

        is ApiState.Loading -> {
            println("Loading user...")
        }

        is ApiState.Success -> {
            println("User: ${state.data.name}")
        }

        is ApiState.Error -> {
            println("Error: ${state.message}")
        }
    }
}
```

**Benefits:**
- Type-safe API response handling.
- No need for separate nullable data and error variables.
- Exhaustive state handling.
- Reusable across different API calls.

---

## 7. Sealed Classes with MVVM and StateFlow

In modern Android applications, sealed classes are frequently used with ViewModel and StateFlow.

### UI State

```kotlin
sealed interface UserUiState {

    data object Loading : UserUiState

    data class Success(
        val user: User
    ) : UserUiState

    data class Error(
        val message: String
    ) : UserUiState
}
```

### ViewModel

```kotlin
class UserViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow<UserUiState>(UserUiState.Loading)

    val uiState: StateFlow<UserUiState> =
        _uiState.asStateFlow()

    fun loadUser() {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            try {
                val user = repository.getUser()

                _uiState.value =
                    UserUiState.Success(user)

            } catch (e: Exception) {
                _uiState.value =
                    UserUiState.Error(
                        e.message ?: "Something went wrong"
                    )
            }
        }
    }
}
```

### Jetpack Compose UI

```kotlin
@Composable
fun UserScreen(
    state: UserUiState
) {
    when (state) {

        is UserUiState.Loading -> {
            CircularProgressIndicator()
        }

        is UserUiState.Success -> {
            Text(text = state.user.name)
        }

        is UserUiState.Error -> {
            Text(text = state.message)
        }
    }
}
```

**Flow:**

```text
ViewModel
    |
    v
StateFlow<UserUiState>
    |
    v
Compose UI
    |
    v
when(state)
    |
    |--- Loading  -> Progress Indicator
    |
    |--- Success  -> Show User Data
    |
    |--- Error    -> Show Error Message
```

This approach keeps UI state predictable and makes it easier to handle every possible screen state.

---

## 8. Sealed Class vs Enum Class

Another common interview question is the difference between sealed classes and enum classes.

### Enum Class

An enum represents a fixed set of constants.

```kotlin
enum class Status {
    LOADING,
    SUCCESS,
    ERROR
}
```

Every enum entry is a singleton constant.

### Sealed Class

A sealed class can represent different types of objects, including objects carrying different data.

```kotlin
sealed class Result {

    data object Loading : Result()

    data class Success(
        val data: String
    ) : Result()

    data class Error(
        val message: String
    ) : Result()
}
```

### Comparison

| Feature | Enum Class | Sealed Class |
|---|---|---|
| Fixed set of values | Yes | Yes, fixed direct subtype hierarchy |
| Different data per instance | Limited by enum entry structure | Yes |
| Different subtype types | No | Yes |
| Data classes as cases | No | Yes |
| Exhaustive when | Yes | Yes |
| Best use | Simple fixed constants | Complex states and results |

### When should you use which?

Use an enum when you only need a fixed set of constants.

Use a sealed class when each case needs different data or behavior.

---

## 9. Sealed Class vs Abstract Class

| Feature | Sealed Class | Abstract Class |
|---|---|---|
| Can be instantiated directly | No | No |
| Can have constructors | Yes | Yes |
| Can contain properties and functions | Yes | Yes |
| Restricts direct subclasses | Yes | No |
| Exhaustive when support | Yes, for a closed hierarchy | Not generally guaranteed |

**Main difference:** An abstract class can have subclasses across a wider set of locations. A sealed class restricts its direct subclasses to the same package and module.

---

## 10. Sealed Classes with Generics

Sealed classes can use generic types.

```kotlin
sealed class NetworkResult<out T> {

    data class Success<T>(
        val data: T
    ) : NetworkResult<T>()

    data class Error(
        val message: String
    ) : NetworkResult<Nothing>()

    data object Loading : NetworkResult<Nothing>()
}
```

Usage:

```kotlin
val userResult: NetworkResult<User> =
    NetworkResult.Success(
        User(1, "Kedar")
    )

val errorResult: NetworkResult<User> =
    NetworkResult.Error("Network error")
```

### What does `out T` mean?

`out` makes the generic type parameter covariant.

In simple terms, a result containing a more specific type can be used where a result containing a more general type is expected.

For example, `NetworkResult<User>` can be treated as `NetworkResult<Any>` when `User` is a subtype of `Any`.

This is useful for result wrappers that only produce values of type `T`.

### Why use Nothing?

`Nothing` is Kotlin's bottom type. It is a subtype of every Kotlin type.

The `Loading` and `Error` states do not contain a successful value, so they can be represented as `NetworkResult<Nothing>`.

Because of covariance, these states can also be used as `NetworkResult<User>`, `NetworkResult<Product>`, and other result types.

---

## 11. When Should You Use Sealed Class vs Sealed Interface?

### Choose a sealed class when:

- You need a common constructor.
- You want to maintain shared instance state.
- You want common implementation in a base class.
- You are modelling a hierarchy with a shared base type.

### Choose a sealed interface when:

- You need a restricted set of implementations.
- Different classes need to implement the same contract.
- Your classes already extend another base class.
- You want a type to implement multiple interfaces.

### Practical Android examples

| Requirement | Good Choice |
|---|---|
| API response states | Sealed class or interface |
| Screen UI states | Sealed interface or class |
| Navigation events | Sealed interface |
| Payment result hierarchy | Sealed interface or class |
| Shared base state and constructor | Sealed class |
| Events implemented by different class hierarchies | Sealed interface |

There is no universal winner. Choose based on whether you need shared class state or a flexible interface contract.

---

## 12. Common Interview Questions

### Q1. What is a sealed class in Kotlin?

A sealed class represents a restricted class hierarchy. Its direct subclasses must be declared in the same package and module, allowing the compiler to understand the known set of direct subtypes.

### Q2. What is a sealed interface?

A sealed interface restricts its direct implementors to a known hierarchy. Unlike a sealed class, it allows a class to implement multiple interfaces and extend another class.

### Q3. Can a sealed class have a constructor?

Yes. A sealed class can have primary or secondary constructors.

### Q4. Can a sealed interface have a constructor?

No. Interfaces cannot have constructors.

### Q5. Can we create an object of a sealed class?

No. A sealed class is abstract and cannot be instantiated directly. We create instances of its subclasses.

### Q6. Can a class inherit from multiple sealed classes?

No. Kotlin classes can directly extend only one class. However, they can implement multiple interfaces, including sealed interfaces when the package and module restrictions are satisfied.

### Q7. Why is a sealed class useful with when?

The compiler can check whether all possible direct subtypes and their relevant branches are covered. This reduces missing-case errors when handling states.

### Q8. Can sealed classes have data classes as subclasses?

Yes. This is very common when each state needs to carry data.

### Q9. Can sealed interfaces have data classes as implementations?

Yes. A data class can implement a sealed interface.

### Q10. What happens if we add a new subtype to a sealed class?

The compiler can report non-exhaustive `when` expressions that need to handle the new subtype, provided those expressions are compiled against the updated hierarchy.

### Q11. Can a sealed class have an open subclass?

Yes. A direct subclass can be `open` or `abstract`. Its indirect subclasses can be declared outside the sealed type's package and module.

### Q12. Are sealed classes and enums the same?

No. Enums represent a fixed set of singleton constants. Sealed classes represent a restricted hierarchy in which each subtype can have its own properties, data, and behavior.

---

## 13. Quick Revision

| Concept | Remember |
|---|---|
| Sealed class | Restricted class hierarchy |
| Sealed interface | Restricted interface implementation hierarchy |
| Constructor | Sealed class supports constructors |
| Interface constructor | Not allowed |
| Multiple class inheritance | Not supported |
| Multiple interface implementation | Supported |
| when expression | Supports exhaustive checking |
| Common Android use | API results and UI states |
| Enum vs sealed | Constants vs different data-carrying subtypes |

### Final Memory Trick

```text
Sealed Class
    |
    |-- Has constructors
    |-- Can hold shared state
    |-- One class inheritance
    |-- Restricted direct subclasses

Sealed Interface
    |
    |-- No constructors
    |-- Defines a contract
    |-- Multiple interface implementation
    |-- Restricted direct implementors
```

**Interview tip:** If an interviewer asks why you use sealed types in Android, explain that they model a finite set of states, make `when` expressions exhaustive, and help avoid invalid or incomplete UI and API state handling.

---

## 14. Practice Questions

1. Create a sealed class for Login states: Idle, Loading, Success, and Error.
2. Create a sealed interface for payment methods: CreditCard, UPI, and Cash.
3. Implement an exhaustive `when` expression for a sealed class.
4. Explain why `Nothing` is useful in a generic API result wrapper.
5. Can a class extend an abstract class and implement a sealed interface?
6. What happens when you add a new subtype to an existing sealed hierarchy?
7. When would you choose a sealed interface instead of a sealed class?

**Suggested GitHub location:**

```text
kotlin/
└── Sealed-Class-and-Sealed-Interface/
    └── README.md
```