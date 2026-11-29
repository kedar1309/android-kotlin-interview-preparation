
<img src="images/ScopeFunctions.png"
alt="ScopeFunctions LinkedIn Post"
width="900"/>

# Kotlin Scope Functions

## 1. What Are Scope Functions?

Kotlin provides five standard scope functions:

1. `let`
2. `run`
3. `with`
4. `apply`
5. `also`

Scope functions execute a block of code within the context of an object.

They help us write cleaner and more readable Kotlin code by reducing repeated object references.

**The five scope functions differ mainly in two ways:**

- How we access the context object: `this` or `it`
- What the function returns: the lambda result or the context object itself

---

## 2. Quick Comparison

| Function | Object Reference | Returns | Common Use Case |
|---|---|---|---|
| `let` | `it` | Lambda result | Null checks, transformations |
| `run` | `this` | Lambda result | Execute operations and calculate a result |
| `with` | `this` | Lambda result | Group operations on an object |
| `apply` | `this` | Context object | Object configuration |
| `also` | `it` | Context object | Logging, debugging, additional actions |

### Easy way to remember

- `let` → Work with the object and return a result.
- `run` → Execute a block and return its result.
- `with` → Perform multiple operations on an object.
- `apply` → Configure an object.
- `also` → Perform additional actions without changing the object.

---

## 3. let()

### What is let()?

`let` executes a block of code using the object as `it` and returns the result of the lambda.

### Syntax

```kotlin
object.let {
    // Access object using it
    // Return lambda result
}
```

### Example

```kotlin
val name = "Kotlin"

val result = name.let {
    println("Name: $it")
    it.length
}

println(result)
```

**Output:**

```text
Name: Kotlin
6
```

Here:
- `it` refers to the original String object.
- `it.length` is the last expression.
- `let` returns `6`, not the original String.

### Real-world example: Null safety

```kotlin
val userName: String? = "Kedar"

userName?.let {
    println("Welcome $it")
}
```

**Output:**

```text
Welcome Kedar
```

If `userName` is null, the block is not executed.

### When to use let()

- Null-safe operations using `?.let`.
- Transforming an object into another value.
- Executing a block when an object is not null.
- Limiting the scope of a temporary variable.

---

## 4. run()

### What is run()?

`run` executes a block of code using the object as `this` and returns the result of the lambda.

### Syntax

```kotlin
object.run {
    // Access object members directly
    // Return lambda result
}
```

### Example

```kotlin
val name = "Kotlin"

val result = name.run {
    println("Name: $this")
    length
}

println(result)
```

**Output:**

```text
Name: Kotlin
6
```

Notice:
- `this` refers to the String object.
- We can access `length` directly without writing `this.length`.
- The last expression determines the return value.

### run() without a receiver

Kotlin also provides a standalone `run` function.

```kotlin
val result = run {
    val a = 10
    val b = 20

    a + b
}

println(result)
```

**Output:**

```text
30
```

This is useful when you want to execute a block and return its result without an existing receiver object.

### When to use run()

- Performing multiple operations on an object.
- Calculating and returning a result.
- Creating a temporary scope for local variables.
- Executing a block where direct object member access improves readability.

---

## 5. with()

### What is with()?

`with` executes a block using the supplied object as `this` and returns the result of the lambda.

Unlike the other receiver-based scope functions, `with` is called as a regular function, not as an extension on the object.

### Syntax

```kotlin
with(object) {
    // Access object members directly
    // Return lambda result
}
```

### Example

```kotlin
val person = Person("Kedar", 35)

val result = with(person) {
    println(name)
    println(age)

    "Person details displayed"
}

println(result)
```

**Output:**

```text
Kedar
35
Person details displayed
```

Example model:

```kotlin
data class Person(
    val name: String,
    val age: Int
)
```

Here:
- `with(person)` passes the person object.
- Inside the block, `this` refers to `person`.
- The last expression is returned.

### When to use with()

- Performing multiple operations on an existing object.
- Grouping related operations.
- Avoiding repeated object references.

---

## 6. apply()

### What is apply()?

`apply` executes a block using the object as `this` and returns the original object.

It is mainly used to configure or initialize objects.

### Syntax

```kotlin
object.apply {
    // Configure object using this
}
```

### Example

```kotlin
data class Person(
    var name: String = "",
    var age: Int = 0
)

val person = Person().apply {
    name = "Kedar"
    age = 35
}

println(person)
```

**Output:**

```text
Person(name=Kedar, age=35)
```

Notice:
- We access properties directly using `this`.
- We do not need to write `this.name` or `this.age`.
- `apply` returns the original `Person` object.

### Android example

```kotlin
val intent = Intent(this, HomeActivity::class.java).apply {
    putExtra("USER_NAME", "Kedar")
    putExtra("USER_ID", 101)
}
```

Here, `apply` makes it easy to configure the Intent.

### When to use apply()

- Object initialization.
- Configuring objects.
- Building objects with multiple properties.
- Android Intent, Dialog, and other builder-style APIs.

---

## 7. also()

### What is also()?

`also` executes a block using the object as `it` and returns the original object.

