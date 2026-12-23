# Profile Screen – Jetpack Compose

<img src="images/Screenshot.png"
alt="Android Exponential Backoff Guide LinkedIn Post"
width="700"
/>
A simple profile form built with **Jetpack Compose** and **Material 3**. The screen displays a profile image and allows the user to enter basic profile information.

## Features

- Profile image loaded from a drawable resource
- Name input field
- Email input field with an email-optimized keyboard
- Age input field with a numeric keyboard
- Save Profile button
- UI state managed with `rememberSaveable`
- Centered layout using `Column`, `Arrangement.Center`, and `Alignment.CenterHorizontally`
- Consistent spacing using `Spacer` and `dp` padding

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Compose state: `rememberSaveable`
- Android drawable resources

## UI Structure

The screen is arranged vertically:

1. Profile image
2. Name field
3. Email field
4. Age field
5. Save Profile button

## Drawable Resource

The profile image is loaded from:

```kotlin
painterResource(R.drawable.view)
```

Make sure the image exists in the app's `res/drawable` directory and is named `view` (for example, `view.png` or `view.xml`).

## State Management

Each input uses `rememberSaveable` to hold its value across recompositions and save/restore supported UI state:

```kotlin
var name by rememberSaveable { mutableStateOf("") }
var email by rememberSaveable { mutableStateOf("") }
var age by rememberSaveable { mutableStateOf("") }
```

## Input Configuration

### Email

The email field uses an email keyboard:

```kotlin
keyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Email
)
```

### Age

The age field uses a numeric keyboard:

```kotlin
keyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Number
)
```

**Note:** `KeyboardType.Number` requests a numeric keyboard, but it does not guarantee that only digits can be entered. To enforce digits-only input, filter the value in `onValueChange`, for example:

```kotlin
onValueChange = { input ->
    if (input.all { it.isDigit() }) {
        age = input
    }
}
```

## Layout

The main `Column` fills the available screen space and centers its children:

```kotlin
Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
) {
    // Profile form content
}
```

The text fields and button use `fillMaxWidth()` with horizontal padding to provide a comfortable form layout.

## Current Limitations

- The Save Profile button does not yet perform an action.
- No input validation is implemented for name, email, or age.
- The code repeats the age field twice and binds both fields to the same `age` state. Remove one or replace the second with a separate field such as address.
- The `address` state is declared but not currently displayed.
- The unused `Placeholder` import can be removed.

## Possible Enhancements

- Add an address field and its own state variable.
- Validate required fields and email format.
- Restrict age input to digits and set a reasonable maximum length.
- Display a confirmation message after saving.
- Move state and save logic into a ViewModel.
- Add accessibility labels and UI tests.

## Usage

Call the composable from your Compose UI:

```kotlin
ProfileCompose(modifier = Modifier)
```

---

*This project is a beginner-friendly practice example for Compose layouts, text input, keyboard configuration, and state management.*
