# Kotlin Interview Preparation – lateinit, lazy, open, public and Companion Objects

# 1. lateinit in Kotlin

## 1.1 What is lateinit?

`lateinit` is a Kotlin keyword that allows us to declare a non-null property without initializing it immediately.

We can initialize the property later, before accessing it.

Normally, Kotlin requires non-null properties to be initialized when they are declared or in the constructor.

`lateinit` helps when initialization happens later in the application lifecycle.

### Example without lateinit

```kotlin
class User {

    var name: String = ""
}
```

Here, we initialize the String with an empty value even though we may not have the actual value yet.

### Example with lateinit

```kotlin
class User {

    lateinit var name: String

    fun setUserName() {
        name = "Kedar"
    }

    fun printName() {
        println(name)
    }
}
```

Usage:

```kotlin
val user = User()

user.setUserName()
user.printName()
```

**Output:**

```text
Kedar
```

## 1.2 Important Rules of lateinit

1. It can only be used with `var`.
2. It cannot be used with primitive types such as `Int`, `Boolean`, or `Double`.
3. It cannot be used with nullable types.
4. It cannot be used with properties having custom getters or setters.
5. It cannot be used for properties declared in the primary constructor.
6. The property must be initialized before accessing it.

### Invalid Examples

```kotlin
// Invalid: lateinit cannot be used with val
lateinit val name: String

// Invalid: nullable type
lateinit var name: String?

// Invalid: primitive type
lateinit var age: Int
```

### What happens if we access lateinit before initialization?

```kotlin
class User {

    lateinit var name: String

    fun printName() {
        println(name)
    }
}

fun main() {
    val user = User()
    user.printName()
}
```

This throws:

```text
UninitializedPropertyAccessException
```

## 1.3 How to Check Whether lateinit Is Initialized?

Kotlin provides `::property.isInitialized`.

```kotlin
class User {

    lateinit var name: String

    fun printName() {

        if (::name.isInitialized) {
            println(name)
        } else {
            println("Name is not initialized")
        }
    }
}
```

Usage:

```kotlin
val user = User()
user.printName()

user.name = "Kedar"
user.printName()
```

Output:

```text
Name is not initialized
Kedar
```

`::name.isInitialized` can be used only in supported contexts where the backing field is accessible, such as the declaring class or an appropriate outer class.

## 1.4 lateinit in Android Development

A common example is initializing a ViewBinding property in an Activity.

```kotlin
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        binding.textView.text = "Welcome to Android"
    }
}
```

Why use lateinit?

- The binding cannot be initialized until Activity creation.
- We avoid using a nullable property.
- We can access the binding directly after initialization.

**Important:** `lateinit` does not automatically manage lifecycle cleanup. In a Fragment, clear the binding reference in `onDestroyView()` to avoid retaining the destroyed view.

---

# 2. lazy in Kotlin

## 2.1 What is lazy?

`lazy` is a Kotlin property delegate used to initialize a property only when it is accessed for the first time.

This is called lazy initialization.

The value is calculated once and then cached for subsequent accesses.

### Example

```kotlin
val name: String by lazy {
    println("Initializing name")
    "Kotlin"
}

fun main() {

    println("Program started")

    println(name)

    println(name)
}
```

**Output:**

```text
Program started
Initializing name
Kotlin
Kotlin
```

Notice:

1. Declaring `name` does not execute the initialization block.
2. The first access executes the block.
3. The result is stored.
4. The second access returns the stored value without executing the block again.

## 2.2 How lazy Works

```text
Declare Property
       |
       v
Initialization Deferred
       |
       v
First Access
       |
       v
Execute Initialization Block
       |
       v
Store Result
       |
       v
Return Cached Value
       |
       v
Next Access
       |
       v
Return Stored Result
```

## 2.3 Important Rules of lazy

1. `lazy` is used with a property delegate.
2. It works with both `val` and `var` properties, although the delegated property must be initialized through the lazy delegate.
3. The initialization block runs on the first access.
4. The initialized value is cached.
5. If the initialization block throws an exception, initialization is retried on the next access.
6. By default, lazy initialization uses synchronized thread safety.

