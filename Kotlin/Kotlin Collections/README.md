<img src="images/Kotlin Collections Infographic Guide.png"
alt="Kotlin Collections Infographic Guide LinkedIn Post"
width="900"/>


# Kotlin Collections

## 1. What are Collections in Kotlin?

A Collection is a group of objects stored together.

For example, consider an Android application displaying a list of users.

```kotlin
val users = listOf("John", "David", "Kedar", "Alex")
```

Instead of creating separate variables for each user, we can store all users in a single collection.

Kotlin provides three main collection types:

1. List
2. Set
3. Map

### Collection Hierarchy

```text
             Collection
                 |
       +---------+---------+
       |         |         |
      List      Set      Map*
       |         |
   MutableList MutableSet
```

*Map is a separate collection interface in Kotlin, not a subtype of Collection.*

---

## 2. Types of Collections

Kotlin collections are divided into two categories:

### 2.1 Read-Only Collections

We can read data but cannot modify the collection through its reference.

Examples:

```kotlin
val numbers = listOf(10, 20, 30)

val names = setOf("John", "David", "Alex")

val users = mapOf(
    1 to "John",
    2 to "David"
)
```

### 2.2 Mutable Collections

We can add, remove, and update elements.

Examples:

```kotlin
val numbers = mutableListOf(10, 20, 30)

numbers.add(40)
numbers.remove(10)

println(numbers)
```

Output:

```text
[20, 30, 40]
```

### Read-Only vs Mutable Collections

| Feature | Read-Only | Mutable |
|---|---|---|
| Add elements | No | Yes |
| Remove elements | No | Yes |
| Update elements | No | Yes, where supported |
| Read elements | Yes | Yes |
| Examples | listOf(), setOf() | mutableListOf(), mutableSetOf() |

**Important:** Read-only does not necessarily mean immutable. Another reference may still modify the underlying collection.

---

# 3. List in Kotlin

## What is a List?

A List is an ordered collection that allows duplicate elements.

Important characteristics:

- Maintains insertion order.
- Allows duplicate values.
- Supports index-based access.
- Can contain null values if its element type allows them.

### Example

```kotlin
val names = listOf("John", "David", "Kedar", "John")

println(names)
```

Output:

```text
[John, David, Kedar, John]
```

Notice that John appears twice.

### Access List Elements

```kotlin
val names = listOf("John", "David", "Kedar")

println(names[0])
println(names[1])
println(names[2])
```

Output:

```text
John
David
Kedar
```

### Common List Functions

```kotlin
val numbers = listOf(10, 20, 30, 40, 50)

println(numbers.size)       // 5
println(numbers.first())    // 10
println(numbers.last())     // 50
println(numbers.contains(30)) // true
println(numbers.isEmpty())  // false
println(numbers.getOrNull(10)) // null
```

### MutableList

A MutableList allows adding, removing, and updating elements.

```kotlin
val numbers = mutableListOf(10, 20, 30)

numbers.add(40)

numbers.remove(20)

numbers[0] = 100

println(numbers)
```

Output:

```text
[100, 30, 40]
```

### Important MutableList Functions

| Function | Description |
|---|---|
| add() | Adds an element |
| addAll() | Adds multiple elements |
| remove() | Removes an element |
| removeAt() | Removes an element at an index |
| clear() | Removes all elements |
| set() | Updates an element |
| sort() | Sorts the list |
| reverse() | Reverses the list |

---

# 4. Set in Kotlin

## What is a Set?

A Set is a collection that stores unique elements.

Important characteristics:

- Does not allow duplicate elements.
- Supports checking whether an element exists.
- Does not provide index-based access.
- `setOf()` preserves iteration order in its standard implementation, but Set should not be treated as an index-based collection.

### Example

```kotlin
val numbers = setOf(10, 20, 30, 20, 10)

println(numbers)
```

Output:

```text
[10, 20, 30]
```

Duplicate values are removed.

### MutableSet

```kotlin
val numbers = mutableSetOf(10, 20, 30)

numbers.add(40)

numbers.add(20)

numbers.remove(10)

println(numbers)
```

Output:

