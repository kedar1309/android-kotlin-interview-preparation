# Kotlin Extension Functions

<img src="images/Extension.png"
alt="Android Kotlin Flow Guide"
width="900"/>

## 1. What is an Extension Function?

An **Extension Function** in Kotlin allows us to add new functionality to an existing class without modifying its original source code or creating a subclass.

In simple words:

We can write a new function for an existing class and call it as if it were part of that class.

For example, we can create an extension function for the `String` class.

```kotlin
fun String.greet(): String {
    return "Hello, $this"
}

fun main() {
    val name = "Kedar"

    println(name.greet())
}
```

Output:

```text
Hello, Kedar
```

Here:
- `String` is the receiver type.
- `greet()` is the extension function.
- `this` refers to the receiver object (`name`).

We added a new function to String without modifying Kotlin's String class.

---

## 2. Extension Function Syntax

```kotlin
fun ReceiverType.functionName(parameters): ReturnType {
    // Function implementation
}
```

Example:

```kotlin
fun Int.isEven(): Boolean {
    return this % 2 == 0
}

fun main() {
    println(10.isEven()) // true
    println(7.isEven())  // false
}
```

Explanation:

| Part | Meaning |
|---|---|
| `fun` | Declares a function |
| `Int` | Receiver type |
| `isEven()` | Extension function name |
| `this` | Current receiver object |
| `Boolean` | Return type |

---

## 3. Why Do We Need Extension Functions?

Imagine we frequently need to check whether a String is empty or blank.

Without an extension function:

```kotlin
fun validateName(name: String): Boolean {
    return name.isNotBlank()
}

fun main() {
    val name = "Kedar"

    println(validateName(name))
}
```

With an extension function:

```kotlin
fun String.isValidName(): Boolean {
    return this.isNotBlank()
}

fun main() {
    val name = "Kedar"

    println(name.isValidName())
}
```

The extension function makes the code easier to read and reuse.

### Benefits

- Improves code readability.
- Encourages code reusability.
- Avoids creating utility classes for every helper function.
- Helps organize commonly used functionality.
- Allows us to add helper behavior to existing types.

---

## 4. Extension Functions with Different Data Types

### Example 1: String Extension

```kotlin
fun String.removeSpaces(): String {
    return this.replace(" ", "")
}

fun main() {
    val message = "Hello Android Developer"

    println(message.removeSpaces())
}
```

Output:

```text
HelloAndroidDeveloper
```

### Example 2: Int Extension

```kotlin
fun Int.square(): Int {
    return this * this
}

fun main() {
    println(5.square())
}
```

Output:

```text
25
```

### Example 3: List Extension

```kotlin
fun List<Int>.findEvenNumbers(): List<Int> {
    return this.filter { it % 2 == 0 }
}

fun main() {
    val numbers = listOf(1, 2, 3, 4, 5, 6)

    println(numbers.findEvenNumbers())
}
```

Output:

```text
[2, 4, 6]
```

---

## 5. Extension Functions in Android Development

Extension functions are commonly used in Android projects to keep code clean and reusable.

### Example 1: Context Extension

We frequently need to display Toast messages in Android.

Without extension function:

```kotlin
Toast.makeText(
    context,
    "Login Successful",
    Toast.LENGTH_SHORT
).show()
```

With extension function:

```kotlin
fun Context.showToast(message: String) {
    Toast.makeText(
        this,
        message,
        Toast.LENGTH_SHORT
    ).show()
}
```

Usage:

```kotlin
context.showToast("Login Successful")
```

### Example 2: View Extension

We can create an extension function to show or hide a View.

```kotlin
fun View.visible() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}
```

Usage:

```kotlin
binding.progressBar.visible()

binding.progressBar.gone()
```

### Example 3: Activity Extension

```kotlin
fun Activity.hideKeyboard() {
    val inputMethodManager =
        getSystemService(Context.INPUT_METHOD_SERVICE)
                as InputMethodManager

    inputMethodManager.hideSoftInputFromWindow(
        window.decorView.windowToken,
        0
    )
}
```

Usage:

```kotlin
hideKeyboard()
```

### Example 4: RecyclerView Extension

We can create an extension function to simplify RecyclerView setup.

```kotlin
fun RecyclerView.setupVerticalLayoutManager(
    context: Context
) {
    layoutManager = LinearLayoutManager(context)
}
```

Usage:

```kotlin
binding.recyclerView.setupVerticalLayoutManager(this)
```

---

## 6. Extension Functions with Nullable Types

Kotlin also allows extension functions on nullable receiver types.

Example:

```kotlin
fun String?.orDefault(): String {
    return this ?: "Unknown"
}

fun main() {
    val name: String? = null

    println(name.orDefault())
}
```

Output:

```text
Unknown
```

Another example:

```kotlin
fun String?.isNullOrEmptyText(): Boolean {
    return this.isNullOrEmpty()
}
```

Usage:

```kotlin
val name: String? = null

println(name.isNullOrEmptyText()) // true
```

**Important:** The receiver can be null, so handle it safely inside the extension function.

---

## 7. Are Extension Functions Actually Added to the Class?

No.

This is one of the most important Kotlin interview concepts.

Extension functions do not actually modify the original class.

They are resolved statically based on the declared receiver type.

Example:

```kotlin
open class Animal

class Dog : Animal()

fun Animal.sound() {
    println("Animal sound")
}

fun Dog.sound() {
    println("Dog sound")
}

fun main() {
    val animal: Animal = Dog()

    animal.sound()
}
```

