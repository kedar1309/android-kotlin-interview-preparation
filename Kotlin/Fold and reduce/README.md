<img src="images/Kotlin fold() vs reduce() Infographic.png"
alt="Kotlin Collections Infographic Guide LinkedIn Post"
width="900"/>

# Kotlin fold() vs reduce()

## 1. What are fold() and reduce()?

In Kotlin, `fold()` and `reduce()` are collection functions used to process all elements and return a single result.

For example, consider this list:

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)
```

We want to calculate the sum of all numbers.

Expected result:

```text
1 + 2 + 3 + 4 + 5 = 15
```

We can achieve this using either `fold()` or `reduce()`.

---

## 2. What is reduce()?

`reduce()` processes a collection by using its first element as the initial accumulator.

### Syntax

```kotlin
collection.reduce { accumulator, currentElement ->
    // Operation
}
```

### Example: Sum of Numbers

```kotlin
fun main() {

    val numbers = listOf(1, 2, 3, 4, 5)

    val result = numbers.reduce { accumulator, number ->
        accumulator + number
    }

    println(result)
}
```

Output:

```text
15
```

### How Does reduce() Work?

Let's understand step by step.

Input:

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)
```

| Step | Accumulator | Current Element | Result |
|---|---:|---:|---:|
| Initial | 1 | - | 1 |
| 1 | 1 | 2 | 3 |
| 2 | 3 | 3 | 6 |
| 3 | 6 | 4 | 10 |
| 4 | 10 | 5 | 15 |

Final result:

```text
15
```

**Important:** `reduce()` starts with the first element. It does not accept a separate initial value.

---

## 3. What is fold()?

`fold()` also processes a collection and combines its elements into one result.

However, unlike `reduce()`, it accepts an initial value.

### Syntax

```kotlin
collection.fold(initialValue) { accumulator, currentElement ->
    // Operation
}
```

### Example: Sum of Numbers

```kotlin
fun main() {

    val numbers = listOf(1, 2, 3, 4, 5)

    val result = numbers.fold(0) { accumulator, number ->
        accumulator + number
    }

    println(result)
}
```

Output:

```text
15
```

### How Does fold() Work?

Input:

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)
```

Initial value:

```kotlin
fold(0)
```

| Step | Accumulator | Current Element | Result |
|---|---:|---:|---:|
| Initial | 0 | - | 0 |
| 1 | 0 | 1 | 1 |
| 2 | 1 | 2 | 3 |
| 3 | 3 | 3 | 6 |
| 4 | 6 | 4 | 10 |
| 5 | 10 | 5 | 15 |

Final result:

```text
15
```

**Important:** `fold()` starts with the initial value supplied by us.

---

## 4. Main Difference Between fold() and reduce()

| Feature | fold() | reduce() |
|---|---|---|
| Initial value | Required | Not provided |
| Starting point | User-provided initial value | First collection element |
| Empty collection | Returns initial value | Throws exception |
| Accumulator type | Can differ from element type | Same as element type |
| Returns | Accumulated result | Accumulated result |
| Use case | Flexible aggregation | Combining elements of same type |

### Example: Empty Collection

Using fold():

```kotlin
val numbers = emptyList<Int>()

val result = numbers.fold(0) { acc, num ->
    acc + num
}

println(result)
```

Output:

```text
0
```

Using reduce():

```kotlin
val numbers = emptyList<Int>()

val result = numbers.reduce { acc, num ->
    acc + num
}
```

Result:

```text
UnsupportedOperationException
```

**Interview Point:** `reduce()` throws an exception for an empty collection because it has no first element to use as the initial accumulator.

---

## 5. Important Difference: Accumulator Type

One of the most important differences is that `fold()` can return a different type from the collection elements.

`reduce()` keeps the accumulator type the same as the element type.

### Example: Calculate Sum as String

Using fold():

```kotlin
val numbers = listOf(1, 2, 3, 4)

val result = numbers.fold("Sum:") { acc, num ->
    "$acc $num"
}

println(result)
```

Output:

```text
Sum: 1 2 3 4
```

Here:
- Collection element type = Int
- Accumulator type = String
- Return type = String

This is possible because `fold()` supports a separate accumulator type.

A similar operation cannot be directly performed using `reduce()` because its accumulator must remain an `Int` for this collection.

---

## 6. Practical Examples

### Example 1: Find the Product of Numbers

Using reduce():

```kotlin
val numbers = listOf(1, 2, 3, 4)

val result = numbers.reduce { acc, num ->
    acc * num
}

println(result)
```

Output:

```text
24
```

Using