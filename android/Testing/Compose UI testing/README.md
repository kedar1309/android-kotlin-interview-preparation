
# Compose UI Testing – Testing Jetpack Compose UI in Android

<img src="images/Compose_UI_Testing.png"
alt="Jetpack Compose UI Testing - Android Developer Guide"
width="900"/>

## 1. What is Compose UI Testing?

Compose UI Testing is provided by AndroidX and helps developers test Jetpack Compose interfaces.

It allows us to:
- Find composable UI elements.
- Perform user actions such as clicks and text input.
- Verify UI state and displayed content.
- Test navigation and user interactions.
- Validate accessibility semantics.
- Automate UI tests in CI/CD pipelines.

Unlike Espresso, which primarily works with the traditional Android View hierarchy, Compose UI Testing provides APIs specifically designed for composables and the Compose semantics tree.

### Why do we need Compose UI Testing?

Without automated UI testing:
- UI regressions may go unnoticed.
- Manual testing takes time.
- User interactions are difficult to validate consistently.
- Refactoring UI components becomes risky.

With Compose UI Testing:
- Test actual composable behavior.
- Verify user interactions.
- Validate UI state changes.
- Test accessibility semantics.
- Improve application reliability.

---

## 2. Compose UI Testing Architecture

Compose UI tests use a test rule to host Compose content and interact with the semantics tree.

```text
             Compose UI Test
                    |
                    v
             Compose Test Rule
                    |
                    v
             Set Compose Content
                    |
                    v
             Find UI Elements
                (Matchers)
                    |
                    v
             Perform Actions
                (Actions)
                    |
                    v
             Verify UI State
               (Assertions)
                    |
                    v
                Test Passed
```

### Three important building blocks

**1. Semantics / Matchers**

Find UI elements using text, tags, content descriptions, and other semantic properties.

Examples:
- `onNodeWithText()`
- `onNodeWithTag()`
- `onNodeWithContentDescription()`
- `onAllNodesWithText()`

**2. Actions**

Perform interactions with composables.

Examples:
- `performClick()`
- `performTextInput()`
- `performTextClearance()`
- `performScrollTo()`
- `performTouchInput()`

**3. Assertions**

Verify the expected UI state.

Examples:
- `assertIsDisplayed()`
- `assertDoesNotExist()`
- `assertTextEquals()`
- `assertIsEnabled()`
- `assertIsNotEnabled()`
- `assertIsSelected()`

---

## 3. Gradle Dependencies

Add the Compose UI testing dependency to your app-level Gradle file.

```kotlin
dependencies {

    // Compose UI testing
    androidTestImplementation(
        "androidx.compose.ui:ui-test-junit4:<version>"
    )

    // Test manifest for debug builds
    debugImplementation(
        "androidx.compose.ui:ui-test-manifest:<version>"
    )

    // AndroidX test runner
    androidTestImplementation(
        "androidx.test:runner:<version>"
    )

    // AndroidX JUnit extension
    androidTestImplementation(
        "androidx.test.ext:junit:<version>"
    )
}
```

Use versions compatible with your Compose BOM and AndroidX Test dependencies.

If your project uses the Compose BOM, manage Compose library versions consistently through the BOM.

---

## 4. First Compose UI Test

Let's create a simple login screen.

### Production code

```kotlin
@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit
) {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        TextField(
            value = email,
            onValueChange = {
                email = it
            },
            label = {
                Text("Email")
            },
            modifier = Modifier.testTag("emailInput")
        )

        TextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Password")
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.testTag("passwordInput")
        )

        Button(
            onClick = {
                onLogin(email, password)
            },
            modifier = Modifier.testTag("loginButton")
        ) {
            Text("Login")
        }
    }
}
```

### Compose UI test

```kotlin
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun login_shouldPassEnteredCredentials() {

        // Arrange
        var actualEmail = ""
        var actualPassword = ""

        composeTestRule.setContent {

            LoginScreen(
                onLogin = { email, password ->
                    actualEmail = email
                    actualPassword = password
                }
            )
        }

        // Act: Enter email
        composeTestRule
            .onNodeWithTag("emailInput")
            .performTextInput("user@example.com")

        // Act: Enter password
        composeTestRule
            .onNodeWithTag("passwordInput")
            .performTextInput("password123")

        // Act: Click login
        composeTestRule
            .onNodeWithTag("loginButton")
            .performClick()

        // Assert
        assertEquals(
            "user@example.com",
            actualEmail
        )

        assertEquals(
            "password123",
            actualPassword
        )
    }
}
```

This test verifies that:
1. The email field accepts input.
2. The password field accepts input.
3. The login button responds to a click.
4. The expected credentials reach the login callback.