Output:

```text
Animal sound
```

**Why?**

Although the actual object is Dog, the declared receiver type is Animal.

Extension functions are resolved using the declared type, not the runtime object type.

This is called **static dispatch**.

---

## 8. Extension Functions vs Member Functions

| Extension Function | Member Function |
|---|---|
| Defined outside the class | Defined inside the class |
| Does not modify the original class | Belongs to the class |
| Statically resolved | Can be dynamically dispatched when overridden |
| Cannot directly access private members | Can access class members according to visibility rules |
| Useful for adding helper functionality | Useful for core class behavior |

### Important: Member Function Takes Priority

If a class has a member function with the same name and applicable signature as an extension function, the member function takes priority.

Example:

```kotlin
class User {

    fun greet() {
        println("Member function")
    }
}

fun User.greet() {
    println("Extension function")
}

fun main() {
    val user = User()

    user.greet()
}
```

Output:

```text
Member function
```

---

## 9. Extension Functions and Scope

Extension functions can be defined:
- At the top level of a Kotlin file.
- Inside another class.
- Inside an object or companion object.

Example:

```kotlin
package com.example.utils

fun String.capitalizeFirstLetter(): String {
    return replaceFirstChar {
        it.uppercase()
    }
}
```

To use it from another file, import the extension:

```kotlin
import com.example.utils.capitalizeFirstLetter

val name = "android"

println(name.capitalizeFirstLetter())
```

Output:

```text
Android
```

---

## 10. Extension Functions vs Utility Classes

Without extension functions:

```kotlin
object StringUtils {

    fun isValidEmail(email: String): Boolean {
        return email.contains("@")
    }
}
```

Usage:

```kotlin
StringUtils.isValidEmail("test@gmail.com")
```

With extension functions:

```kotlin
fun String.isValidEmail(): Boolean {
    return contains("@")
}
```

Usage:

```kotlin
"test@gmail.com".isValidEmail()
```

Extension functions can provide a more natural calling style.

**Note:** The extension function above is only a basic example, not a complete email validation implementation.

---

## 11. Limitations of Extension Functions

1. They cannot add new properties with backing fields to existing classes.
2. They cannot directly access private or protected members of the receiver class.
3. They do not actually modify the original class.
4. They are resolved statically.
5. Too many extensions can make a project difficult to navigate.
6. Extensions should not replace proper class design or business logic.

---

## 12. Important Interview Questions

### Q1. What is an extension function in Kotlin?

An extension function allows us to add functionality to an existing class without modifying its source code or inheriting from it.

### Q2. Does an extension function modify the original class?

No. It provides additional functionality through Kotlin's extension mechanism but does not modify the original class.

### Q3. What is `this` inside an extension function?

`this` refers to the receiver object on which the extension function is called.

### Q4. Can we create extension functions for nullable types?

Yes. We can define an extension function using a nullable receiver type.

Example:

```kotlin
fun String?.getLength(): Int {
    return this?.length ?: 0
}
```

### Q5. Can an extension function access private properties of a class?

No. It cannot directly access private or protected members of the receiver class.

### Q6. What is static dispatch in extension functions?

Extension functions are resolved using the declared receiver type at compile time, not the actual runtime object type.

### Q7. What happens if a member function and extension function have the same signature?

The member function takes priority over the extension function.

### Q8. Can we override an extension function?

No. Extension functions are not virtual members of the receiver class, so they cannot be overridden in the usual inheritance sense.

### Q9. Can we create extension functions for third-party libraries?

Yes. For example, we can create extension functions for Android SDK classes, Retrofit-related types, or other library classes without changing their source code.

### Q10. What is the difference between extension function and higher-order function?

- Extension function adds a callable function to an existing receiver type.
- Higher-order function accepts another function as a parameter or returns a function.

---

## 13. Practical Interview Coding Questions

### Question 1: Reverse a String Using an Extension Function

```kotlin
fun String.reverseText(): String {
    return this.reversed()
}

fun main() {
    println("Android".reverseText())
}
```

Output:

```text
diordnA
```

### Question 2: Check Whether a Number Is Positive

```kotlin
fun Int.isPositive(): Boolean {
    return this > 0
}

fun main() {
    println(10.isPositive())  // true
    println((-5).isPositive()) // false
}
```

### Question 3: Find the Second Largest Number in a List

```kotlin
fun List<Int>.secondLargest(): Int? {
    return this.distinct()
        .sortedDescending()
        .getOrNull(1)
}

fun main() {
    val numbers = listOf(10, 20, 30, 40, 40)

    println(numbers.secondLargest())
}
```

Output:

```text
30
```

Time complexity: O(n log n), due to sorting.

---

## 14. Quick Revision

| Concept | Remember |
|---|---|
| Extension Function | Adds functionality to an existing type |
| Receiver Type | Type being extended |
| `this` | Current receiver object |
| Nullable Extension | Supports nullable receivers |
| Static Dispatch | Resolved using declared receiver type |
| Member Priority | Member function wins over extension |
| Private Members | Cannot be accessed directly |
| Android Use Cases | Context, View, Activity, RecyclerView |

## 15. Final Takeaway

**Extension Function = Existing Class + Additional Functionality**

In Android development, extension functions help create reusable and readable code.

Common examples include:

- `Context.showToast()`
- `View.visible()`
- `View.gone()`
- `Activity.hideKeyboard()`
- `String.isValidEmail()`

**Interview Tip:** Focus on static dispatch, nullable receivers, member function priority, and the fact that extension functions cannot access private members directly.