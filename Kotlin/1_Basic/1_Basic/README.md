# Kotlin Interview Preparation – Important Concepts

# 1. Type Inference vs Smart Casting

## 1.1 What is Type Inference?

Type inference is a Kotlin feature where the compiler automatically identifies the data type of a variable based on the assigned value.

We do not always need to explicitly specify the type.

### Example 1: Without Type Inference

```kotlin
val name: String = "Kotlin"
val age: Int = 30
val salary: Double = 75000.50
```

### Example 2: With Type Inference

```kotlin
val name = "Kotlin"
val age = 30
val salary = 75000.50
```

The Kotlin compiler automatically identifies:

- `name` as String
- `age` as Int
- `salary` as Double

### Example 3: Function Return Type Inference

```kotlin
fun add(a: Int, b: Int) = a + b

fun getName() = "Kedar"
```

The compiler infers:

- `add()` returns Int.
- `getName()` returns String.

### Important Points

- Type inference happens at compile time.
- It reduces unnecessary type declarations.
- Kotlin remains a statically typed language.
- Once inferred, the variable's type cannot be changed.

```kotlin
var age = 30

age = 35       // Valid

// age = "Kotlin"  // Compilation error
```

---

## 1.2 What is Smart Casting?

Smart casting is a Kotlin feature where the compiler automatically converts a variable to a more specific type after checking its type.

We do not need to manually cast the variable.

### Example 1: Without Smart Casting

```kotlin
fun printLength(value: Any) {

    if (value is String) {
        println(value.length)
    }
}
```

Here:
- Initially, `value` has type `Any`.
- We check whether it is a String.
- Inside the `if` block, Kotlin automatically treats it as String.
- We can directly access `length`.

**Output:**

```text
Kotlin
6
```

### Example 2: Using is Operator

```kotlin
fun checkValue(value: Any) {

    if (value is Int) {
        println(value + 10)
    } else if (value is String) {
        println(value.uppercase())
    }
}
```

Usage:

```kotlin
checkValue(20)
checkValue("kotlin")
```

**Output:**

```text
30
KOTLIN
```

### Example 3: Smart Casting with when

```kotlin
fun process(value: Any) {

    when (value) {

        is String -> println(value.length)

        is Int -> println(value * 2)

        is Boolean -> println("Boolean value: $value")

        else -> println("Unknown type")
    }
}
```

Kotlin automatically smart casts `value` inside each matching branch.

---

## 1.3 When Does Smart Casting Work?

Smart casting works when the compiler can guarantee that the variable cannot change between the type check and its use.

It generally works with:

- Local `val` variables.
- Local `var` variables that the compiler can prove are not modified.
- Stable properties with suitable visibility and accessors.

It may not work with:

- Mutable properties that can change.
- Properties with custom getters.
- Properties that can be modified from another execution context.

### Example: Smart Casting Limitation

```kotlin
class User {
    var name: Any = "Kedar"

    fun printName() {
        if (name is String) {
            // println(name.length)
            // Smart cast may be impossible because
            // name is a mutable property.
        }
    }
}
```

One solution is to create a local immutable variable:

```kotlin
class User {
    var name: Any = "Kedar"

    fun printName() {
        val currentName = name

        if (currentName is String) {
            println(currentName.length)
        }
    }
}
```

### Type Inference vs Smart Casting

| Feature | Type Inference | Smart Casting |
|---|---|---|
| Meaning | Compiler identifies a variable's type | Compiler automatically narrows a variable's type |
| When | During type analysis | After a successful type check |
| Common syntax | `val name = "Kotlin"` | `if (value is String)` |
| Purpose | Avoid explicit type declarations | Avoid explicit casting |
| Example | `val age = 30` | `value.length` after `is String` |

### Interview Questions

**Q1. Is Kotlin statically typed or dynamically typed?**

Kotlin is statically typed. Types are checked at compile time, even when the compiler infers them automatically.

**Q2. What is the difference between type inference and smart casting?**

Type inference determines the type of a variable automatically. Smart casting narrows an already declared type after a successful type check.

**Q3. Does smart casting work with mutable variables?**