---

## 5. Important Compose UI Testing APIs

### 5.1 createComposeRule()

Creates a test rule for testing Compose content.

```kotlin
@get:Rule
val composeTestRule = createComposeRule()
```

Use it when testing composables without needing to launch an Activity.

### 5.2 createAndroidComposeRule()

Creates a Compose test rule that launches an Activity.

```kotlin
@get:Rule
val composeTestRule =
    createAndroidComposeRule<MainActivity>()
```

Use it when you need to test:
- Activity lifecycle integration.
- Actual application navigation.
- Activity-specific behavior.
- UI integrated with Android components.

### 5.3 setContent()

Sets the composable content that will be tested.

```kotlin
composeTestRule.setContent {
    MyScreen()
}
```

### 5.4 onNodeWithText()

Finds a composable using its displayed text.

```kotlin
composeTestRule
    .onNodeWithText("Login")
    .assertIsDisplayed()
```

### 5.5 onNodeWithTag()

Finds a composable using its test tag.

```kotlin
composeTestRule
    .onNodeWithTag("loginButton")
    .performClick()
```

### 5.6 onNodeWithContentDescription()

Finds an element using its accessibility content description.

```kotlin
composeTestRule
    .onNodeWithContentDescription("Profile")
    .performClick()
```

### 5.7 performClick()

Performs a click on a composable.

```kotlin
composeTestRule
    .onNodeWithText("Submit")
    .performClick()
```

### 5.8 performTextInput()

Enters text into a text field.

```kotlin
composeTestRule
    .onNodeWithTag("emailInput")
    .performTextInput("test@gmail.com")
```

### 5.9 performScrollTo()

Scrolls to a node inside a scrollable container.

```kotlin
composeTestRule
    .onNodeWithText("Submit")
    .performScrollTo()
    .performClick()
```

### 5.10 assertIsDisplayed()

Verifies that a composable is displayed.

```kotlin
composeTestRule
    .onNodeWithText("Welcome")
    .assertIsDisplayed()
```

---

## 6. Using testTag()

`testTag()` is one of the most useful APIs for writing stable Compose UI tests.

It assigns a test identifier to a composable.

### Production code

```kotlin
Button(
    onClick = onLogin,
    modifier = Modifier.testTag("loginButton")
) {
    Text("Login")
}
```

### Test code

```kotlin
composeTestRule
    .onNodeWithTag("loginButton")
    .performClick()
```

### Why use testTag?

- Avoid relying on displayed text.
- Identify elements consistently.
- Make tests easier to maintain.
- Support localization.
- Simplify testing of complex UI components.

### Important note

Use meaningful and unique test tags.

Avoid adding tags to every composable unnecessarily. Prefer user-visible semantics such as text and content descriptions when those provide a stable way to identify the element.

---

## 7. Testing UI State Changes

Compose is declarative. When state changes, the UI recomposes.

We should test the resulting UI behavior rather than internal recomposition.

### Production code

```kotlin
@Composable
fun CounterScreen() {

    var count by remember {
        mutableIntStateOf(0)
    }

    Column {

        Text(
            text = "Count: $count",
            modifier = Modifier.testTag("countText")
        )

        Button(
            onClick = {
                count++
            },
            modifier = Modifier.testTag("incrementButton")
        ) {
            Text("Increment")
        }
    }
}
```

### Test

```kotlin
@Test
fun incrementButton_shouldUpdateCount() {

    composeTestRule.setContent {
        CounterScreen()
    }

    // Initial state
    composeTestRule
        .onNodeWithTag("countText")
        .assertTextEquals("Count: 0")

    // Perform action
    composeTestRule
        .onNodeWithTag("incrementButton")
        .performClick()

    // Verify updated state
    composeTestRule
        .onNodeWithTag("countText")
        .assertTextEquals("Count: 1")
}
```

### Execution flow

```text
Initial State
     |
     v
  Count = 0
     |
     v
Click Increment
     |
     v
Update Compose State
     |
     v
Recomposition
     |
     v
  Count = 1
     |
     v
Assertion Passed
```

---

## 8. Common Matchers

Matchers help locate composables in the semantics tree.

| Matcher | Purpose |
|---|---|
| `onNodeWithText()` | Find by displayed text |
| `onNodeWithTag()` | Find by test tag |
| `onNodeWithContentDescription()` | Find by accessibility description |
| `onNodeWithRole()` | Find by semantic role |
| `onAllNodesWithText()` | Find multiple nodes by text |
| `hasText()` | Match a node containing specific text |
| `hasTestTag()` | Match a node with a specific tag |
| `hasClickAction()` | Match a node with a click action |
| `isEnabled()` | Match an enabled node |
| `isSelected()` | Match a selected node |