It is useful for performing additional operations such as logging or debugging without changing the object.

### Syntax

```kotlin
object.also {
    // Access object using it
}
```

### Example

```kotlin
val numbers = mutableListOf(1, 2, 3)

val result = numbers.also {
    println("Before adding: $it")
    it.add(4)
}

println("After adding: $result")
```

**Output:**

```text
Before adding: [1, 2, 3]
After adding: [1, 2, 3, 4]
```

Notice:
- `it` refers to the original list.
- We can perform additional operations.
- `also` returns the original list object.

### Logging example

```kotlin
val user = getUser()
    .also {
        println("User received: $it")
    }
```

This is useful when you want to inspect an object while keeping the same object in the chain.

### When to use also()

- Logging.
- Debugging.
- Tracking intermediate values.
- Performing additional actions without changing the returned object.

---

## 8. let() vs run() vs with() vs apply() vs also()

| Feature | let | run | with | apply | also |
|---|---|---|---|---|---|
| Object reference | `it` | `this` | `this` | `this` | `it` |
| Returns | Lambda result | Lambda result | Lambda result | Original object | Original object |
| Extension function | Yes | Yes | No | Yes | Yes |
| Null-safe with `?.` | Yes | Yes | No, not directly | Yes | Yes |
| Main purpose | Transformation | Computation | Group operations | Configuration | Additional actions |

### Important interview point

Remember these two groups:

**Returns lambda result:**
- `let`
- `run`
- `with`

**Returns original object:**
- `apply`
- `also`

And:

**Uses `this`:**
- `run`
- `with`
- `apply`

**Uses `it`:**
- `let`
- `also`

---

## 9. Practical Android Examples

### Example 1: let() for null safety

```kotlin
val userName: String? = getUserName()

userName?.let {
    textView.text = it
}
```

If the value is null, the block is skipped.

### Example 2: apply() for Intent configuration

```kotlin
val intent = Intent(this, ProfileActivity::class.java).apply {
    putExtra("USER_ID", 101)
    putExtra("USER_NAME", "Kedar")
}

startActivity(intent)
```

### Example 3: also() for logging API response

```kotlin
repository.getUser()
    .also {
        Log.d("API_RESPONSE", "Response: $it")
    }
```

### Example 4: run() for calculating a result

```kotlin
val totalPrice = cart.run {
    items.sumOf { it.price }
}
```

### Example 5: with() for grouping UI operations

```kotlin
with(binding) {
    titleText.text = "Welcome"
    progressBar.visibility = View.GONE
    contentLayout.visibility = View.VISIBLE
}
```

---

## 10. Scope Functions Chaining

Scope functions can be chained, but avoid chaining too many blocks because it can make code difficult to read.

### Example

```kotlin
val result = "Kotlin"
    .also {
        println("Original value: $it")
    }
    .let {
        it.uppercase()
    }
    .run {
        length
    }

println(result)
```

**Output:**

```text
Original value: Kotlin
6
```

Step-by-step:

1. `also` logs the original String and returns it.
2. `let` converts the String to uppercase and returns the new String.
3. `run` calculates the length and returns an Integer.
4. Final result is `6`.

---

## 11. Common Mistakes

### Mistake 1: Confusing it and this

```kotlin
person.apply {
    name = "Kedar"
}
```

Inside `apply`, `this` refers to the person object.

```kotlin
person.also {
    println(it.name)
}
```

Inside `also`, `it` refers to the person object.

### Mistake 2: Assuming let returns the original object

```kotlin
val result = "Kotlin".let {
    it.length
}
```

The result is `6`, not `"Kotlin"`.

### Mistake 3: Assuming apply returns the last expression

```kotlin
val result = Person().apply {
    name = "Kedar"
    age = 35
}
```

The result is the `Person` object, not `35`.

### Mistake 4: Using too many nested scope functions

Avoid deeply nested `let`, `run`, and `also` blocks when they make variable references confusing. Prefer simple, readable code.

---

## 12. Interview Questions and Answers

### Q1. What are Kotlin scope functions?

Scope functions execute a block of code within the context of an object. Kotlin provides five scope functions: `let`, `run`, `with`, `apply`, and `also`.

### Q2. What is the difference between let and also?

- `let` returns the lambda result.
- `also` returns the original object.
- Both use `it` to access the context object.

### Q3. What is the difference between run and apply?

- Both use `this` to access the context object.
- `run` returns the lambda result.
- `apply` returns the original object.

### Q4. What is the difference between with and run?

Both use `this` and return the lambda result.

The main difference is how they are called:

```kotlin
with(person) {
    name
}
```

```kotlin
person.run {
    name
}
```

`with` is a regular function, while `run` is an extension function.

### Q5. Which scope function is best for object initialization?

`apply`, because it returns the original object and allows direct property configuration.

### Q6. Which scope function is commonly used for null checks?

`let` with the safe-call operator:

```kotlin
user?.let {
    println(it.name)
}
```

### Q7. Can scope functions improve performance?

Scope functions primarily improve code readability and organization. They are inline standard-library functions