
# JUnit – Unit Testing for Java and Kotlin

<img src="images/JUnit.png"
alt="JUnit - Unit Testing for Java and Kotlin | A Simple Guide for Android Developers"
width="900"/>

## 1. What is JUnit?

JUnit is a popular unit testing framework for Java and Kotlin.

It helps developers test small, isolated pieces of code such as:
- Functions
- Methods
- Classes
- Business logic

The main objective is to verify that the code behaves as expected.

### Why do we need unit testing?

Without unit testing:
- Bugs may be discovered late.
- Changes can break existing functionality.
- Developers depend heavily on manual testing.
- Refactoring becomes risky.

With JUnit:
- Bugs are caught early.
- Code quality improves.
- Refactoring becomes safer.
- Tests can run automatically during CI/CD.

### Simple example

Production code:

```kotlin
class Calculator {

    fun add(a: Int, b: Int): Int {
        return a + b
    }
}
```

Unit test:

```kotlin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CalculatorTest {

    private val calculator = Calculator()

    @Test
    fun `add should return sum of two numbers`() {
        val result = calculator.add(2, 3)

        assertEquals(5, result)
    }
}
```

Expected result:

```text
Test passed
Expected: 5
Actual: 5
```

---

## 2. JUnit Versions

There are two commonly encountered JUnit versions.

| Feature | JUnit 4 | JUnit 5 |
|---|---|---|
| Architecture | Single framework | Platform, Jupiter and Vintage |
| Test annotation | @Test | @Test |
| Before each | @Before | @BeforeEach |
| After each | @After | @AfterEach |
| Before all | @BeforeClass | @BeforeAll |
| After all | @AfterClass | @AfterAll |
| Assertions | Assert | Assertions |
| Extension model | Rules and Runners | Extensions |

### JUnit 4

Commonly used in existing Android projects.

```kotlin
import org.junit.Test
import org.junit.Assert.assertEquals

class CalculatorTest {

    @Test
    fun addTest() {
        assertEquals(5, Calculator().add(2, 3))
    }
}
```

### JUnit 5

Provides a modern testing architecture with improved extensions, parameterized tests, and lifecycle management.

```kotlin
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class CalculatorTest {

    @Test
    fun addTest() {
        assertEquals(5, Calculator().add(2, 3))
    }
}
```

**Android note:** JUnit 4 is commonly used for Android local unit tests. JUnit 5 can be used with appropriate Gradle and Android test-runner configuration. Check your project's test setup before choosing imports.

---

## 3. Important JUnit Annotations

### @Test

Marks a method as a test case.

```kotlin
@Test
fun additionTest() {
    assertEquals(10, 5 + 5)
}
```

### @BeforeEach

Runs before every test method.

Useful for initializing test objects.

```kotlin
@BeforeEach
fun setup() {
    calculator = Calculator()
}
```

JUnit 4 equivalent: `@Before`.

### @AfterEach

Runs after every test method.

Useful for cleanup.

```kotlin
@AfterEach
fun cleanup() {
    // Release test resources
}
```

JUnit 4 equivalent: `@After`.

### @BeforeAll

Runs once before all test methods in a test class.

In JUnit 5, it is normally used with a static method. Kotlin can use a companion object with `@JvmStatic`, or configure the test instance lifecycle as `PER_CLASS`.

```kotlin
companion object {

    @BeforeAll
    @JvmStatic
    fun setupAll() {
        // One-time setup
    }
}
```

JUnit 4 equivalent: `@BeforeClass`.

### @AfterAll

Runs once after all test methods.

```kotlin
companion object {

    @AfterAll
    @JvmStatic
    fun cleanupAll() {
        // One-time cleanup
    }
}
```

JUnit 4 equivalent: `@AfterClass`.

---

## 4. JUnit Test Lifecycle

JUnit executes test lifecycle callbacks around test methods.

