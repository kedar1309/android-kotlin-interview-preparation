# Jetpack Compose and XML Interoperability



<img src="images/XML.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>


Android supports using traditional XML-based Views and Jetpack Compose together. This is helpful when adding Compose to an existing Android application or migrating screens gradually instead of rewriting the entire UI at once.

There are two main approaches:

| Integration | API | Direction |
|---|---|---|
| XML/View inside Compose | `AndroidView` | Compose → XML/View |
| Compose inside XML | `ComposeView` | XML → Compose |

## Table of Contents

- [1. Render XML Layout Inside Compose](#1-render-xml-layout-inside-compose)
  - [Create the XML Layout](#step-1-create-the-xml-layout)
  - [Embed XML in Compose](#step-2-render-xml-in-compose)
  - [How AndroidView Works](#how-it-works)
- [2. Render Compose Inside XML](#2-render-compose-inside-xml)
  - [Add ComposeView to XML](#step-1-add-composeview-to-xml)
  - [Set Compose Content in Activity](#step-2-set-compose-content-from-activity)
  - [Create a Compose Component](#step-3-create-a-compose-component)
- [3. Comparison](#3-architecture-comparison)
- [4. Interview Question](#4-android-interview-question)
- [5. Key Takeaways](#5-key-takeaways)

## 1. Render XML Layout Inside Compose

Use `AndroidView` when you want to display a traditional Android View or inflate an XML layout within a Compose screen.

### Step 1: Create the XML Layout

Create `res/layout/view_legacy_profile.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="16dp"
    android:background="#EEEEEE">

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Legacy XML Profile"
        android:textSize="20sp"
        android:textStyle="bold"/>

    <Button
        android:id="@+id/btnClick"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Click XML Button"/>

</LinearLayout>
```

### Step 2: Render XML in Compose

```kotlin
@Composable
fun LegacyXmlScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Compose Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        AndroidView(
            factory = { context ->
                val view = LayoutInflater
                    .from(context)
                    .inflate(
                        R.layout.view_legacy_profile,
                        null,
                        false
                    )

                val button = view.findViewById<Button>(
                    R.id.btnClick
                )

                button.setOnClickListener {
                    Toast.makeText(
                        context,
                        "XML Button Clicked!",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                view
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

### How AndroidView Works

- `AndroidView` embeds a traditional Android View inside Compose.
- `factory` creates the View instance.
- `LayoutInflater` converts the XML layout into a View hierarchy.
- `findViewById()` accesses views defined in the XML.
- Existing View listeners, such as `setOnClickListener`, continue to work.
- Use the `update` parameter when the embedded View needs to be updated in response to Compose state changes.

Example with an update block:

```kotlin
@Composable
fun XmlTextViewInCompose(message: String) {
    AndroidView(
        factory = { context ->
            TextView(context)
        },
        update = { textView ->
            textView.text = message
        }
    )
}
```

## 2. Render Compose Inside XML

Use `ComposeView` when your Activity or Fragment uses XML layouts but you want to introduce a Compose UI component.

### Step 1: Add ComposeView to XML

Create `res/layout/activity_main.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/tvLegacy"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Traditional XML TextView"
        android:textSize="22sp"/>

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/composeView"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"/>

</LinearLayout>
```

### Step 2: Set Compose Content From Activity

```kotlin
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val composeView = findViewById<ComposeView>(
            R.id.composeView
        )

        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy
                .DisposeOnViewTreeLifecycleDestroyed
        )

        composeView.setContent {
            MaterialTheme {
                ComposeProfileCard()
            }
        }
    }
}
```

**Why set a ViewCompositionStrategy?**

It controls when the Compose composition is disposed. `DisposeOnViewTreeLifecycleDestroyed` is a commonly used strategy for Activity or Fragment view lifecycles, helping prevent the composition from outliving its UI owner.

### Step 3: Create a Compose Component

```kotlin
@Composable
fun ComposeProfileCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Jetpack Compose Profile",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("This UI is rendered inside XML.")

            Button(
                onClick = {
                    // Handle click
                }
            ) {
                Text("Compose Button")
            }
        }
    }
}
```

**Result:** The screen contains a traditional XML `TextView` followed by a Compose `Card` with a Compose `Button`.

## 3. Architecture Comparison

| Feature | `AndroidView` | `ComposeView` |
|---|---|---|
| Integration direction | Compose hosts a View | XML hosts Compose |
| Used in | `@Composable` function | XML layout |
| Inflates XML | Can use `LayoutInflater` | Not required |
| UI authoring | Traditional Android Views | Jetpack Compose |
| Typical use | Reuse legacy custom Views | Migrate XML screens gradually |

### Related API: AndroidViewBinding

If your project uses View Binding, `AndroidViewBinding` can inflate and embed a generated binding for an XML layout inside Compose.

Conceptually:

```kotlin
@Composable
fun LegacyLayoutWithViewBinding() {
    AndroidViewBinding(
        factory = { inflater, parent, attachToParent ->
            ViewLegacyProfileBinding.inflate(
                inflater,
                parent,
                attachToParent
            )
        }
    )
}
```

This requires View Binding to be enabled and the generated binding class to exist. The exact binding class name depends on your XML filename.

## 4. Android Interview Question

### Q: How do you integrate Jetpack Compose with the existing Android View system?

**Answer:**

Jetpack Compose provides interoperability APIs that allow Compose UI and traditional Android Views to coexist.

- `AndroidView` embeds a traditional Android View inside a Compose UI.
- `ComposeView` embeds Compose UI inside an existing XML layout.
- `AndroidViewBinding` can inflate an XML layout using View Binding inside Compose.

This supports incremental migration of legacy Android applications without rewriting the entire UI.

### Follow-up: When would you use each API?

- Use `AndroidView` to reuse an existing custom View, map, web view, or legacy XML layout in Compose.
- Use `ComposeView` to introduce a Compose widget or screen section into an XML-based Activity or Fragment.
- Use `AndroidViewBinding` when embedding an XML layout through View Binding in Compose.

## 5. Key Takeaways

- Compose inside XML → **`ComposeView`**
- XML/View inside Compose → **`AndroidView`**
- XML with View Binding inside Compose → **`AndroidViewBinding`**
- Set an appropriate `ViewCompositionStrategy` for lifecycle-aware disposal.
- Hybrid UI enables gradual migration from the traditional View system to Compose.

---

**Happy Composing!** 🚀
