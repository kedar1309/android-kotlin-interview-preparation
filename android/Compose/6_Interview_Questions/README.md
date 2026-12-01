# Jetpack Compose – Interview Questions

## 1. Compose Basics

**Q1. What is Jetpack Compose?**

Jetpack Compose is Android's modern declarative UI toolkit for building native UI using Kotlin.

**Q2. What is a Composable function?**

A function annotated with `@Composable` that describes a UI component.

**Q3. What is recomposition?**

Recomposition is the process of re-executing composable functions when observed state changes.

**Q4. What is the difference between Composition and Recomposition?**

- Composition: Initial execution of composable functions.
- Recomposition: Re-execution when observed state changes.

**Q5. What is Modifier?**

Modifier is used to customize layout, appearance, and behavior of composable elements.

**Q6. Why does Modifier order matter?**

Modifiers are applied sequentially. Changing their order can change padding, background, size, click behavior, and layout.

---

## 2. State Management

**Q7. What is remember?**

`remember` stores an object in the Composition and retains it across recompositions.

**Q8. remember vs rememberSaveable?**

| remember | rememberSaveable |
|---|---|
| Survives recomposition | Survives recomposition |
| Lost when removed from composition | Can restore saveable state |
| Does not survive configuration changes | Survives configuration changes |
| Composition memory | Saved instance state |

**Q9. What is State Hoisting?**

Moving state to a parent composable and passing state down and events up.

**Q10. What is derivedStateOf?**

It creates a derived state that updates when its result changes. Useful when the derived value changes less frequently than its inputs.

**Q11. What is the difference between mutableStateOf and remember?**

- `mutableStateOf()` creates observable Compose state.
- `remember` retains an object across recompositions.
- `remember { mutableStateOf() }` combines both.

**Q12. What is State Hoisting's main benefit?**

- Single source of truth.
- Reusable components.
- Easier testing.
- Better separation of concerns.

---

## 3. Side Effects

**Q13. What is LaunchedEffect?**

Launches a coroutine when entering composition. It restarts when its keys change and is cancelled when it leaves composition.

**Q14. What is DisposableEffect?**

Used for registering resources and performing cleanup using `onDispose()`.

**Q15. What is SideEffect?**

Executes a non-suspending operation after every successful recomposition.

**Q16. LaunchedEffect vs DisposableEffect vs SideEffect?**

| Feature | LaunchedEffect | DisposableEffect | SideEffect |
|---|---|---|---|
| Coroutine | Yes | No | No |
| Cleanup | Cancellation | onDispose | No |
| Execution | Composition entry | Composition entry | After successful recomposition |
| Use case | API / Flow | Listeners | Analytics / synchronization |

**Q17. What is rememberCoroutineScope?**

Provides a composition-aware CoroutineScope that can be used to launch coroutines from event callbacks.

**Q18. What happens when LaunchedEffect key changes?**

The existing coroutine is cancelled and a new coroutine is launched.

---

## 4. Layouts

**Q19. Row vs Column vs Box?**

- Row: Horizontal arrangement.
- Column: Vertical arrangement.
- Box: Stacking and overlapping elements.

**Q20. Column vs LazyColumn?**

- Column composes its children as part of the layout.
- LazyColumn composes and lays out items lazily as needed.

**Q21. Why use keys in LazyColumn?**

Stable, unique keys help Compose identify items when the list changes and preserve item identity.

**Q22. What is Modifier.weight()?**

It distributes available space among children in Row or Column according to their weights.

**Q23. Arrangement vs Alignment?**

- Arrangement: Positions children along the main axis.
- Alignment: Positions children along the cross axis.

---

## 5. Performance Optimization

**Q24. What is Stability in Compose?**

Stability helps Compose determine whether inputs can change and whether a composable can safely be skipped.

**Q25. Stable vs Unstable vs Immutable?**

- Stable: Changes can be tracked predictably.
- Unstable: Compose cannot make the same guarantees.
- Immutable: Cannot change after creation.

**Q26. What is @Stable?**

An annotation that promises a type follows Compose's stability contract.

**Q27. What is @Immutable?**

An annotation that promises an object and its publicly accessible properties cannot change after construction.

**Q28. How do you optimize recomposition?**

- Use immutable data.
- Avoid unnecessary state updates.
- Use remember for expensive calculations.
- Use derivedStateOf appropriately.
- Use stable keys in LazyColumn.
- Keep composables small and focused.

**Q29. How do you identify recomposition issues?**

Use:
- Layout Inspector.
- Compose compiler stability reports.
- Android Studio Profiler.
- Compose tracing and system traces.

**Q30. Does every recomposition cause UI redraw?**

No. Compose can skip unchanged composables, and recomposition does not necessarily mean every UI element is redrawn.

---

## 6. Scenario-Based Questions

**Q31. An API is getting called multiple times during recomposition. How do you fix it?**

Use `LaunchedEffect` with appropriate keys or move the operation into ViewModel and manage it using the appropriate coroutine scope.

**Q32. You want to show a button only after scrolling. What would you use?**

Use `derivedStateOf` with `LazyListState.firstVisibleItemIndex`.

**Q33. How do you preserve a TextField value after screen rotation?**

Use `rememberSaveable` or manage the value using ViewModel and StateFlow.

**Q34. How do you register and unregister a lifecycle observer?**

Use `DisposableEffect` with `onDispose()` for cleanup.

**Q35. How do you send a Snackbar event from ViewModel to Compose?**

Use SharedFlow to communicate one-time events and collect them from a lifecycle-aware coroutine.

**Q36. How do you prevent unnecessary LazyColumn item recompositions?**

Use stable item keys, stable data models, immutable state, and avoid unnecessary state updates.

**Q37. How do you handle multiple UI states such as Loading, Success, and Error?**

Use a sealed interface or sealed class representing UI state and expose it through StateFlow.

**Q38. A composable has too many parameters. How would you improve it?**

Group related parameters into a UI state model, split responsibilities into smaller composables, and use state hoisting.

---

## 7. Most Important Comparisons

| Topics | Priority |
|---|---|
| remember vs rememberSaveable | High |
| State Hoisting vs Local State | High |
| LaunchedEffect vs DisposableEffect | High |
| StateFlow vs SharedFlow | High |
| Column vs LazyColumn | High |
| Stable vs Unstable | High |
| @Stable vs @Immutable | High |
| remember vs derivedStateOf | High |
| Composition vs Recomposition | High |
| Arrangement vs Alignment | Medium |

## 8. Quick Revision – Key Takeaways

```text
@Composable
    = Declarative UI

remember
    = Retain State During Recomposition

rememberSaveable
    = Restore Saveable State

State Hoisting
    = State Down, Events Up

derivedStateOf
    = Derived Observable State

LaunchedEffect
    = Coroutine Side Effect

DisposableEffect
    = Setup and Cleanup

SideEffect
    = After Successful Recomposition

Row
    = Horizontal Layout

Column
    = Vertical Layout

Box
    = Overlapping Layout

LazyColumn
    = Lazy Vertical List

Stability
    = Helps Compose Skip Recomposition

Modifier
    = UI Layout and Behavior
```

## 9. Interview Preparation Strategy

Before attending a Senior Android Developer interview, make sure you can:

- Explain each concept without looking at notes.
- Write a small Kotlin example.
- Explain real-world Android use cases.
- Compare similar APIs.
- Discuss performance trade-offs.
- Explain how Compose works with ViewModel, StateFlow, Hilt, and Coroutines.

**Goal:** Be able to explain each question in 1–2 minutes with a practical Kotlin example.