### Example with val

```kotlin
val userName: String by lazy {
    "Kedar"
}
```

### Example with var

```kotlin
var userName: String by lazy {
    "Kedar"
}
```

The initial value is created lazily. Since the delegated property is mutable, it can be reassigned later.

## 2.4 Lazy Thread Safety Modes

Kotlin provides three lazy initialization modes.

### 1. SYNCHRONIZED

```kotlin
val database by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    createDatabase()
}
```

- Default mode.
- Ensures initialization is synchronized.
- Only one thread initializes the value.

### 2. PUBLICATION

```kotlin
val database by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createDatabase()
}
```

- Multiple threads may execute the initialization block concurrently.
- One successfully initialized value is published.
- The initialization block should be safe to execute more than once.

### 3. NONE

```kotlin
val database by lazy(LazyThreadSafetyMode.NONE) {
    createDatabase()
}
```

- No synchronization.
- Not thread-safe.
- Use only when access is guaranteed to happen from a single thread.

## 2.5 lazy in Android Development

Example: Creating an adapter only when needed.

```kotlin
class MainActivity : AppCompatActivity() {

    private val adapter: UserAdapter by lazy {
        UserAdapter()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Adapter is initialized here for the first time
        recyclerView.adapter = adapter
    }
}
```

Another example: Creating an expensive object only when required.

```kotlin
class UserRepository {

    private val jsonParser by lazy {
        Gson()
    }

    fun parseUser(json: String): User {
        return jsonParser.fromJson(json, User::class.java)
    }
}
```

**Important:** Use `lazy` carefully for Android UI objects. A lazy property can retain an Activity, Fragment, or View longer than intended if its lifecycle is not managed properly.

---

# 3. lateinit vs lazy

This is a very common Kotlin interview question.

| Feature | lateinit | lazy |
|---|---|---|
| Initialization | Manually later | Automatically on first access |
| Keyword | `lateinit var` | `by lazy {}` |
| Supports val | No | Yes |
| Supports var | Yes | Yes |
| Nullable property | Not allowed | Can produce nullable value |
| Primitive types | Not supported | Supported |
| Initialization block | No | Yes |
| Thread safety | No automatic synchronization | Synchronized by default |
| Access before initialization | Throws `UninitializedPropertyAccessException` | Executes initialization block |
| Common use | ViewBinding, dependency injection | Expensive objects, deferred initialization |

### Example: lateinit

```kotlin
lateinit var name: String

fun initialize() {
    name = "Kedar"
}
```

We decide when to initialize it.

### Example: lazy

```kotlin
val name: String by lazy {
    "Kedar"
}
```

Kotlin initializes it automatically on the first access.

### When Should You Use Which?

Use `lateinit` when:
- You need to initialize a property later.
- You know exactly when initialization will happen.
- You need a mutable non-null property.

Use `lazy` when:
- Initialization is expensive.
- The property may not be needed immediately.
- You want initialization to happen automatically on first access.
- You want the initialized value to be cached.

**Memory trick:**

```text
lateinit -> I will initialize it later.

lazy     -> Initialize it when I first need it.
```

---

# 4. open and public in Kotlin

## 4.1 What is open?

In Kotlin, classes and their members are `final` by default.

This means they cannot be inherited or overridden unless explicitly marked with `open`.

The `open` keyword allows inheritance or overriding.

### Example without open

```kotlin
class Animal {
    fun sound() {
        println("Animal sound")
    }
}

// Compilation error:
// class Dog : Animal()
```

Why?

Because `Animal` is final by default.

### Example with open

```kotlin
open class Animal {

    open fun sound() {
        println("Animal sound")
    }
}

class Dog : Animal() {

    override fun sound() {
        println("Dog barks")
    }
}
```

Usage:

```kotlin
val dog = Dog()
dog.sound()
```

Output:

```text
Dog barks
```

Here:
- `open class Animal` allows inheritance.
- `open fun sound()` allows overriding.
- `override` provides the new implementation.

### Important: Class and Function Must Be Open

```kotlin
open class Animal {

    fun eat() {
        println("Eating")
    }
}
```