It can work with local mutable variables when the compiler can guarantee their stability. It may fail for mutable properties or variables that can change unexpectedly.

---

# 2. Difference Between Sequence and List

## 2.1 What is a List?

A List is an ordered collection of elements.

Kotlin provides:

- `List` – read-only collection interface.
- `MutableList` – collection interface that supports modifications.

List operations such as `map()` and `filter()` are eager.

This means the operation is executed immediately and produces a new collection.

### Example

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val result = numbers
    .filter { it > 2 }
    .map { it * 2 }

println(result)
```

**Output:**

```text
[6, 8, 10]
```

What happens?

1. `filter` immediately processes all elements.
2. It creates an intermediate list: `[3, 4, 5]`.
3. `map` processes that list.
4. It creates another list: `[6, 8, 10]`.

---

## 2.2 What is a Sequence?

A Sequence is a Kotlin collection-like abstraction that processes elements lazily.

Unlike List operations, intermediate Sequence operations do not execute immediately.

They execute when a terminal operation is called.

Examples of terminal operations:

- `toList()`
- `first()`
- `count()`
- `sum()`
- `forEach()`

### Example

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val result = numbers
    .asSequence()
    .filter {
        println("Filtering: $it")
        it > 2
    }
    .map {
        println("Mapping: $it")
        it * 2
    }
    .toList()

println(result)
```

**Output:**

```text
Filtering: 1
Filtering: 2
Filtering: 3
Mapping: 3
Filtering: 4
Mapping: 4
Filtering: 5
Mapping: 5
[6, 8, 10]
```

Notice the difference:

- List processes the entire filter operation first, then maps the filtered list.
- Sequence processes each element through the pipeline before moving to the next element.

This is called lazy evaluation.

---

## 2.3 List vs Sequence

| Feature | List | Sequence |
|---|---|---|
| Processing | Eager | Lazy |
| Intermediate operations | Execute immediately | Deferred |
| Intermediate collections | Usually created | Usually avoided |
| Execution | Operation by operation | Element by element through the pipeline |
| Best for | Small or moderate collections | Large collections or multi-step pipelines |
| Terminal operation required | No | Yes, to execute the pipeline |
| Reusability | Can be accessed repeatedly | Usually reusable if backed by a reusable source; some sequences are one-shot |

### Visual Difference

**List – Eager Processing**

```text
Original List
     |
     v
  Filter All
     |
     v
Intermediate List
     |
     v
   Map All
     |
     v
  Final List
```

**Sequence – Lazy Processing**

```text
Original List
     |
     v
  Element 1
     |
     v
   Filter
     |
     v
    Map
     |
     v
  Element 2
     |
     v
   Filter
     |
     v
    Map
     |
     v
  Final Result
```

---

## 2.4 Practical Example: Large Data Processing

Imagine we have one million user records.

We need to:
1. Find active users.
2. Get their names.
3. Find the first user whose name starts with K.

### Using List

```kotlin
val result = users
    .filter { it.isActive }
    .map { it.name }
    .firstOrNull { it.startsWith("K") }
```

The filter and map operations process the entire collection before `firstOrNull()` searches for a match.

### Using Sequence

```kotlin
val result = users
    .asSequence()
    .filter { it.isActive }
    .map { it.name }
    .firstOrNull { it.startsWith("K") }
```

The Sequence processes elements lazily and can stop once it finds the first matching result.

This can avoid processing unnecessary elements.

### Important Performance Consideration

Sequence is not always faster than List.

- For small collections, Sequence overhead may make it slower.
- For large collections with multiple intermediate operations, Sequence can reduce temporary allocations.
- If the terminal operation needs every element, Sequence still processes every element.
- Benchmark performance for critical code instead of assuming Sequence is always better.

### Interview Questions

**Q1. What is the main difference between List and Sequence?**

List operations are generally eager, while Sequence intermediate operations are lazy.

**Q2. Why use Sequence?**

To defer processing, reduce intermediate collection allocations, and potentially stop early when a terminal operation finds a result.

**Q3. Does Sequence always improve performance?**

No. For small collections, its overhead can make it slower.

**Q4. What is a terminal operation?**

