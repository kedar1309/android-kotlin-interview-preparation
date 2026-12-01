# Jetpack Compose – Basics (Android)

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. Composable Functions

A Composable function is a Kotlin function annotated with `@Composable` used to describe UI elements declaratively.

### Example

```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hello, $name!")
}
```

**Key Points:**
- Annotated with `@Composable`.
- Used to create reusable UI components.
- Supports declarative UI development.
- Can call other composable functions.

## 2. remember vs rememberSaveable

Both preserve state during recomposition, but differ in state restoration.

| Feature | remember | rememberSaveable |
|---|---|---|
| Recomposition | Survives | Survives |
| Configuration change | No | Yes |
| Process recreation | No | Yes, when saved state is restored |
| Storage | Composition memory | Saved instance state |
| Use case | Temporary UI state | Important UI state |

### remember

```kotlin
var count by remember {
    mutableIntStateOf(0)
}
```

### rememberSaveable

```kotlin
var count by rememberSaveable {
    mutableIntStateOf(0)
}
```

**Interview Tip:**
- `remember` retains state during recomposition.
- `rememberSaveable` can restore saveable state after configuration changes and system-initiated process recreation.

## 3. Recomposition

Recomposition is the process of re-executing composable functions when observed state changes.

### Example

```kotlin
@Composable
fun Counter() {

    var count by remember {
        mutableIntStateOf(0)
    }

    Column {
        Text("Count: $count")

        Button(onClick = {
            count++
        }) {
            Text("Increment")
        }
    }
}
```

### How it works

1. User clicks the button.
2. State changes.
3. Compose detects the state update.
4. Affected composables are recomposed.
5. UI displays updated data.

**How to avoid unnecessary recomposition?**

- Use stable and immutable data.
- Avoid unnecessary state updates.
- Use `remember` for expensive calculations.
- Use `derivedStateOf` when appropriate.
- Keep composable functions small.

## 4. Modifier

Modifier is used to customize the appearance, layout, and behavior of composable UI elements.

### Common Modifiers

| Modifier | Purpose |
|---|---|
| padding() | Adds spacing |
| fillMaxWidth() | Takes maximum width |
| fillMaxSize() | Takes maximum available size |
| background() | Sets background |
| clickable() | Handles click events |
| size() | Sets width and height |
| clip() | Clips content |
| border() | Adds border |

### Example

```kotlin
Text(
    text = "Hello Android",
    modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()
        .background(Color.LightGray)
        .clickable {
            println("Clicked")
        }
)
```

**Important:** Modifier order matters because modifiers are applied sequentially.

## 5. Important Interview Questions

1. What is a Composable function?
2. What is recomposition?
3. remember vs rememberSaveable?
4. What triggers recomposition?
5. How can you avoid unnecessary recompositions?
6. What is Modifier in Compose?
7. Why does Modifier order matter?
8. Composition vs Recomposition?
9. What is state hoisting?
10. What is the role of stability in Compose?

## 6. Key Takeaways

```text
@Composable
    = Creates UI Components

remember
    = Retains State During Recomposition

rememberSaveable
    = Restores Saveable State

Recomposition
    = Re-executes Affected Composables

Modifier
    = Controls UI Appearance and Behavior

Modifier Order
    = Changes Layout and Behavior
```

**Final Thought:**

Understand state management, recomposition, and Modifier behavior. These are fundamental concepts for building performant Android applications using Jetpack Compose.