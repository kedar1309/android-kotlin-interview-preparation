# Jetpack Compose – State Management

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. State Hoisting

**State Hoisting** is a pattern in Jetpack Compose where state is moved to a higher-level composable and passed down to child composables.

It makes composables reusable, testable, and easier to maintain.

### Without State Hoisting

```kotlin
@Composable
fun Counter() {

    var count by remember {
        mutableIntStateOf(0)
    }

    Button(onClick = {
        count++
    }) {
        Text("Count: $count")
    }
}
```

Here, the Counter composable owns and modifies its own state.

### With State Hoisting

```kotlin
@Composable
fun CounterScreen() {

    var count by remember {
        mutableIntStateOf(0)
    }

    Counter(
        count = count,
        onIncrement = { count++ }
    )
}

@Composable
fun Counter(
    count: Int,
    onIncrement: () -> Unit
) {
    Button(onClick = onIncrement) {
        Text("Count: $count")
    }
}
```

### State Hoisting Pattern

```text
Parent Composable
       |
       | State Down
       v
Child Composable
       |
       | Events Up
       v
Parent Updates State
       |
       v
Recomposition
```

### Benefits

- Single source of truth.
- Reusable composables.
- Easier unit testing.
- Better separation of concerns.
- Improved state management.

**Interview Tip:** State goes down, events go up.

## 2. derivedStateOf

`derivedStateOf` creates a state whose value is calculated from one or more other state objects.

It is useful when the derived value changes less frequently than its inputs, helping avoid unnecessary recompositions.

### Example

```kotlin
@Composable
fun SearchScreen() {

    var query by remember {
        mutableStateOf("")
    }

    val isSearchEnabled by remember {
        derivedStateOf {
            query.trim().length >= 3
        }
    }

    Column {

        TextField(
            value = query,
            onValueChange = {
                query = it
            }
        )

        Button(
            onClick = { /* Search */ },
            enabled = isSearchEnabled
        ) {
            Text("Search")
        }
    }
}
```

### How it works

1. User enters text.
2. `query` state changes.
3. `derivedStateOf` recalculates the derived value when its dependencies change.
4. The derived state notifies its observers only when its result changes.
5. Compose can avoid recomposition for consumers when the derived result remains equal.

### Real-world Use Cases

- Enable or disable buttons.
- Show or hide UI elements.
- Detect scroll position.
- Filter or compute UI state.
- Expensive derived calculations.

### Example: Scroll Position

```kotlin
@Composable
fun ScrollScreen() {

    val listState = rememberLazyListState()

    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0
        }
    }

    Box {

        LazyColumn(state = listState) {
            items(100) {
                Text("Item $it")
            }
        }

        if (showButton) {
            Button(
                onClick = {
                    // Scroll to top
                }
            ) {
                Text("Back to Top")
            }
        }
    }
}
```

## 3. State Hoisting vs derivedStateOf

| Feature | State Hoisting | derivedStateOf |
|---|---|---|
| Purpose | Move state to parent | Calculate derived state |
| Main Benefit | Reusability | Reduce unnecessary updates |
| State Ownership | Higher-level composable | Derived from existing state |
| Use Case | Shared counter | Scroll visibility |
| Focus | State management | Performance optimization |

## 4. Important Interview Questions

1. What is State Hoisting in Jetpack Compose?
2. Why do we need State Hoisting?
3. What is the single source of truth?
4. What is the difference between state and events?
5. What is derivedStateOf?
6. How does derivedStateOf improve performance?
7. When should you use derivedStateOf?
8. What is the difference between remember and derivedStateOf?
9. Can derivedStateOf depend on multiple states?
10. Give a real-world example of State Hoisting and derivedStateOf.

## 5. Key Takeaways

```text
State Hoisting
    = Move State to Higher-Level Composable

State Down
    = Pass State to Child

Events Up
    = Child Sends Events to Parent

Single Source of Truth
    = State Managed in One Place

derivedStateOf
    = Calculate State from Other States

Main Benefit
    = Avoid Unnecessary Updates
```

**Final Thought:**

Use State Hoisting to build reusable and maintainable composables. Use derivedStateOf when a derived value changes less frequently than its input state and you want to avoid unnecessary recompositions.