### Example: Find a button using multiple conditions

```kotlin
composeTestRule
    .onNode(
        hasText("Login") and hasClickAction()
    )
    .performClick()
```

This finds a node that contains the text "Login" and supports a click action.

---

## 9. Common Actions

| Action | Purpose |
|---|---|
| `performClick()` | Click a composable |
| `performTextInput()` | Enter text |
| `performTextClearance()` | Clear text |
| `performTextReplacement()` | Replace existing text |
| `performScrollTo()` | Scroll to a node |
| `performTouchInput()` | Simulate touch gestures |
| `performSemanticsAction()` | Execute a semantic action |
| `performKeyInput()` | Simulate keyboard input |

### Example: Clear and replace text

```kotlin
composeTestRule
    .onNodeWithTag("emailInput")
    .performTextClearance()

composeTestRule
    .onNodeWithTag("emailInput")
    .performTextInput("new@gmail.com")
```

### Example: Swipe gesture

```kotlin
composeTestRule
    .onNodeWithTag("list")
    .performTouchInput {
        swipeUp()
    }
```

---

## 10. Common Assertions

| Assertion | Purpose |
|---|---|
| `assertIsDisplayed()` | Verify node is displayed |
| `assertDoesNotExist()` | Verify no matching node exists |
| `assertIsNotDisplayed()` | Verify node is not displayed |
| `assertTextEquals()` | Verify exact text |
| `assertTextContains()` | Verify text contains a value |
| `assertIsEnabled()` | Verify node is enabled |
| `assertIsNotEnabled()` | Verify node is disabled |
| `assertIsSelected()` | Verify node is selected |
| `assertIsNotSelected()` | Verify node is not selected |
| `assertHasClickAction()` | Verify node supports click action |

### Example

```kotlin
composeTestRule
    .onNodeWithTag("loginButton")
    .assertIsDisplayed()
    .assertIsEnabled()
    .assertHasClickAction()
```

---

## 11. Testing LazyColumn

LazyColumn is commonly used in Android applications to display large lists.

### Production code

```kotlin
@Composable
fun UserList(users: List<String>) {

    LazyColumn(
        modifier = Modifier.testTag("userList")
    ) {

        items(users) { user ->

            Text(
                text = user,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
```

### Test

```kotlin
@Test
fun userList_shouldDisplayUsers() {

    val users = listOf(
        "Kedar",
        "John",
        "David"
    )

    composeTestRule.setContent {
        UserList(users)
    }

    composeTestRule
        .onNodeWithText("Kedar")
        .assertIsDisplayed()

    composeTestRule
        .onNodeWithText("John")
        .assertIsDisplayed()
}
```

### Test scrolling

```kotlin
composeTestRule
    .onNodeWithText("David")
    .performScrollTo()
    .assertIsDisplayed()
```

This verifies that an item can be found and brought into view in the LazyColumn.

---

## 12. Testing Navigation

Suppose clicking a button navigates from the Home screen to the Profile screen.

### Test example

```kotlin
@Test
fun clickingProfile_shouldNavigateToProfileScreen() {

    composeTestRule.setContent {

        AppNavigation()
    }

    composeTestRule
        .onNodeWithTag("profileButton")
        .performClick()

    composeTestRule
        .onNodeWithText("Profile Screen")
        .assertIsDisplayed()
}
```

For a navigation test, the test should verify the actual destination and user-visible behavior rather than only checking that the click callback was invoked.

---

## 13. Compose UI Testing vs Espresso

Both are Android UI testing frameworks, but they are designed for different UI approaches.

| Feature | Espresso | Compose UI Testing |
|---|---|---|
| UI framework | Android Views | Jetpack Compose |
| Element lookup | ViewMatchers | Compose semantics matchers |
| Click action | `perform(click())` | `performClick()` |
| Text input | `typeText()` | `performTextInput()` |
| Assertions | ViewAssertions | Compose assertions |
| UI hierarchy | View hierarchy | Semantics tree |
| Test rule | ActivityScenarioRule / AndroidJUnit4 | Compose test rules |
| Best use | XML/View-based UI | Compose UI |

### Which one should you use?

- Use Espresso for traditional Android View-based interfaces.
- Use Compose UI Testing for Jetpack Compose interfaces.
- For applications containing both, use the appropriate testing APIs for each UI section.

---

## 14. Testing Semantics and Accessibility

Compose UI testing uses the semantics tree.

Semantics provide information about UI elements to:
- Accessibility services.
- UI testing frameworks.
- Assistive technologies.

### Example

