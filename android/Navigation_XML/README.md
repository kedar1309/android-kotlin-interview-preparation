
<img src="images/AndroidNavigationComponentXML.png"
alt="AndroidNavigationComponentXML Architecture LinkedIn Post"
width="900"/>

# Android Navigation Component (XML)

## 1. What Is Android Navigation Component?

Android Navigation Component is a Jetpack library that helps manage navigation between different screens in an Android application.

It provides a structured way to navigate between:
- Activities
- Fragments
- Dialog destinations

In traditional Android development, we manually manage Fragment transactions using `FragmentManager`.

Navigation Component simplifies this process by providing:
- Navigation Graph
- NavHostFragment
- NavController
- Safe Args
- Back Stack Management
- Deep Linking
- Nested Navigation Graphs

### Why Do We Need Navigation Component?

Imagine a banking application with the following screens:

1. Login Screen
2. Home Screen
3. Account Details Screen
4. Transaction Screen
5. Profile Screen

Navigation Component helps us:
- Navigate between Fragments.
- Pass data between destinations.
- Manage the navigation back stack.
- Handle system Back button behavior.
- Support deep links.
- Define navigation flow centrally.

---

## 2. Important Components of Navigation

There are three main components to understand.

### 1. Navigation Graph

A Navigation Graph is an XML resource that defines all destinations and navigation paths in the application.

It contains:
- Starting destination.
- Available Fragments or Activities.
- Navigation actions.
- Arguments.
- Deep links.
- Animations and transitions.

File location:

```text
res/
└── navigation/
    └── nav_graph.xml
```

### 2. NavHostFragment

`NavHostFragment` is a container that displays the current destination from the navigation graph.

It hosts the Fragments defined in the graph.

Example:

```xml
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/nav_host_fragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph" />
```

Important attributes:

| Attribute | Purpose |
|---|---|
| `android:name` | Specifies NavHostFragment |
| `app:navGraph` | Connects the navigation graph |
| `app:defaultNavHost` | Makes this host handle system Back behavior |

### 3. NavController

`NavController` manages navigation between destinations.

It provides functions such as:
- `navigate()`
- `popBackStack()`
- `navigateUp()`
- `setGraph()`

Example:

```kotlin
findNavController().navigate(
    R.id.action_homeFragment_to_profileFragment
)
```

### Architecture Overview

```text
             NavController
                   |
                   |
                NavHost
                   |
                   |
              NavGraph
                   |
          -------------------
          |        |        |
         Home   Details   Profile
       Fragment Fragment Fragment
```

---

## 3. Add Navigation Dependencies

Add the following dependencies to your app-level `build.gradle.kts`.

```kotlin
dependencies {

    implementation(
        "androidx.navigation:navigation-fragment-ktx:<version>"
    )

    implementation(
        "androidx.navigation:navigation-ui-ktx:<version>"
    )
}
```

Replace `<version>` with a stable version compatible with your project.

### What Are These Dependencies?

| Dependency | Purpose |
|---|---|
| navigation-fragment-ktx | Navigation integration with Fragments |
| navigation-ui-ktx | Integration with UI components such as Toolbar and NavigationView |

If you use Safe Args, configure its Gradle plugin separately.

---

## 4. Create Navigation Graph

Let's create a simple application with two Fragments:

- HomeFragment
- ProfileFragment

### Step 1: Create Navigation Resource

Create a file:

`res/navigation/nav_graph.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>

<navigation
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/nav_graph"
    app:startDestination="@id/homeFragment">

    <fragment
        android:id="@+id/homeFragment"
        android:name="com.example.app.HomeFragment"
        android:label="Home">

        <action
            android:id="@+id/action_homeFragment_to_profileFragment"
            app:destination="@id/profileFragment" />

    </fragment>

    <fragment
        android:id="@+id/profileFragment"
        android:name="com.example.app.ProfileFragment"
        android:label="Profile" />

</navigation>
```

### Explanation

- `navigation`: Root element of the navigation graph.
- `startDestination`: First screen displayed.
- `fragment`: Defines a Fragment destination.
- `android:id`: Unique destination ID.
- `android:name`: Fragment class name.
- `action`: Defines navigation from one destination to another.
- `app:destination`: Target destination ID.

---

## 5. Add NavHostFragment to Activity

Add a NavHostFragment to your Activity layout.

`activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>

<androidx.fragment.app.FragmentContainerView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"

    android:id="@+id/nav_host_fragment"

    android:name="androidx.navigation.fragment.NavHostFragment"

    android:layout_width="match_parent"
    android:layout_height="match_parent"

    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph" />
```

Now the Activity hosts the navigation graph.

---

## 6. Navigate Between Fragments

We can navigate using the action ID defined in the navigation graph.

### HomeFragment

```kotlin
class HomeFragment : Fragment() {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.profileButton)
            .setOnClickListener {

                findNavController().navigate(
                    R.id.action_homeFragment_to_profileFragment
                )
            }
    }
}
```

### ProfileFragment

```kotlin
class ProfileFragment : Fragment() {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.backButton)
            .setOnClickListener {

                findNavController().popBackStack()
            }
    }
}
```

### Navigation Flow

```text
       Home Fragment
             |
             |
      Click Profile
             |
             v
      Profile Fragment
             |
             |
         Click Back
             |
             v
       Home Fragment
```

---

## 7. NavController Important Functions

### navigate()

Navigates to another destination.

```kotlin
findNavController().navigate(
    R.id.profileFragment
)
```

Or use an action ID:

```kotlin
findNavController().navigate(
    R.id.action_homeFragment_to_profileFragment
)
```

### popBackStack()

Removes the current destination from the back stack.

```kotlin
findNavController().popBackStack()
```

Example:

```text
Home → Profile → Settings
```

After calling `popBackStack()` from Settings:

```text
Home → Profile
```

### navigateUp()

Navigates upward in the navigation hierarchy.

```kotlin
findNavController().navigateUp()
```

### Difference

| Function | Purpose |
|---|---|
| navigate() | Navigate to another destination |
| popBackStack() | Remove the current destination |
| navigateUp() | Navigate upward in the hierarchy |

---

## 8. Passing Arguments Between Fragments

Sometimes we need to pass data from one Fragment to another.

Example:

HomeFragment → DetailsFragment

We want to pass a user ID.

### Step 1: Define Argument in Navigation Graph

```xml
<fragment
    android:id="@+id/detailsFragment"
    android:name="com.example.app.DetailsFragment"
    android:label="Details">

    <argument
        android:name="userId"
        app:argType="integer" />

</fragment>
```

### Step 2: Navigate with Argument

Without Safe Args:

```kotlin
val bundle = Bundle().apply {
    putInt("userId", 101)
}

findNavController().navigate(
    R.id.detailsFragment,
    bundle
)
```

### Step 3: Receive Argument

```kotlin
class DetailsFragment : Fragment() {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val userId = arguments?.getInt("userId") ?: 0

        println("User ID: $userId")
    }
}
```

**Output:**

```text
User ID: 101
```

### Important Points

- Arguments are declared in the navigation graph.
- Arguments can have types such as String, Int, Boolean, and supported Parcelable or Serializable types.
- Use default values or nullable arguments when appropriate.
- Avoid passing large objects between Fragments.
- Prefer passing an ID and loading data from a Repository or ViewModel.

---

## 9. Safe Args

Safe Args is a Gradle plugin that generates type-safe classes for navigation and argument passing.

Without Safe Args, we manually create Bundles and use String keys.

This can cause:
- Typing mistakes.
- Incorrect argument types.
- Runtime errors.
- Difficult refactoring.

Safe Args helps reduce these problems.

### Step 1: Configure Safe Args Plugin

In the project-level Gradle configuration, add the Safe Args plugin:

```kotlin
plugins {
    id("androidx.navigation.safeargs.kotlin") version "<version>" apply false
}
```

Apply it in the app-level `build.gradle.kts`:

```kotlin
plugins {
    id("androidx.navigation.safeargs.kotlin")
}
```

Use a version compatible with your Navigation library.

### Step 2: Define Argument

```xml
<fragment
    android:id="@+id/detailsFragment"
    android:name="com.example.app.DetailsFragment"
    android:label="Details">

    <argument
        android:name="userId"
        app:argType="integer" />

</fragment>
```

### Step 3: Navigate Using Generated Directions

```kotlin
val action =
    HomeFragmentDirections
        .actionHomeFragmentToDetailsFragment(userId = 101)

findNavController().navigate(action)
```

### Step 4: Receive Using Generated Args

```kotlin
class DetailsFragment : Fragment() {

    private val args: DetailsFragmentArgs by navArgs()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val userId = args.userId

        println(userId)
    }
}
```

### Benefits of Safe Args

- Compile-time type checking.
- Automatically generated navigation directions.
- Safer argument passing.
- Reduced manual Bundle handling.
- Easier refactoring.

---

## 10. Back Stack Management

Navigation Component maintains a back stack of destinations.

Example:

```text
Login → Home → Details → Profile
```

The stack looks like:

```text
Top
 |
 Profile
 Details
 Home
 Login
 |
Bottom
```

When the user presses Back:

```text
Login → Home → Details
```

Profile is removed.

### Using popUpTo()

Sometimes we want to remove previous destinations.

Example:

After successful login, we navigate to Home and don't want the user to return to Login by pressing Back.

```kotlin
findNavController().navigate(
    R.id.homeFragment,
    null,
    navOptions {
        popUpTo(R.id.loginFragment) {
            inclusive = true
        }
    }
)
```

Here:
- `popUpTo()` removes destinations up to Login.
- `inclusive = true` also removes Login.

### Understanding inclusive

| Value | Behavior |
|---|---|
| inclusive = false | Keeps the specified destination |
| inclusive = true | Removes the specified destination too |

### Using launchSingleTop

```kotlin
findNavController().navigate(
    R.id.homeFragment,
    null,
    navOptions {
        launchSingleTop = true
    }
)
```

This avoids adding another copy of the same destination when it is already at the top of the back stack.

---

## 11. Nested Navigation Graphs

In large applications, we may have different navigation flows.

Example:

- Authentication Flow
- Main Application Flow
- Settings Flow

Instead of keeping everything in one graph, we can create nested navigation graphs.

### Example

```xml
<navigation
    android:id="@+id/auth_graph"
    app:startDestination="@id/loginFragment">

    <fragment
        android:id="@+id/loginFragment"
        android:name="com.example.app.LoginFragment" />

    <fragment
        android:id="@+id/registerFragment"
        android:name="com.example.app.RegisterFragment" />

</navigation>
```

The main graph can include the nested graph:

```xml
<include app:graph="@navigation/auth_graph" />
```

### Benefits

- Better organization.
- Separation of authentication and application flows.
- Easier maintenance.
- Reusable navigation flows.
- Better support for large applications.

---

## 12. Deep Linking

A deep link allows an external URL or intent to open a specific destination inside the application.

Example:

```text
https://example.com/profile/101
```

We want this