The class can be inherited, but `eat()` cannot be overridden because it is not open.

```kotlin
class Dog : Animal() {

    // Compilation error:
    // override fun eat() {}
}
```

## 4.2 What is public?

`public` is a visibility modifier.

It controls where a class, function, property, or other declaration can be accessed.

In Kotlin, `public` is the default visibility modifier.

### Example

```kotlin
public class User {

    public val name = "Kedar"

    public fun printName() {
        println(name)
    }
}
```

The `public` class and its public members are accessible from other modules when their containing declarations are accessible.

The following is equivalent:

```kotlin
class User {

    val name = "Kedar"

    fun printName() {
        println(name)
    }
}
```

Because `public` is the default.

## 4.3 open vs public

These keywords have completely different purposes.

| Feature | open | public |
|---|---|---|
| Purpose | Allows inheritance or overriding | Controls visibility |
| Category | Inheritance modifier | Visibility modifier |
| Default behavior | Classes and members are final | Declarations are public by default |
| Allows access from other modules | Not by itself | Yes, subject to containing visibility |
| Allows inheritance | Yes, for an open class | No, not by itself |
| Allows overriding | Yes, for an open member | No, not by itself |

### Example: open + public

```kotlin
public open class Animal {

    public open fun sound() {
        println("Animal sound")
    }
}
```

Here:
- `public` makes the declaration accessible.
- `open` allows the class to be inherited and the function to be overridden.

### Example: public but not open

```kotlin
public class Animal {

    public fun sound() {
        println("Animal sound")
    }
}
```

This class and method are publicly accessible but cannot be inherited or overridden.

**Important interview point:** `public` does not mean `open`.

## 4.4 Kotlin Visibility Modifiers

Kotlin provides four main visibility modifiers.

| Modifier | Accessibility |
|---|---|
| public | Accessible wherever the declaration is visible |
| private | Accessible within the containing declaration; for top-level declarations, within the file |
| protected | Accessible in the declaring class and its subclasses |
| internal | Accessible within the same module |

### Example

```kotlin
open class Employee {

    public val name = "Kedar"

    private val salary = 100000

    protected val department = "IT"

    internal val company = "ABC"
}
```

### Important Notes

- Top-level declarations cannot use `protected`.
- A public API should not expose a less-visible type in a way that violates Kotlin visibility rules.
- `internal` means module-level visibility, not package-level visibility.
- `protected` members are accessible in subclasses, not arbitrary classes in the same package.

## 4.5 When to Use open?

Use `open` when:
- You want a class to be extended.
- You want a method to be overridden.
- You are designing an extensible base class.
- You need runtime polymorphism through inheritance.

Use `public` when:
- You want a declaration to be accessible outside its containing scope.
- You are exposing an API or reusable class.
- You want other modules to access a declaration.

---

# 5. Companion Objects in Kotlin

## 5.1 What is a Companion Object?

Kotlin does not have the `static` keyword like Java.

Instead, Kotlin provides companion objects to define members associated with a class rather than with individual instances.

A companion object belongs to the class and can be accessed using the class name.

### Example

```kotlin
class User {

    companion object {
        val companyName = "OpenAI"

        fun printCompanyName() {
            println(companyName)
        }
    }
}
```

Usage:

```kotlin
fun main() {

    println(User.companyName)

    User.printCompanyName()
}
```

Output:

```text
OpenAI
OpenAI
```

Notice:
- We do not need to create a User object.
- We can access companion object members using the class name.
- The companion object is associated with the class.

## 5.2 Companion Object vs Normal Object

### Normal Class Member

```kotlin
class User {

    val name = "Kedar"

    fun printName() {
        println(name)
    }
}
```

Usage:

```kotlin
val user = User()
user.printName()
```

We need an object instance.

### Companion Object Member

```kotlin
class User {

    companion object {

        val companyName = "OpenAI"

        fun printCompanyName() {
            println(companyName)
        }
    }
}
```

Usage:

```kotlin
User.printCompanyName()
```

No instance is required.

## 5.3 Companion Object with Constructor

A companion object can have a name.

```kotlin
class User {

    companion object Factory {

        fun createUser(): User {
            return User()
        }
    }
}
```

