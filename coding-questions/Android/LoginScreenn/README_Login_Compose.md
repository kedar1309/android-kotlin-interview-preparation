# Jetpack Compose Login Screen

<img src="images/Login.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="900"
height ="500"/>


A simple login screen built with **Jetpack Compose** and **Material 3**. It demonstrates a centered layout, a drawable image, stateful text fields, password masking, and a login button.

## Features

- Centers the login form vertically and horizontally.
- Displays a logo from Android drawable resources.
- Uses `rememberSaveable` to preserve username and password field state across configuration changes.
- Uses `OutlinedTextField` for username and password input.
- Masks password characters with `PasswordVisualTransformation`.
- Uses a full-width Login button with horizontal padding.

## Screen Structure

```text
Column (fills available screen, content centered)
├── Image (100 dp × 100 dp logo)
├── Username OutlinedTextField
├── Spacer (25 dp)
├── Password OutlinedTextField
├── Spacer (25 dp)
└── Login Button
```

## Add the Image Resource

Place the logo image in the app's drawable resource folder:

```text
app/src/main/res/drawable/view.png
```

The code refers to this image as `R.drawable.view`. If your image has a different filename, update the resource reference. Use a lowercase filename with underscores if needed, for example `login_logo.png` → `R.drawable.login_logo`.

## Kotlin Code

```kotlin
package com.example.testcomposeapplication.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.testcomposeapplication.R

@Composable
fun LoginCompose(modifier: Modifier = Modifier) {
    var username by rememberSaveable {
        mutableStateOf("")
    }
    var password by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(100.dp),
            painter = painterResource(R.drawable.view),
            contentDescription = "Logo image",
            contentScale = ContentScale.Fit
        )

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp),
            value = username,
            onValueChange = { username = it },
            placeholder = { Text(text = "Enter username") }
        )

        Spacer(modifier = Modifier.padding(top = 25.dp))

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp),
            value = password,
            onValueChange = { password = it },
            placeholder = { Text(text = "Enter password") },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.padding(top = 25.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp),
            onClick = {
                // Add login action here
            }
        ) {
            Text(text = "Login")
        }
    }
}
```

## How It Works

| Compose API | Purpose |
|---|---|
| `Column` | Arranges the image, fields, and button vertically |
| `fillMaxSize()` | Makes the Column occupy the available screen space |
| `Arrangement.Center` | Centers the children vertically in the Column |
| `Alignment.CenterHorizontally` | Centers children horizontally |
| `Image` | Displays the logo |
| `painterResource()` | Loads an image from `res/drawable` |
| `ContentScale.Fit` | Fits the image while preserving its aspect ratio |
| `rememberSaveable` | Retains simple UI state across recreation, such as rotation |
| `PasswordVisualTransformation()` | Displays password characters in masked form |
| `Spacer` | Adds vertical space between elements |

## Important Notes

- `Arrangement.Center` can center content only when the parent has available space; `fillMaxSize()` provides that space.
- The `modifier` parameter is applied to the root `Column`, allowing callers to control layout.
- `Spacer(Modifier.padding(top = 25.dp))` works as spacing, though `Spacer(Modifier.height(25.dp))` is a more direct way to express a fixed height.
- This is a UI example only. Add input validation, authentication, loading/error state, and secure credential handling for a real login flow.

## Example Usage

```kotlin
LoginCompose()
```

Or pass a modifier from the caller:

```kotlin
LoginCompose(
    modifier = Modifier.fillMaxSize()
)
```
