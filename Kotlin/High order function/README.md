<img src="images/Kotlin Higher-Order Functions Infographic.png"
alt="Kotlin Collections Infographic Guide LinkedIn Post"
width="900"/>

# Kotlin Higher-Order Functions

## 1. What is a Higher-Order Function?

A **Higher-Order Function** is a function that does at least one of the following:

1. Accepts another function as a parameter.
2. Returns a function as its result.

In simple words:

A function can accept another function or return another function.

### Simple Example

```kotlin
fun calculate(
    a: Int,
    b: Int,
    operation: (Int, Int) -> Int
): Int {

    return operation(a, b)
}
```

Calling the function:

```kotlin
fun main() {

    val result = calculate(10, 5) { a, b ->
        a + b
    }

    println(result)
}
```

Output:

```text
15
```

### Explanation

- `calculate()` is a higher-order function.
- `operation` is a function parameter.
- `(Int, Int) -> Int` describes the function type.
- `{ a, b -> a + b }` is a lambda expression.
- The lambda is passed to `calculate()` and executed inside it.

---

## 2. What is a Function Type?

A function type describes the parameters and return type of a function.

Syntax:

```kotlin
(ParameterTypes) -> ReturnType
```

Examples:

| Function Type | Meaning |
|---|---|
| `() -> Unit` | No parameters, returns nothing meaningful |
| `(Int) -> Int` | Accepts Int and returns Int |
| `(Int, Int) -> Int` | Accepts two Int values and returns Int |
| `(String) -> Boolean` | Accepts String and returns Boolean |
| `() -> String` | No parameters, returns String |

Example:

```kotlin
val square: (Int) -> Int = { number ->
    number * number
}

println(square(5))
```

Output:

```text
25
```

Here, `square` is a variable that stores a function.

---

## 3. Higher-Order Function Accepting a Function

A higher-order function can receive another function as an argument.

Example:

```kotlin
fun performOperation(
    number: Int,
    operation: (Int) -> Int
): Int {

    return operation(number)
}
```

Calling it:

```kotlin
fun main() {

    val result = performOperation(5) { number ->
        number * number
    }

    println(result)
}
```

Output:

```text
25
```

Another example:

```kotlin
fun greet(
    name: String,
    callback: (String) -> Unit
) {
    callback("Hello, $name")
}

fun main() {

    greet("Kedar") { message ->
        println(message)
    }
}
```

Output:

```text
Hello, Kedar
```

Here, `callback` is passed as a function parameter.

---

## 4. Higher-Order Function Returning a Function

A higher-order function can also return another function.

Example:

```kotlin
fun getOperation(): (Int, Int) -> Int {

    return { a, b ->
        a + b
    }
}
```

Calling it:

```kotlin
fun main() {

    val operation = getOperation()

    val result = operation(10, 20)

    println(result)
}
```

Output:

```text
30
```

Explanation:

1. `getOperation()` returns a function.
2. The returned function accepts two integers.
3. It adds both integers.
4. We execute the returned function using `operation(10, 20)`.

---

## 5. What is a Lambda Expression?

A Lambda is an anonymous function that can be stored in a variable or passed as an argument.

Syntax:

