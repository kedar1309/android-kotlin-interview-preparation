
# Espresso – UI Testing Framework for Android

<img src="images/Espresso.png"
alt="Espresso - UI Testing Framework for Android"
width="900"/>

## 1. What is Espresso?

Espresso is an Android UI testing framework provided by AndroidX Test.

It helps developers write automated UI tests that interact with an Android application just like a real user.

Espresso allows us to:
- Find UI elements.
- Perform actions such as click and type.
- Verify UI behavior.
- Test user navigation flows.
- Validate application screens.

### Why do we need Espresso?

Without UI automation:
- Manual testing takes time.
- Repeated testing becomes expensive.
- UI regressions may go unnoticed.
- Complex user flows are difficult to validate consistently.

With Espresso:
- Automate UI interactions.
- Verify expected screen behavior.
- Test real user journeys.
- Run UI tests as part of CI/CD.
- Catch regressions early.

---

## 2. Espresso Architecture

Espresso tests are based on three main building blocks.

```text
        Espresso Test
              |
              v
       Find UI Element
          (Matcher)
              |
              v
       Perform Action
         (ViewAction)
              |
              v
       Verify Result
        (ViewAssertion)
              |
              v
          Test Passed
```

### 1. ViewMatchers

Used to find UI elements.

Examples:
- `withId()`
- `withText()`
- `isDisplayed()`
- `isEnabled()`
- `isChecked()`

### 2. ViewActions

Used to interact with UI elements.

Examples:
- `click()`
- `typeText()`
- `replaceText()`
- `clearText()`
- `swipeUp()`
- `closeSoftKeyboard()`

### 3. ViewAssertions

Used to verify UI behavior.

Examples:
- `matches()`
- `doesNotExist()`
- `isDisplayed()`
- `isNotDisplayed()`

---

## 3. Gradle Dependencies

Add Espresso dependencies in your app-level Gradle file.

```kotlin
dependencies {

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:<version>"
    )

    androidTestImplementation(
        "androidx.test.ext:junit:<version>"
    )

    androidTestImplementation(
        "androidx.test:runner:<version>"
    )

    androidTestImplementation(
        "androidx.test:rules:<version>"
    )
}
```

Use versions compatible with your AndroidX Test and Android Gradle Plugin setup.

---

## 4. First Espresso Test

Let's create a simple login screen test.

### LoginActivity layout

Assume the screen contains:

- Email EditText
- Password EditText
- Login Button
- Welcome TextView

Example IDs:

```xml
<EditText
    android:id="@+id/etEmail"
    android:hint="Email" />

<EditText
    android:id="@+id/etPassword"
    android:hint="Password" />

<Button
    android:id="@+id/btnLogin"
    android:text="Login" />

<TextView
    android:id="@+id/tvWelcome"
    android:text="Welcome"
    android:visibility="gone" />
```

### Espresso test

```kotlin
@RunWith(AndroidJUnit4::class)
class LoginActivityTest {

    @Test
    fun login_shouldDisplayWelcomeMessage() {

        // Enter email
        onView(withId(R.id.etEmail))
            .perform(
                typeText("user@example.com"),
                closeSoftKeyboard()
            )

        // Enter password
        onView(withId(R.id.etPassword))
            .perform(
                typeText("password123"),
                closeSoftKeyboard()
            )

        // Click login
        onView(withId(R.id.btnLogin))
            .perform(click())

        // Verify welcome message
        onView(withId(R.id.tvWelcome))
            .check(matches(isDisplayed()))
    }
}
```

This test performs the same actions as a user and verifies the expected UI result.

---

## 5. Important Espresso APIs

### 5.1 onView()

Finds a View in the current view hierarchy.

```kotlin
onView(withId(R.id.btnLogin))
```

### 5.2 withId()

Finds a View using its resource ID.

```kotlin
onView(withId(R.id.tvWelcome))
```

### 5.3 withText()

Finds a View using its displayed text.

```kotlin
onView(withText("Login"))
```

### 5.4 perform()

Performs actions on a matched View.

```kotlin
onView(withId(R.id.btnLogin))
    .perform(click())
```

### 5.5 check()

Verifies the View's state.

```kotlin
onView(withId(R.id.tvWelcome))
    .check(matches(isDisplayed()))
```

### 5.6 typeText()

Types text into an EditText.

```kotlin
onView(withId(R.id.etEmail))
    .perform(typeText("test@gmail.com"))
```

### 5.7 replaceText()

Replaces existing text.

```kotlin
onView(withId(R.id.etEmail))
    .perform(replaceText("new@gmail.com"))
```

### 5.8 scrollTo()

Scrolls to a View inside a scrollable container.

```kotlin
onView(withId(R.id.btnSubmit))
    .perform(scrollTo(), click())
```

### 5.9 swipeUp()

Performs a swipe-up gesture.

```kotlin
onView(withId(R.id.scrollView))
    .perform(swipeUp())
```

---

## 6. Testing Different Scenarios

### Verify a View is displayed

```kotlin
onView(withId(R.id.tvWelcome))
    .check(matches(isDisplayed()))
```

### Verify a View does not exist

```kotlin
onView(withId(R.id.tvError))
    .check(doesNotExist())
```

### Verify a button is enabled

```kotlin
onView(withId(R.id.btnLogin))
    .check(matches(isEnabled()))
```

### Verify a checkbox is checked

```kotlin
onView(withId(R.id.cbTerms))
    .check(matches(isChecked()))
```

### Verify text

```kotlin
onView(withId(R.id.tvWelcome))
    .check(matches(withText("Welcome")))
```

### Verify a button is disabled

```kotlin
onView(withId(R.id.btnLogin))
    .check(matches(not(isEnabled())))
```

---

## 7. Espresso Test Lifecycle

Espresso provides synchronization with the main UI thread and common application operations.

A typical test flow looks like this:

```text
Test Starts
    |
    v
Launch Activity
    |
    v
Find UI Element
    |
    v
Perform User Action
    |
    v
Wait for Espresso Synchronization
    |
    v
Verify UI Result
    |
    v
Test Pass / Fail
```

Espresso automatically waits for the main message queue to become idle and synchronizes with certain registered asynchronous operations.

It does not automatically understand every background task or arbitrary network request.

For custom asynchronous operations, use an `IdlingResource` when appropriate.

---

## 8. IdlingResource

### What is IdlingResource?

IdlingResource is used to tell Espresso when an asynchronous operation is complete.

For example:

- Network requests.
- Background processing.
- Custom asynchronous operations.

Without proper synchronization, Espresso might check the UI before the background operation finishes.

### Example

```kotlin
class SimpleIdlingResource : IdlingResource {

    @Volatile
    private var callback: IdlingResource.ResourceCallback? = null

    @Volatile
    private var isIdle = true

    override fun getName(): String {
        return "SimpleIdlingResource"
    }

    override fun isIdleNow(): Boolean {
        return isIdle
    }

    override fun registerIdleTransitionCallback(
        callback: IdlingResource.ResourceCallback
    ) {
        this.callback = callback
    }

    fun setIdleState(idle: Boolean) {

        isIdle = idle

        if (idle) {
            callback?.onTransitionToIdle()
        }
    }
}
```

### Register IdlingResource

```kotlin
@Before
fun registerIdlingResource() {
    IdlingRegistry.getInstance()
        .register(idlingResource)
}

@After
fun unregisterIdlingResource() {
    IdlingRegistry.getInstance()
        .unregister(idlingResource)
}
```

The application or test-controlled component must update the resource when work starts and finishes. The resource must not simply report idle while work is still running.

---

## 9. Espresso with RecyclerView

RecyclerView is common in Android applications.

Espresso provides RecyclerView actions through the Espresso contrib library.

### Dependency

```kotlin
androidTestImplementation(
    "androidx.test.espresso:espresso-contrib:<version>"
)
```

### Test RecyclerView item

```kotlin
onView(withId(R.id.recyclerView))
    .perform(
        RecyclerViewActions
            .actionOnItemAtPosition<RecyclerView.ViewHolder>(
                0,
                click()
            )
    )
```

### Verify item text

```kotlin
onView(
    withText("Android Development")
).check(matches(isDisplayed()))
```

---

## 10. Espresso vs JUnit vs Mockito

These tools solve different testing problems.

| Tool | Purpose |
|---|---|
| JUnit | Test execution and assertions |
| Mockito | Mocking dependencies |
| MockK | Kotlin-friendly mocking |
| Espresso | Android View-based UI testing |
| Turbine | Testing Kotlin Flow emissions |
| Compose UI Testing | Testing Jetpack Compose interfaces |

### When should we use each?

- JUnit: Test business logic and isolated classes.
- Mockito / MockK: Replace dependencies with controlled test doubles.
- Espresso: Test Android View-based UI interactions.
- Turbine: Test Flow and StateFlow emissions.
- Compose UI Testing: Test Jetpack Compose UI.

Espresso and Compose UI Testing are related Android UI testing tools, but they are not interchangeable. Use the testing APIs appropriate to the UI framework.

---

## 11. Common Mistakes

### Mistake 1: Using Thread.sleep()

Avoid:

```kotlin
Thread.sleep(3000)
```

This makes tests slower and unreliable.

Prefer Espresso synchronization and IdlingResource for custom asynchronous work.

### Mistake 2: Missing UI element

If Espresso cannot find a View, check:
- Is the correct Activity launched?
- Is the View visible?
- Is the resource ID correct?
- Is the View inside a scrollable container?

### Mistake 3: Testing implementation details

Focus on user-visible behavior instead of private implementation details.

### Mistake 4: Not handling asynchronous operations

Network calls and background work may finish after Espresso attempts an assertion.

Use appropriate synchronization.

### Mistake 5: Depending on test execution order

Each test should be independent and repeatable.

---

## 12. Best Practices

1. Write tests around real user journeys.
2. Use meaningful test method names.
3. Keep each test focused on one behavior.
4. Avoid unnecessary Thread.sleep().
5. Use IdlingResource for custom asynchronous operations.
6. Use test data that is predictable.
7. Avoid dependencies on test execution order.
8. Test both success and failure scenarios.
9. Keep UI tests independent.
10. Run UI tests automatically in CI/CD.

---

## 13. Common Interview Questions

### Basic

1. What is Espresso?
2. What are ViewMatchers?
3. What are ViewActions?
4. What are ViewAssertions?
5. What is the purpose of `onView()`?
6. How do you perform a click using Espresso?

### Intermediate

1. Explain the Espresso testing workflow.
2. What is the difference between `withId()` and `withText()`?
3. How do you enter text into an EditText?
4. How do you test RecyclerView?
5. What is IdlingResource?
6. How does Espresso synchronize with the UI thread?

### Advanced

1. How do you test network-dependent UI operations?
2. How do you handle asynchronous operations in Espresso?
3. How do you avoid flaky UI tests?
4. How do you test navigation between Activities?
5. How do you integrate Espresso into CI/CD?
6. How would you test a login flow end to end?
7. What are the limitations of Espresso?
8. How does Espresso differ from Compose UI Testing?

---

## 14. References

### Official Android Documentation

- [Espresso Documentation](https://developer.android.com/training/testing/espresso)
- [Espresso API Reference](https://developer.android.com/reference/androidx/test/espresso/Espresso)
- [Espresso Idling Resources](https://developer.android.com/training/testing/espresso/idling-resource)
- [Espresso RecyclerView Actions](https://developer.android.com/training/testing/espresso/lists)
- [Android Testing Fundamentals](https://developer.android.com/training/testing/fundamentals)
- [AndroidX Test GitHub](https://github.com/android/android-test)

---

## 15. Key Takeaways

- Espresso is an Android UI testing framework.
- It helps automate real user interactions.
- Tests use Matchers, ViewActions, and ViewAssertions.
- Espresso provides synchronization for common UI operations.
- Use IdlingResource for custom asynchronous work.
- Espresso is useful for testing View-based Android interfaces.
- Use Compose UI Testing for Jetpack Compose interfaces.

**Remember:** A good UI test verifies what the user experiences, not just what the application does internally.