Usage:

```kotlin
val user = User.createUser()
```

The name `Factory` is optional.

## 5.4 Companion Object with Properties and Functions

```kotlin
class Calculator {

    companion object {

        const val PI = 3.14159

        fun add(a: Int, b: Int): Int {
            return a + b
        }

        fun multiply(a: Int, b: Int): Int {
            return a * b
        }
    }
}
```

Usage:

```kotlin
println(Calculator.PI)

println(Calculator.add(10, 20))

println(Calculator.multiply(5, 4))
```

Output:

```text
3.14159
30
20
```

## 5.5 Companion Object in Android Development

Companion objects are commonly used for constants, factory methods, and helper functions.

### Example 1: Intent Constants

```kotlin
class ProfileActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }
}
```

Usage:

```kotlin
val intent = Intent(this, ProfileActivity::class.java).apply {
    putExtra(ProfileActivity.EXTRA_USER_ID, 101)
}

startActivity(intent)
```

This avoids repeating hardcoded strings.

### Example 2: Factory Method

```kotlin
data class User(
    val id: Int,
    val name: String
) {

    companion object {

        fun createDefaultUser(): User {
            return User(
                id = 0,
                name = "Guest"
            )
        }
    }
}
```

Usage:

```kotlin
val user = User.createDefaultUser()
```

### Example 3: Constants

```kotlin
class ApiConfig {

    companion object {
        const val BASE_URL = "https://api.example.com/"
        const val TIMEOUT = 30
    }
}
```

## 5.6 Companion Object vs Java Static

In Java:

```java
public class User {

    public static String companyName = "OpenAI";

    public static void printCompanyName() {
        System.out.println(companyName);
    }
}
```

In Kotlin:

```kotlin
class User {

    companion object {

        const val COMPANY_NAME = "OpenAI"

        fun printCompanyName() {
            println(COMPANY_NAME)
        }
    }
}
```

### Important Difference

A companion object is an actual object associated with the class. It is not exactly the same as Java static members.

For Java interoperability, Kotlin provides `@JvmStatic` and `@JvmField` in appropriate cases.

### Using @JvmStatic

```kotlin
class User {

    companion object {

        @JvmStatic
        fun printName() {
            println("Kedar")
        }
    }
}
```

This generates a Java static method that can be called as:

```java
User.printName();
```

Without `@JvmStatic`, Java typically accesses the function through the generated `Companion` object:

```java
User.Companion.printName();
```

### Using @JvmField

```kotlin
class User {

    companion object {

        @JvmField
        val companyName = "OpenAI"
    }
}
```

This exposes the property as a Java field.

## 5.7 Companion Object vs Object Declaration

Kotlin has two related concepts.

### Object Declaration

Used to create a singleton object.

```kotlin
object DatabaseManager {

    fun connect() {
        println("Database connected")
    }
}
```

Usage:

```kotlin
DatabaseManager.connect()
```

There is one singleton object.

### Companion Object

Used to define members associated with a class.

```kotlin
class User {

    companion object {
        fun create() = User()
    }
}
```

Usage:

```kotlin
val user = User.create()
```

### Comparison

| Feature | Object Declaration | Companion Object |
|---|---|---|
| Purpose | Create a singleton | Define class-associated members |
| Associated with a class | No, declared independently | Yes |
| Access | Object name | Class name |
| Instances | One singleton instance | One companion object instance per class |
| Common use | Managers, utilities, shared services | Constants, factories, class-level functions |

**Important:** A companion object is also a singleton object, but it is associated with a containing class.

---

# 6. lateinit vs lazy vs Companion Object

These concepts serve different purposes.

| Concept | Purpose | Example |
|---|---|---|
| lateinit | Initialize a non-null property later | ViewBinding |
| lazy | Initialize a property on first access | Expensive object |
| Companion Object | Define class-associated members | Constants and factory methods |

### Example Together

```kotlin
class UserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserBinding

    private val adapter by lazy {
        UserAdapter()
    }

    companion object {
        const val EXTRA_USER_ID = "user_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityUserBinding.inflate(layoutInflater)

        setContentView(binding.root)

        binding.recyclerView.adapter = adapter
    }
}
```