```text
          Test Class Starts
                 |
                 v
              @BeforeAll
                 |
                 v
       -----------------------
       |                     |
       v                     |
    @BeforeEach              |
       |                     |
       v                     |
    @Test Method             |
       |                     |
       v                     |
    @AfterEach               |
       |                     |
       +---------------------+
                 |
                 v
              @AfterAll
                 |
                 v
           Test Class Ends
```

Important:
- `@BeforeAll` executes once per test class.
- `@BeforeEach` executes before every test.
- `@Test` contains the actual test logic.
- `@AfterEach` executes after every test.
- `@AfterAll` executes once after all tests.

---

## 5. Assertions in JUnit

Assertions verify expected results against actual results.

### assertEquals()

Checks whether two values are equal.

```kotlin
assertEquals(10, calculator.add(5, 5))
```

### assertNotEquals()

Checks whether two values are different.

```kotlin
assertNotEquals(20, calculator.add(5, 5))
```

### assertTrue()

Checks whether a condition is true.

```kotlin
assertTrue(10 > 5)
```

### assertFalse()

Checks whether a condition is false.

```kotlin
assertFalse(5 > 10)
```

### assertNull()

Checks whether an object is null.

```kotlin
assertNull(null)
```

### assertNotNull()

Checks whether an object is not null.

```kotlin
assertNotNull(Calculator())
```

### assertThrows()

Checks whether the expected exception is thrown.

```kotlin
@Test
fun divisionByZeroShouldThrowException() {

    assertThrows<ArithmeticException> {
        10 / 0
    }
}
```

---

## 6. AAA Pattern – Arrange, Act, Assert

A good unit test should be easy to understand.

Use the AAA pattern.

### Arrange

Prepare the required objects and inputs.

### Act

Execute the method being tested.

### Assert

Verify the expected output.

Example:

```kotlin
@Test
fun `add should return correct result`() {

    // Arrange
    val calculator = Calculator()

    // Act
    val result = calculator.add(10, 20)

    // Assert
    assertEquals(30, result)
}
```

This pattern keeps tests readable and maintainable.

---

## 7. Testing ViewModel in Android

JUnit is commonly used to test Android ViewModels.

Consider this ViewModel:

```kotlin
class CounterViewModel : ViewModel() {

    private val _count = MutableStateFlow(0)

    val count: StateFlow<Int> = _count

    fun increment() {
        _count.value++
    }
}
```

Test:

```kotlin
import org.junit.Assert.assertEquals
import org.junit.Test

class CounterViewModelTest {

    @Test
    fun `increment should increase count`() {

        // Arrange
        val viewModel = CounterViewModel()

        // Act
        viewModel.increment()

        // Assert
        assertEquals(1, viewModel.count.value)
    }
}
```

For ViewModels using coroutines, use coroutine test utilities and control the test dispatcher where necessary.

For Flow emissions, Turbine is a useful testing library.

---

## 8. JUnit in Android Projects

Android has two major categories of tests.

### Local Unit Tests

Location:

```text
app/src/test/
```

Characteristics:
- Run on the local JVM.
- Fast execution.
- Suitable for business logic.
- Suitable for ViewModels and use cases.
- Usually use JUnit and mocking libraries.

Examples:
- Calculator tests.
- Repository logic tests.
- ViewModel tests.
- Validation tests.

### Instrumented Tests

Location:

```text
app/src/androidTest/
```

Characteristics:
- Run on an Android device or emulator.
- Can access Android framework APIs.
- Suitable for UI and integration testing.
- Can use AndroidX Test and Espresso.

Examples:
- Activity tests.
- Compose UI tests.
- Database integration tests.
- Navigation tests.

| Test Type | Location | Execution |
|---|---|---|
| Local Unit Test | src/test | Local JVM |
| Instrumented Test | src/androidTest | Android device/emulator |

---

## 9. Gradle Dependencies

For a typical Android project using JUnit 4:

```kotlin
dependencies {

    testImplementation("junit:junit:4.13.2")

    testImplementation("io.mockk:mockk:<version>")

    testImplementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>"
    )

    androidTestImplementation(
        "androidx.test.ext:junit:<version>"
    )

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:<version>"
    )
}
```