An operation that triggers Sequence processing and produces a result, such as `toList()`, `first()` or `count()`.

---

# 3. Lambda Expression

## 3.1 What is a Lambda Expression?

A lambda expression is an anonymous function that can be assigned to a variable, passed as an argument, or returned from another function.

In simple terms:

A lambda is a function without a name.

### Normal Function

```kotlin
fun add(a: Int, b: Int): Int {
    return a + b
}
```

### Lambda Expression

```kotlin
val add = { a: Int, b: Int ->
    a + b
}

println(add(10, 20))
```

**Output:**

```text
30
```

Here:
- `a` and `b` are parameters.
- `->` separates parameters from the lambda body.
- `a + b` is the result.
- The lambda is stored in the variable `add`.

---

## 3.2 Lambda Syntax

```kotlin
val functionName: (ParameterType) -> ReturnType = {
    // Lambda body
}
```

Example:

```kotlin
val square: (Int) -> Int = { number ->
    number * number
}

println(square(5))
```

**Output:**

```text
25
```

---

## 3.3 Lambda with Multiple Parameters

```kotlin
val multiply: (Int, Int) -> Int = { a, b ->
    a * b
}

println(multiply(5, 4))
```

**Output:**

```text
20
```

---

## 3.4 Lambda with No Parameters

```kotlin
val greet: () -> Unit = {
    println("Hello Kotlin")
}

greet()
```

**Output:**

```text
Hello Kotlin
```

`Unit` means the lambda does not return a meaningful value.

---

## 3.5 Understanding it in Lambda

When a lambda has exactly one parameter, Kotlin allows us to use the implicit name `it`.

### Without it

```kotlin
val names = listOf("Kedar", "John", "Alex")

val result = names.filter { name ->
    name.length > 4
}
```

### With it

```kotlin
val result = names.filter {
    it.length > 4
}
```

**Output:**

```text
[Kedar, Alex]
```

Both examples do the same thing.

Use `it` for short, simple lambdas. Use an explicit parameter name when it improves readability.

---

## 3.6 Lambda with Collection Functions

Kotlin collection functions commonly use lambdas.

### map()

Transforms each element.

```kotlin
val numbers = listOf(1, 2, 3)

val result = numbers.map {
    it * 2
}

println(result)
```

Output:

```text
[2, 4, 6]
```

### filter()

Filters elements based on a condition.

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val result = numbers.filter {
    it % 2 == 0
}

println(result)
```

Output:

```text
[2, 4]
```

### forEach()

Executes an operation for each element.

```kotlin
val names = listOf("Kedar", "John")

names.forEach {
    println(it)
}
```

Output:

```text
Kedar
John
```

---

## 3.7 Lambda as a Function Parameter

We can pass a lambda to another function.

```kotlin
fun calculate(
    a: Int,
    b: Int,
    operation: (Int, Int) -> Int
): Int {
    return operation(a, b)
}
```

Usage:

```kotlin
val addition = calculate(10, 20) { x, y ->
    x + y
}

val multiplication = calculate(10, 20) { x, y ->
    x * y
}