```kotlin
Icon(
    imageVector = Icons.Default.Favorite,
    contentDescription = "Add to favorites"
)
```

### Test

```kotlin
composeTestRule
    .onNodeWithContentDescription("Add to favorites")
    .assertIsDisplayed()
```

### Why is this important?

- Improves accessibility.
- Makes UI elements easier to identify.
- Supports TalkBack users.
- Makes UI tests more meaningful.

### Merging semantics

Some composables merge their child semantics.

When a test cannot find a child node, inspect the semantics tree.

You can use:

```kotlin
composeTestRule
    .onRoot()
    .printToLog("ComposeTest")
```

You can also inspect the unmerged tree:

```kotlin
composeTestRule
    .onRoot(useUnmergedTree = true)
    .printToLog("ComposeTest")
```

This is useful when debugging why a matcher cannot find an expected element.

---

## 15. Synchronization and Waiting

Compose UI Testing provides synchronization with Compose work and the test clock.

Avoid arbitrary delays such as:

```kotlin
Thread.sleep(3000)
```

Instead, use the test rule's synchronization APIs.

### waitForIdle()

Waits until Compose is idle.

```kotlin
composeTestRule.waitForIdle()
```

### waitUntil()

Waits until a condition becomes true or a timeout is reached.

```kotlin
composeTestRule.waitUntil(
    timeoutMillis = 5_000
) {
    composeTestRule
        .onAllNodesWithText("Welcome")
        .fetchSemanticsNodes()
        .isNotEmpty()
}
```

### Main clock

Compose tests can control animation and frame progression using the main test clock.

```kotlin
composeTestRule.mainClock.autoAdvance = false

// Perform an action that starts an animation.

composeTestRule.mainClock.advanceTimeBy(500)

composeTestRule.mainClock.autoAdvance = true
```

Use the test clock when testing animations or time-dependent Compose behavior.

For external asynchronous work such as network requests, use appropriate test doubles and synchronization rather than assuming Compose's clock controls the entire application.

---

## 16. Best Practices

1. Prefer testing user-visible behavior.
2. Use meaningful test tags where needed.
3. Prefer text and accessibility semantics when appropriate.
4. Keep tests independent.
5. Test initial and updated UI states.
6. Test success, failure, and empty states.
7. Avoid arbitrary sleeps.
8. Use the test clock for animation tests.
9. Use fake repositories for predictable test data.
10. Inspect the semantics tree when matchers fail.
11. Keep UI tests focused and maintainable.
12. Run tests as part of CI/CD.

---

## 17. Common Interview Questions

### Basic

1. What is Compose UI Testing?
2. What is `createComposeRule()`?
3. What is `setContent()`?
4. What is the purpose of `onNodeWithText()`?
5. What is `testTag()`?
6. What are Compose semantics?

### Intermediate

1. What is the difference between `createComposeRule()` and `createAndroidComposeRule()`?
2. How do you perform a click on a composable?
3. How do you enter text into a TextField?
4. How do you test LazyColumn?
5. How do you verify UI state changes?
6. What is the difference between `assertIsDisplayed()` and `assertDoesNotExist()`?
7. How do you test navigation?

### Advanced

1. Explain the Compose semantics tree.
2. What is the difference between merged and unmerged semantics?
3. How do you test animations?
4. How does Compose UI Testing synchronize with recomposition?
5. How do you test asynchronous UI state?
6. How do you test a ViewModel-driven Compose screen?
7. How do you debug a failing node matcher?
8. How do you test accessibility semantics?
9. How do you integrate Compose UI tests into CI/CD?
10. How would you test a complete login flow?

---

## 18. References

### Official Android Documentation

- [Compose UI Testing](https://developer.android.com/develop/ui/compose/testing)
- [Compose Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Compose Testing Cheatsheet](https://developer.android.com/develop/ui/compose/testing/cheatsheet)
- [Testing in Jetpack Compose](https://developer.android.com/develop/ui/compose/testing)
- [Compose Semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics)
- [Android Testing Fundamentals](https://developer.android.com/training/testing/fundamentals)

---

## 19. Key Takeaways

- Compose UI Testing is designed specifically for Jetpack Compose interfaces.
- Use `createComposeRule()` to test composables.
- Use matchers to find UI elements.
- Use actions to simulate user interactions.
- Use assertions to verify the expected UI state.
- Use `testTag()` for stable element identification when needed.
- Understand the semantics tree for accessibility and testing.
- Avoid arbitrary delays and use proper synchronization.
- Use Espresso for traditional Views and Compose UI Testing for composables.

**Remember:** A good Compose UI test verifies the behavior users experience, including what they see, what they can interact with, and how the UI responds to their actions.
