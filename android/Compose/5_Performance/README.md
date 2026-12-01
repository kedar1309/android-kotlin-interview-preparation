# Jetpack Compose – Performance Optimization

<img src="images/Android Exponential Backoff Guide.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

## 1. Stability

Stability helps Jetpack Compose understand whether the inputs of a composable can change and whether it can safely skip recomposition.

Stable inputs can help Compose avoid unnecessary recompositions.

### Types of Stability

| Type | Description |
|---|---|
| Stable | Compose can track changes through observable state or stable properties |
| Unstable | Compose cannot guarantee that the value remains unchanged |
| Immutable | Value cannot change after creation |

### Example: Unstable Class

```kotlin
class User(
    var name: String,
    var age: Int
)
```

Mutable properties make this class harder for Compose to reason about.

### Example: Immutable Data Class

```kotlin
@Immutable
data class User(
    val name: String,
    val age: Int
)
```

Using immutable properties makes the class a better candidate for stable Compose inputs.

### How to Improve Stability?

- Prefer `val` instead of `var`.
- Use immutable data classes.
- Prefer immutable collections.
- Avoid exposing mutable collections.
- Use `@Stable` and `@Immutable` only when their contracts are satisfied.

### Important Annotations

| Annotation | Purpose |
|---|---|
| `@Stable` | Promises that the type follows Compose stability requirements |
| `@Immutable` | Promises that the type is immutable |

**Interview Tip:** Do not add `@Stable` or `@Immutable` just to force Compose to skip recomposition. These annotations are contracts, not performance switches.

## 2. Recomposition Optimization

Recomposition is the process of re-executing composable functions when observed state changes.

Optimizing recomposition helps reduce unnecessary UI work.

### Important Optimization Techniques

**1. Use Stable and Immutable Data**

```kotlin
@Immutable
data class User(
    val name: String,
    val age: Int
)
```

**2. Use remember**

Cache expensive objects or calculations across recompositions.

```kotlin
val formattedName = remember(user.name) {
    user.name.uppercase()
}
```

**3. Use derivedStateOf**

Useful when the derived result changes less frequently than its