println(addition)
println(multiplication)
```

Output:

```text
30
200
```

This is an example of a higher-order function.

---

## 3.8 Lambda in Android Development

Lambdas are widely used in Android development.

### Jetpack Compose onClick

```kotlin
Button(
    onClick = {
        println("Button clicked")
    }
) {
    Text("Click Me")
}
```

The `onClick` parameter accepts a function with no parameters and a Unit return type.

### RecyclerView Click Listener

```kotlin
interface OnItemClickListener {
    fun onItemClick(user: User)
}
```

Alternatively, use a lambda:

```kotlin
class UserAdapter(
    private val onItemClick: (User) -> Unit
) {
    fun onUserSelected(user: User) {
        onItemClick(user)
    }
}
```

Usage:

```kotlin
val adapter = UserAdapter { user ->
    println("Selected: ${user.name}")
}
```

Lambdas make callback handling concise and flexible.

### Interview Questions

**Q1. What is a lambda expression?**

A lambda is an anonymous function that can be stored in a variable or passed as an argument to another function.

**Q2. What does `it` mean in Kotlin?**

`it` is the implicit parameter name for a lambda with exactly one parameter when no explicit parameter name is declared.

**Q3. What is the difference between a lambda and a normal function?**

A normal function has a declared name. A lambda is an anonymous function value that can be passed around as data.

**Q4. Where are lambdas used in Android?**

Common examples include Compose callbacks, click listeners, collection operations, event handling, and asynchronous callbacks.

---

# 4. What Is Reified in Kotlin?

## 4.1 What is Reified?

In Kotlin, `reified` is a keyword used with generic type parameters in inline functions.

It allows us to access the actual generic type at runtime.

Normally, generic type information is erased at runtime due to type erasure.

With `reified`, Kotlin allows certain runtime type checks and operations using the generic type.

### Understanding the Problem: Type Erasure

Consider:

```kotlin
fun <T> checkType(value: Any) {
    // if (value is T) {
    //     println("Matching type")
    // }
}
```

This does not compile:

```kotlin
// Cannot check for instance of erased type: T
```

Why?

Because the generic type `T` is not available for this kind of runtime check after type erasure.

---

## 4.2 Solution: Use Reified

To use `reified`, the function must be marked `inline`.

```kotlin
inline fun <reified T> checkType(value: Any) {

    if (value is T) {
        println("Matching type")
    } else {
        println("Different type")
    }
}
```

Usage:

```kotlin
checkType<String>("Kotlin")
checkType<Int>("Kotlin")
```

Output:

```text
Matching type
Different type
```

Here:
- `inline` allows the compiler to inline the function.
- `reified T` makes the actual type available for supported runtime operations.
- We can use `is T` directly.

---

## 4.3 Reified with Type Checking

```kotlin
inline fun <reified T> Any.isType(): Boolean {
    return this is T
}
```

Usage:

```kotlin
println("Kotlin".isType<String>())
println(100.isType<Int>())
println(100.isType<String>())
```

Output:

```text
true
true
false
```

---

## 4.4 Reified with Android Intent

One practical Android example is retrieving an Activity class without passing `Class<T>` explicitly.

```kotlin
inline fun <reified T : Activity> Context.openActivity() {

    val intent = Intent(this, T::class.java)

    startActivity(intent)
}
```

Usage:

```kotlin
openActivity<ProfileActivity>()
```

Here:
- `T` represents the Activity type.
- `T::class.java` accesses its Java Class.
- `reified` allows the generic type to be accessed inside the inline function.

Without reified, we would normally pass the class explicitly:

```kotlin
fun <T : Activity> Context.openActivity(
    activityClass: Class<T>
) {
    val intent = Intent(this, activityClass)
    startActivity(intent)
}
```

---

## 4.5 Reified with Filtering

```kotlin
inline fun <reified T> List<Any>.filterByType(): List<T> {
    return filterIsInstance<T>()
}
```

Usage:

```kotlin
val values: List<Any> = listOf(
    "Kotlin",
    10,
    "Android",
    20
)

val strings = values.filterByType<String>()