In this example:

- `lateinit` initializes ViewBinding during Activity creation.
- `lazy` creates the adapter when first accessed.
- `companion object` holds a constant associated with the Activity class.

---

# 7. Common Interview Questions and Answers

## Q1. What is the difference between lateinit and lazy?

`lateinit` allows manual initialization of a non-null mutable property later. `lazy` automatically initializes a property when it is first accessed and caches the result.

## Q2. Can lateinit be used with val?

No. `lateinit` can only be used with `var`.

## Q3. Can lateinit be used with Int?

No. It cannot be used with primitive types such as Int, Boolean, or Double.

## Q4. What happens if we access lateinit before initialization?

It throws `UninitializedPropertyAccessException`.

## Q5. Is lazy thread-safe?

By default, yes. It uses synchronized initialization. Other modes are `PUBLICATION` and `NONE`.

## Q6. Does lazy initialize immediately?

No. Initialization happens on the first access.

## Q7. What is the difference between open and public?

`open` allows inheritance or overriding. `public` controls visibility. A public class is not automatically inheritable.

## Q8. Are Kotlin classes open by default?

No. Kotlin classes are final by default.

## Q9. What are Kotlin visibility modifiers?

`public`, `private`, `protected`, and `internal`.

## Q10. What is a companion object?

A companion object is a singleton object associated with a class. It provides members that can be accessed using the class name without creating an instance.

## Q11. Does Kotlin have static members?

Kotlin does not have the Java `static` keyword for class members. Companion objects and top-level declarations are common alternatives.

## Q12. Can a class have multiple companion objects?

No. A class can have only one companion object.

## Q13. Can a companion object implement an interface?

Yes.

```kotlin
interface Factory {
    fun create(): User
}

class User {

    companion object : Factory {

        override fun create(): User {
            return User()
        }
    }
}
```

## Q14. What is the difference between object and companion object?

An object declaration creates an independent singleton. A companion object creates a singleton associated with a containing class.

## Q15. What is @JvmStatic?

`@JvmStatic` generates an additional Java static method or field accessor for eligible companion object or object members, making Java interoperability easier.

---

# 8. Quick Revision Cheat Sheet

| Topic | Remember |
|---|---|
| lateinit | Initialize manually later |
| lazy | Initialize on first access |
| lateinit supports | `var`, non-null reference types |
| lazy supports | `val` and `var` delegated properties |
| lazy default mode | SYNCHRONIZED |
| open | Allows inheritance or overriding |
| public | Accessible wherever visible |
| Kotlin class default | final |
| Kotlin visibility default | public |
| Companion Object | Class-associated singleton |
| Object Declaration | Independent singleton |
| @JvmStatic | Java-friendly static access |

### Final Memory Trick

```text
lateinit
    -> I will initialize it later.

lazy
    -> Initialize only when I need it.

open
    -> Allow inheritance or overriding.

public
    -> Allow access wherever visible.

companion object
    -> Members associated with the class.
```

---

# 9. Practice Questions

1. Create an Activity using `lateinit` for ViewBinding.
2. Explain what happens when a lateinit property is accessed before initialization.
3. Create a property using `lazy` and print when it is initialized.
4. Explain the difference between SYNCHRONIZED, PUBLICATION, and NONE.
5. Why are Kotlin classes final by default?
6. Can a public class be inherited?
7. What is the difference between open class and abstract class?
8. Create a companion object containing constants and a factory method.
9. What is the difference between object declaration and companion object?
10. Explain the purpose of `@JvmStatic`.

---

# 10. Suggested GitHub Folder Structure

```text
android-kotlin-interview-preparation/
│
└── kotlin/
    │
    ├── Lateinit/
    │   └── README.md
    │
    ├── Lazy/
    │   └── README.md
    │
    ├── Open-vs-Public/
    │   └── README.md
    │
    └── Companion-Objects/
        └── README.md
```

**Interview tip:** Be prepared to explain `lateinit` vs `lazy` with Android ViewBinding examples, why Kotlin classes are final by default, and how companion objects differ from Java static members.