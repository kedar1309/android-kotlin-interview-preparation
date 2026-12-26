# Jetpack Compose – Common UI Components


<img src="images/JetpackCompose.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

<img src="images/Jetpack.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"/>

A beginner-friendly guide to frequently used Jetpack Compose UI components, with explanations and Kotlin examples.

## Table of Contents

- [Overview](#overview)
- [Layout Components](#layout-components)
  - [Column](#column)
  - [Row](#row)
  - [LazyColumn](#lazycolumn)
- [Input Components](#input-components)
  - [TextField](#textfield)
  - [OutlinedTextField](#outlinedtextfield)
  - [Password Field](#password-field)
- [Selection Components](#selection-components)
  - [Checkbox](#checkbox)
  - [RadioButton](#radiobutton)
  - [Switch](#switch)
- [Button Components](#button-components)
  - [Filled Button](#filled-button)
  - [Outlined Button](#outlined-button)
  - [Text Button](#text-button)
- [Complete Sample Screen](#complete-sample-screen)
- [Key Compose Concepts](#key-compose-concepts)

## Overview

Jetpack Compose is Android's modern declarative UI toolkit. Instead of building UI views imperatively, you describe the UI based on state. When observed state changes, Compose automatically recomposes the affected UI.

This README covers common layout, input, selection, and button components.

## Layout Components

### Column

**Purpose:** Arranges child composables vertically, from top to bottom.

```kotlin
Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.Start
) {
    Text("First item")
    Text("Second item")
    Text("Third item")
}
```

**Useful parameters**
- `verticalArrangement`: controls spacing and vertical placement.
- `horizontalAlignment`: aligns children horizontally.
- `modifier`: controls size, padding, background, and more.

### Row

**Purpose:** Arranges child composables horizontally, from start to end.

```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
) {
    Text("Left")
    Text("Center")
    Text("Right")
}
```

**Useful parameters**
- `horizontalArrangement`: controls horizontal spacing and placement.
- `verticalAlignment`: aligns children vertically.
- `Modifier.weight(1f)`: lets a child occupy a proportional share of available space.

### LazyColumn

**Purpose:** Displays a vertically scrollable list while composing and laying out only the visible items and nearby content. This makes it suitable for long or dynamic lists.

```kotlin
val names = listOf("Android", "Kotlin", "Compose")

LazyColumn(
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    items(names) { name ->
        Text(
            text = name,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        )
    }
}
```

For lists of objects, provide stable keys when possible:

```kotlin
LazyColumn {
    items(
        items = users,
        key = { user -> user.id }
    ) { user ->
        Text(user.name)
    }
}
```

> **Tip:** Avoid placing a same-direction scrolling `LazyColumn` inside another vertical scrolling container unless you intentionally manage the nested scrolling and sizing.

## Input Components

### TextField

**Purpose:** Provides a filled text input field.

```kotlin
var name by remember { mutableStateOf("") }

TextField(
    value = name,
    onValueChange = { name = it },
    label = { Text("Name") },
    placeholder = { Text("Enter your name") },
    singleLine = true
)
```

- `value`: current text.
- `onValueChange`: callback when the text changes.
- `label`: label displayed by the field.
- `placeholder`: hint shown when the field is empty.

### OutlinedTextField

**Purpose:** Provides a text input field with an outlined border.

```kotlin
var email by remember { mutableStateOf("") }

OutlinedTextField(
    value = email,
    onValueChange = { email = it },
    label = { Text("Email") },
    placeholder = { Text("name@example.com") },
    singleLine = true
)
```

It supports many of the same parameters as `TextField`, including validation-related visuals such as `isError`.

### Password Field

**Purpose:** Accepts password text while visually masking the characters.

```kotlin
var password by remember { mutableStateOf("") }
var showPassword by remember { mutableStateOf(false) }

OutlinedTextField(
    value = password,
    onValueChange = { password = it },
    label = { Text("Password") },
    singleLine = true,
    visualTransformation = if (showPassword) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    },
    trailingIcon = {
        TextButton(
            onClick = { showPassword = !showPassword }
        ) {
            Text(if (showPassword) "Hide" else "Show")
        }
    }
)
```

`PasswordVisualTransformation()` masks the characters on screen. It is a visual treatment, not encryption or secure storage.

## Selection Components

### Checkbox

**Purpose:** Allows an independent option to be checked or unchecked. Multiple checkboxes can be selected.

```kotlin
var accepted by remember { mutableStateOf(false) }

Row(verticalAlignment = Alignment.CenterVertically) {
    Checkbox(
        checked = accepted,
        onCheckedChange = { accepted = it }
    )
    Text("Accept terms and conditions")
}
```

### RadioButton

**Purpose:** Lets the user select one option from a group. The selected option is usually managed by shared state.

```kotlin
var selectedGender by remember { mutableStateOf("Male") }
val options = listOf("Male", "Female", "Other")

Column {
    options.forEach { option ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = selectedGender == option,
                onClick = { selectedGender = option }
            )
            Text(option)
        }
    }
}
```

### Switch

**Purpose:** Toggles a setting between on and off, such as notifications.

```kotlin
var notificationsEnabled by remember {
    mutableStateOf(false)
}

Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
) {
    Text("Enable notifications")
    Switch(
        checked = notificationsEnabled,
        onCheckedChange = { notificationsEnabled = it }
    )
}
```

## Button Components

### Filled Button

**Purpose:** A high-emphasis button for the primary action on a screen.

```kotlin
Button(
    onClick = { /* Submit form */ }
) {
    Text("Submit")
}
```

### Outlined Button

**Purpose:** A secondary action with a visible outline.

```kotlin
OutlinedButton(
    onClick = { /* Cancel action */ }
) {
    Text("Cancel")
}
```

### Text Button

**Purpose:** A low-emphasis action, often used for less prominent actions or links.

```kotlin
TextButton(
    onClick = { /* Show details */ }
) {
    Text("Learn more")
}
```

## Complete Sample Screen

This sample combines the components above into one scrollable screen.

```kotlin
package com.example.composecomponents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ComposeComponentsScreen()
            }
        }
    }
}

@Composable
fun ComposeComponentsScreen() {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var accepted by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("Male") }
    var notificationsEnabled by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Ready") }

    val componentNames = listOf(
        "Column", "Row", "LazyColumn", "TextField",
        "OutlinedTextField", "Password Field", "Checkbox",
        "RadioButton", "Switch", "Filled Button",
        "Outlined Button", "Text Button"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Compose Components Demo",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Column", style = MaterialTheme.typography.titleMedium)
                    Text("Arranges items vertically")
                    Text("First item")
                    Text("Second item")
                }
            }

            item {
                Column {
                    Text("Row", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Left")
                        Text("Center")
                        Text("Right")
                    }
                }
            }

            item {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    placeholder = { Text("name@example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Hide" else "Show")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = accepted,
                        onCheckedChange = { accepted = it }
                    )
                    Text("Accept terms and conditions")
                }
            }

            item {
                Column {
                    Text("RadioButton", style = MaterialTheme.typography.titleMedium)
                    listOf("Male", "Female", "Other").forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedGender == option,
                                onClick = { selectedGender = option }
                            )
                            Text(option)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable notifications")
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                }
            }

            item {
                Button(
                    onClick = { message = "Submitted: $name" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit")
                }
            }

            item {
                OutlinedButton(
                    onClick = { message = "Cancelled" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }

            item {
                TextButton(
                    onClick = { message = "Learn more clicked" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Learn more")
                }
            }

            item {
                Text(message, style = MaterialTheme.typography.bodyLarge)
            }

            item {
                Text("LazyColumn List", style = MaterialTheme.typography.titleMedium)
            }

            items(componentNames) { component ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(component)
                    Text(
                        "Compose",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
```

## Key Compose Concepts

### State and Recomposition

```kotlin
var count by remember { mutableStateOf(0) }

Button(onClick = { count++ }) {
    Text("Count: $count")
}
```

- `remember` keeps a value across recompositions while the composable remains in the composition.
- `mutableStateOf` creates observable Compose state.
- Changing the state triggers recomposition of UI that reads it.
- `by` is Kotlin property delegation syntax that simplifies reading and writing state.

### Component Comparison

| Component | Arrangement / Behavior | Typical Use |
|---|---|---|
| `Column` | Vertical | Form, screen sections |
| `Row` | Horizontal | Toolbar, label + control |
| `LazyColumn` | Scrollable vertical list | Feed, settings, long lists |
| `TextField` | Filled input | Search, name |
| `OutlinedTextField` | Outlined input | Form fields |
| `Checkbox` | Independent selection | Accept terms, filters |
| `RadioButton` | Single choice in a group | Gender, one-of-many options |
| `Switch` | On/off state | Notifications, preferences |
| `Button` | Filled primary action | Submit, Save |
| `OutlinedButton` | Secondary outlined action | Cancel, Back |
| `TextButton` | Low-emphasis action | Learn more, inline action |

## Requirements

Use a Compose-enabled Android project with Material 3 and the Activity Compose dependency. If your project uses the Compose BOM, dependencies can be declared without individual versions:

```kotlin
implementation(platform("androidx.compose:compose-bom:<your-bom-version>"))
implementation("androidx.activity:activity-compose")
implementation("androidx.compose.material3:material3")
```

Replace `<your-bom-version>` with the BOM version configured for your project.

---

**Happy Composing!** 🚀