println(strings)
```

Output:

```text
[Kotlin, Android]
```

---

## 4.6 Important Rules of Reified

1. `reified` can only be used with type parameters of inline functions.
2. It makes the actual type argument available for supported runtime operations.
3. It helps with `is T`, `as T`, and `T::class`.
4. It does not remove all limitations of type erasure.
5. For example, checking `value is List<String>` is still not generally possible because the nested generic type argument is erased.

### Reified vs Normal Generic

| Feature | Normal Generic | Reified Generic |
|---|---|---|
| Type parameter | Generic type `T` | Runtime-accessible type `T` in supported operations |
| Type erasure | Applies | Still applies to nested generic arguments |
| Runtime type check | Cannot generally check `is T` | Can check `is T` |
| Inline required | No | Yes |
| `T::class` | Not directly available | Available in supported inline contexts |

### Interview Questions

**Q1. What is reified in Kotlin?**

`reified` allows an inline function to access its generic type parameter at runtime for supported operations.

**Q2. Why should reified be used with inline?**

Inlining makes the actual type argument available at the call site, allowing the compiler to generate type-specific code.

**Q3. Can we use reified in a normal function?**

No. Reified type parameters can only be declared on inline functions.

**Q4. What is type erasure?**

Type erasure means generic type arguments are generally not retained as runtime type information. This limits certain generic runtime checks.

**Q5. Can reified check `List<String>` at runtime?**

No, not fully. The outer List type can be checked, but its generic element type is erased.

---

# 5. Checked Exception vs Unchecked Exception

## 5.1 What is an Exception?

An exception is an event that interrupts the normal execution of a program.

Examples:
- File not found.
- Network failure.
- Null pointer access.
- Invalid input.
- Database operation failure.

In Java, exceptions are commonly divided into:

1. Checked Exceptions
2. Unchecked Exceptions

**Important:** Kotlin does not enforce checked exceptions. This is a major difference between Java and Kotlin.

---

## 5.2 What is a Checked Exception?

A checked exception is an exception that the Java compiler requires you to handle or declare.

You must either:
- Handle it using `try-catch`.
- Declare it using `throws`.

### Java Example

```java
import java.io.FileReader;
import java.io.IOException;

public class FileExample {

    public void readFile() throws IOException {

        FileReader reader =
            new FileReader("data.txt");

        reader.close();
    }
}
```

`IOException` is a checked exception.

The compiler requires the method to handle or declare it.

### Handling with try-catch

```java
try {
    FileReader reader =
        new FileReader("data.txt");

    reader.close();

} catch (IOException e) {
    System.out.println(e.getMessage());
}
```

---

## 5.3 What is an Unchecked Exception?

An unchecked exception is an exception that the Java compiler does not require you to handle or declare.

These exceptions commonly occur due to programming errors or invalid operations.

Examples:

- NullPointerException
- ArithmeticException
- IllegalArgumentException
- IndexOutOfBoundsException
- ClassCastException

### Java Example

```java
public class Example {

    public static void main(String[] args) {

        int result = 10 / 0;

        System.out.println(result);
    }
}
```

This causes:

```text
ArithmeticException: / by zero
```

The compiler does not require a try-catch block.

---

## 5.4 Checked vs Unchecked Exceptions

| Feature | Checked Exception | Unchecked Exception |
|---|---|---|
| Compiler enforcement | Must handle or declare | Not required |
| Handling | try-catch or throws | Optional |
| Common cause | Recoverable external conditions | Programming errors or invalid operations |
| Example | IOException | NullPointerException |
| Java compiler | Checks handling | Does not require handling |

### Java Exception Hierarchy

```text
Throwable
   |
   |--- Error
   |
   |--- Exception
           |
           |--- IOException
           |--- SQLException
           |
           |--- RuntimeException
                   |
                   |--- NullPointerException
                   |--- ArithmeticException
                   |--- IllegalArgumentException
```

Important:
- `Error` represents serious problems generally not intended to be handled by normal application code.
- Checked exceptions are generally subclasses of `Exception` that are not subclasses of `RuntimeException`.
- Unchecked exceptions include `RuntimeException` and its subclasses, as well as `Error` and its subclasses.

---

## 5.5 How Does Kotlin Handle Exceptions?

Kotlin does not have checked exceptions.

This means the compiler does not force you to catch or declare exceptions.

### Kotlin Example

```kotlin
import java.io.FileReader

fun readFile() {

    val reader = FileReader("data.txt")

    reader.close()
}
```

Kotlin allows this without a mandatory `try-catch` or `throws` declaration.

The operation can still throw `IOException` at runtime.

### Handling Exceptions in Kotlin

```kotlin
fun readFile() {

    try {

        val reader = FileReader("data.txt")
        reader.close()

    } catch (e: IOException) {

        println("File error: ${e.message}")

    } finally {

        println("Execution completed")
    }
}
```

### Kotlin try-catch as an Expression

In Kotlin, `try-catch` can return a value.

```kotlin
val number = try {
    "100".toInt()
} catch (e: NumberFormatException) {
    0
}

