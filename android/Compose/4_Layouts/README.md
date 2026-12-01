# Jetpack Compose – Layouts (Android)

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. Row

`Row` arranges composable elements horizontally.

### Example

```kotlin
@Composable
fun UserRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Name")
        Text("Kedar")
        Button(onClick = {}) {
            Text("View")
        }
    }
}
```

**Important Properties:**
- `horizontalArrangement` – Controls horizontal spacing.
- `verticalAlignment` – Controls vertical alignment.
- `Modifier.weight()` – Distributes available space.

## 2. Column

`Column` arranges composable elements vertically.

### Example

```kotlin
@Composable
fun UserDetails() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Kedar")
        Text("Android Developer")
        Text("13 Years Experience")
    }
}
```

**Important Properties:**
- `verticalArrangement` – Controls vertical spacing.
- `horizontalAlignment` – Controls horizontal alignment.
- `Modifier.weight()` – Distributes available height.

## 3. Box

`Box` places composable elements on top of each other.

Useful for overlapping UI elements.

### Example

```kotlin
@Composable
fun ProfileImage() {
    Box(
        modifier = Modifier.size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.profile),
            contentDescription = "Profile"
        )

        Text(
            text = "Online",
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}
```

**Common Use Cases:**
- Badges.
- Loading indicators.
- Image overlays.
- Text over images.
- Floating buttons.

## 4. LazyColumn

`LazyColumn` displays a vertically scrolling list and composes items lazily as needed.

It is preferred over `Column` for large or dynamic lists.

### Example

```kotlin
@Composable
fun UserList(users: List<User>) {

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = users,
            key = { it.id }
        ) { user ->

            Text(text = user.name)
        }
    }
}
```

**Important APIs:**

| API | Purpose |
|---|---|
| `items()` | Display a list of items |
| `item()` | Display a single item |
| `itemsIndexed()` | Access item and index |
| `stickyHeader()` | Create sticky section headers |
| `key` | Identify items uniquely |

### Why use LazyColumn instead of Column?

- Composes and lays out visible items as needed.
- Better suited for large lists.
- Supports efficient scrolling.
- Supports item keys and content types.

**Interview Tip:** Always use stable, unique keys when appropriate to help Compose preserve item identity during updates.

## 5. Row vs Column vs Box

| Feature | Row | Column | Box |
|---|---|---|---|
| Direction | Horizontal | Vertical | Overlapping |
| Main Alignment | horizontalArrangement | verticalArrangement | contentAlignment |
| Cross Alignment | verticalAlignment | horizontalAlignment | align() |
| Use Case | Buttons, chips | Forms, lists | Overlays, badges |

## 6. Common Interview Questions

1. What is the difference between Row, Column, and Box?
2. When would you use Box instead of Row or Column?
3. What is the difference between Column and LazyColumn?
4. Why is LazyColumn preferred for large lists?
5. What is the purpose of key in LazyColumn?
6. What is the difference between items() and itemsIndexed()?
7. What is stickyHeader()?
8. What is Modifier.weight()?
9. What is the difference between Arrangement and Alignment?
10. How do you optimize LazyColumn performance?

## 7. Key Takeaways

```text
Row
    = Horizontal Arrangement

Column
    = Vertical Arrangement

Box
    = Stack / Overlap Elements

LazyColumn
    = Efficient Vertical List

items()
    = Display Multiple Items

itemsIndexed()
    = Display Items with Index

stickyHeader()
    = Sticky Section Header

key
    = Unique Item Identity

Arrangement
    = Main Axis Positioning

Alignment
    = Cross Axis Positioning
```

**Final Thought:**

Row, Column, and Box are the fundamental building blocks of Jetpack Compose layouts. Use LazyColumn for large or dynamic lists to build efficient and performant Android UIs.