```text
[20, 30, 40]
```

Adding 20 again does not create a duplicate.

### Common Set Operations

```kotlin
val set1 = setOf(1, 2, 3, 4)

val set2 = setOf(3, 4, 5, 6)

// Union
println(set1 union set2)

// Intersection
println(set1 intersect set2)

// Difference
println(set1 subtract set2)
```

Output:

```text
[1, 2, 3, 4, 5, 6]
[3, 4]
[1, 2]
```

### Real-Time Use Cases

- Removing duplicate user IDs.
- Storing unique product categories.
- Checking whether a permission was already requested.
- Maintaining unique transaction identifiers.

---

# 5. Map in Kotlin

## What is a Map?

A Map stores data in key-value pairs.

Each key maps to a value.

Important characteristics:

- Keys must be unique.
- Values can be duplicated.
- Data is accessed using keys.
- Map is useful for fast key-based lookups.

### Example

```kotlin
val users = mapOf(
    1 to "John",
    2 to "David",
    3 to "Kedar"
)

println(users[1])
```

Output:

```text
John
```

### MutableMap

A MutableMap allows adding, updating, and removing key-value pairs.

```kotlin
val users = mutableMapOf(
    1 to "John",
    2 to "David"
)

users[3] = "Kedar"

users[2] = "Alex"

users.remove(1)

println(users)
```

Output:

```text
{2=Alex, 3=Kedar}
```

### Common Map Functions

```kotlin
val users = mapOf(
    1 to "John",
    2 to "David",
    3 to "Kedar"
)

println(users.keys)
println(users.values)
println(users.containsKey(1))
println(users.containsValue("David"))
println(users.getOrDefault(4, "Unknown"))
```

### Iterate Through a Map

```kotlin
val users = mapOf(
    1 to "John",
    2 to "David",
    3 to "Kedar"
)

users.forEach { (id, name) ->
    println("$id : $name")
}
```

Output:

```text
1 : John
2 : David
3 : Kedar
```

### Real-Time Use Cases

- Store user ID and user details.
- Maintain product ID and product information.
- Cache API responses.
- Count occurrences of elements.
- Store configuration values.

---

# 6. List vs Set vs Map

| Feature | List | Set | Map |
|---|---|---|---|
| Stores | Elements | Unique elements | Key-value pairs |
| Duplicates | Allowed | Not allowed | Keys must be unique |
| Access | Index | Element lookup | Key |
| Order | Maintains order | Depends on implementation | Depends on implementation |
| Example | User list | Unique IDs | User ID to User |

### When Should We Use Each?

- List: When order and duplicates matter.
- Set: When uniqueness matters.
- Map: When key-value lookup is required.

---

# 7. Important Higher-Order Collection Functions

Kotlin provides many built-in functions to process collections.

These are frequently asked in Android interviews.

## 7.1 map()

Transforms every element and returns a new list.

```kotlin
val numbers = listOf(1, 2, 3, 4)

val result = numbers.map {
    it * 2
}

println(result)
```

Output:

```text
[2, 4, 6, 8]
```

## 7.2 filter()

Returns elements that satisfy a condition.

```kotlin
val numbers = listOf(1, 2, 3, 4, 5, 6)

val result = numbers.filter {
    it % 2 == 0
}

println(result)
```

Output:

```text
[2, 4, 6]
```

## 7.3 filterNot()

Returns elements that do not satisfy a condition.

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val result = numbers.filterNot {
    it % 2 == 0
}

println(result)
```

Output:

```text
[1, 3, 5]
```

## 7.4 forEach()

Executes an operation for every element.

```kotlin
val names = listOf("John", "David", "Kedar")

names.forEach {
    println(it)
}
```

## 7.5 find()

Returns the first matching element or null.

```kotlin
val numbers = listOf(10, 20, 30, 40)

val result = numbers.find {
    it > 20
}

println(result)
```

Output:

```text
30
```

## 7.6 firstOrNull()

Returns the first element or null if no matching element exists.

```kotlin
val numbers = listOf(10, 20, 30)

println(numbers.firstOrNull { it > 50 })
```

Output:

```text
null
```

##