println(number)
```

Output:

```text
100
```

If conversion fails, the value becomes `0`.

---

## 5.6 Kotlin Best Practice: Use runCatching

Kotlin provides `runCatching` to execute a block and capture its success or failure in a `Result`.

```kotlin
val result = runCatching {
    "100".toInt()
}

result
    .onSuccess {
        println("Success: $it")
    }
    .onFailure {
        println("Error: ${it.message}")
    }
```

Output:

```text
Success: 100
```

Important:
- `runCatching` catches `Throwable`, not only `Exception`.
- Be careful not to unintentionally swallow serious errors such as `OutOfMemoryError` or cancellation-related exceptions.
- In coroutine code, preserve cancellation by rethrowing `CancellationException` when handling broad exceptions.

### Android Coroutine Example

```kotlin
viewModelScope.launch {

    try {
        val user = repository.getUser()

        _uiState.value = UserUiState.Success(user)

    } catch (e: CancellationException) {
        throw e

    } catch (e: Exception) {
        _uiState.value = UserUiState.Error(
            e.message ?: "Something went wrong"
        )
    }
}
```

Why rethrow `CancellationException`?

Because coroutine cancellation is part of structured concurrency. Treating cancellation as a normal application error can break expected cancellation behavior.

---

## 5.7 Checked Exception vs Unchecked Exception in Java and Kotlin

| Feature | Java | Kotlin |
|---|---|---|
| Checked exceptions | Supported and enforced | Not enforced |
| Unchecked exceptions | Supported | Supported |
| try-catch | Required for checked exceptions or optional otherwise | Optional |
| throws declaration | Used to declare checked exceptions | Not required |
| Compiler checks exception handling | Yes, for checked exceptions | No |

### Important Interview Point

Kotlin does not enforce checked exceptions, but Java checked exceptions can still be thrown when calling Java APIs from Kotlin.

If a Kotlin function is called from Java and you want Java callers to see a checked exception declaration, you can use `@Throws`.

```kotlin
@Throws(IOException::class)
fun readFile() {
    // File reading logic
}
```

This generates a Java-visible `throws IOException` declaration. It does not make Kotlin enforce checked exception handling.

---

# 6. Quick Interview Revision

| Topic | Key Point |
|---|---|
| Type Inference | Compiler automatically identifies variable type |
| Smart Casting | Compiler narrows type after successful type check |
| List | Eager collection processing |
| Sequence | Lazy collection processing |
| Lambda | Anonymous function |
| `it` | Implicit name for a single lambda parameter |
| Reified | Runtime access to generic type in inline functions |
| Type Erasure | Generic type arguments are generally unavailable at runtime |
| Checked Exception | Java compiler requires handling or declaration |
| Unchecked Exception | Java compiler does not require handling |
| Kotlin Exceptions | No checked exception enforcement |

---

# 7. Common Interview Questions

1. Is Kotlin statically typed or dynamically typed?
2. What is the difference between type inference and smart casting?
3. Why does smart casting sometimes fail with mutable properties?
4. What is the difference between List and Sequence?
5. What is lazy evaluation?
6. Does Sequence always perform better than List?
7. What is a lambda expression?
8. What is the difference between a lambda and a higher-order function?
9. What does `it` mean in Kotlin?
10. What is type erasure?
11. Why is `reified` used with inline functions?
12. Can reified access nested generic type arguments?
13. What is the difference between checked and unchecked exceptions in Java?
14. Does Kotlin support checked exceptions?
15. Why should `CancellationException` be rethrown in coroutine exception handling?

---

# 8. Suggested GitHub Folder Structure

```text
android-kotlin-interview-preparation/
│
└── kotlin/
    │
    ├── Type-Inference-vs-Smart-Casting/
    │   └── README.md
    │
    ├── List-vs-Sequence/
    │   └── README.md
    │
    ├── Lambda-Expression/
    │   └── README.md
    │
    ├── Reified/
    │   └── README.md
    │
    └── Checked-vs-Unchecked-Exception/
        └── README.md
```

**Final interview tip:** Focus especially on smart casting limitations, eager vs lazy execution, lambda function types, why `reified` requires `inline`, and why Kotlin does not enforce checked exceptions. These concepts are useful in both Kotlin coding rounds and Android technical interviews.