Replace placeholders with versions compatible with your project.

For a JVM module using JUnit 5, a typical Gradle configuration is:

```kotlin
dependencies {

    testImplementation(
        "org.junit.jupiter:junit-jupiter:<version>"
    )
}

tasks.test {
    useJUnitPlatform()
}
```

Android Gradle projects need additional JUnit 5 runner/plugin configuration where required; `useJUnitPlatform()` alone is not a universal Android test configuration.

---

## 10. How to Run JUnit Tests

### Android Studio

1. Open the test class.
2. Right-click the test method or class.
3. Select Run.
4. Check the test results window.

### Gradle command

Run all local unit tests:

```bash
./gradlew test
```

Run tests for a specific variant:

```bash
./gradlew testDebugUnitTest
```

Run instrumented tests:

```bash
./gradlew connectedDebugAndroidTest
```

---

## 11. JUnit vs Mockito vs MockK vs Turbine

These tools solve different testing problems.

| Tool | Purpose |
|---|---|
| JUnit | Test execution and assertions |
| Mockito | Mocking dependencies |
| MockK | Kotlin-friendly mocking |
| Turbine | Testing Kotlin Flow emissions |
| Espresso | Android UI testing |
| Robolectric | Running selected Android framework tests on the JVM |

Example:

A ViewModel depends on a repository.

Instead of making a real network call, we mock the repository and control its response.

JUnit executes the test, while MockK or Mockito provides the fake dependency behavior.

---

## 12. Best Practices

1. Keep unit tests small and focused.
2. Test one behavior at a time.
3. Follow Arrange, Act, Assert.
4. Use descriptive test method names.
5. Avoid depending on test execution order.
6. Mock external dependencies when appropriate.
7. Test success, failure, and edge cases.
8. Keep tests deterministic.
9. Avoid unnecessary sleeps and timing assumptions.
10. Run tests automatically in CI/CD.

### Example test naming

Prefer:

```kotlin
fun `login should return error when password is invalid`()
```

Instead of:

```kotlin
fun testLogin2()
```

---

## 13. Common Interview Questions

### Basic

1. What is JUnit?
2. What is unit testing?
3. What is the difference between JUnit 4 and JUnit 5?
4. What is the purpose of @Test?
5. What is the difference between @Before and @BeforeEach?
6. What are assertions?

### Intermediate

1. Explain the JUnit test lifecycle.
2. What is the AAA testing pattern?
3. How do you test a ViewModel?
4. How do you test exceptions?
5. What is the difference between local and instrumented tests?
6. How do you mock dependencies?

### Advanced

1. How do you test a ViewModel using StateFlow?
2. How do you test coroutines?
3. How do you test a Flow that emits multiple values?
4. How do you handle asynchronous operations in unit tests?
5. How do you test repository classes without making real API calls?
6. How do you integrate unit tests into a CI/CD pipeline?
7. How do you avoid flaky tests?
8. How do you decide what should and should not be mocked?

---

## 14. References

### Official Documentation

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [JUnit 4 Documentation](https://junit.org/junit4/)
- [Android Developers – Build Local Unit Tests](https://developer.android.com/training/testing/local-tests)
- [Android Developers – Instrumented Tests](https://developer.android.com/training/testing/instrumented-tests)
- [Android Developers – Testing Fundamentals](https://developer.android.com/training/testing/fundamentals)

---

## 15. Key Takeaways

- JUnit is a testing framework for Java and Kotlin.
- Unit tests verify small, isolated pieces of application logic.
- Annotations control test execution and lifecycle.
- Assertions verify expected behavior.
- The AAA pattern makes tests readable.
- JUnit is useful for testing ViewModels, repositories, and business logic.
- Combine JUnit with MockK, Mockito, Turbine, and Espresso for broader Android testing coverage.

**Remember:** Good unit tests don't just verify that code works today. They help ensure that future changes don't break existing functionality.
