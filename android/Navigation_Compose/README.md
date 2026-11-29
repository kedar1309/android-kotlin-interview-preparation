<img src="images/JetpackComposeNavigation.png"
alt="JetpackComposeNavigation Architecture LinkedIn Post"
width="900"/> 

# Jetpack Compose Navigation

## 1. What Is Navigation Compose?

Navigation Compose is a Jetpack library that helps us navigate between different screens (Composable functions) in an Android application.

It provides a declarative way to manage navigation without using XML navigation graphs.

In traditional Android development, we commonly use:
- Activities
- Fragments
- Navigation Component with XML navigation graphs

With Jetpack Compose, we can navigate directly between Composable destinations.

### Why Do We Need Navigation Compose?

Imagine a banking application with these screens:

1. Login Screen
2. Home Screen
3. Account Details Screen
4. Transaction Screen
5. Profile Screen

Navigation Compose helps us:
- Navigate between screens.
- Pass data between screens.
- Manage the navigation back stack.
- Handle back navigation.
- Support deep links.
- Maintain a structured navigation flow.

---

## 2. Important Navigation Components

Navigation Compose mainly uses four important concepts.

### 1. NavController

`NavController` is responsible for managing navigation between destinations.

It provides functions such as:

- `navigate()`
- `popBackStack()`
- `navigateUp()`
- `popUpTo()`

Example:

```kotlin
val navController = rememberNavController()

navController.navigate("home")
```

### 2. NavHost

`NavHost` is a container that displays the current destination based on the navigation state.

It connects the `NavController` with the navigation graph.

Example:

```kotlin
NavHost(
    navController = navController,
    startDestination = "home"
) {
    composable("home") {
        HomeScreen()
    }

    composable("profile") {
        ProfileScreen()
    }
}
```

### 3. NavGraph

A navigation graph defines all available destinations and the navigation paths between them.

It describes:
- Starting destination.
- Available screens.
- Navigation routes.
- Arguments.
- Deep links.

In Navigation Compose, the graph is commonly declared inside `NavHost`.

### 4. Composable Destination

A destination represents a screen or navigation endpoint.

Each destination is defined using `composable()`.

Example:

```kotlin
composable("home") {
    HomeScreen()
}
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
          ---------------------
          |         |         |
        Home     Details    Profile
       Screen     Screen     Screen
```

---

## 3. Add Navigation Compose Dependency

Add the Navigation Compose dependency to your app-level `build.gradle.kts`.

```kotlin
dependencies {
    implementation(
        "androidx.navigation:navigation-compose:<version>"
    )
}
```

Replace `<version>` with the stable version compatible with your project.

---

## 4. Basic Navigation Implementation

Let's create a simple application with two screens:

- Home Screen
- Profile Screen

### Step 1: Create NavController

```kotlin
@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(navController)
        }

        composable("profile") {
            ProfileScreen(navController)
        }
    }
}
```

### Step 2: Create Home Screen

```kotlin
@Composable
fun HomeScreen(
    navController: NavController
) {

    Column {

        Text(text = "Home Screen")

        Button(
            onClick = {
                navController.navigate("profile")
            }
        ) {
            Text("Go to Profile")
        }
    }
}
```

### Step 3: Create Profile Screen

```kotlin
@Composable
fun ProfileScreen(
    navController: NavController
) {

    Column {

        Text(text = "Profile Screen")

        Button(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("Go Back")
        }
    }
}
```

### Navigation Flow

```text
       Home Screen
            |
            |
      Click Profile
            |
            v
      Profile Screen
            |
            |
       Click Back
            |
            v
       Home Screen
```

---

## 5. Understanding navigate() and popBackStack()

These are two commonly used navigation functions.

### navigate()

Used to move from the current destination to another destination.

```kotlin
navController.navigate("profile")
```

When called, the new destination is added to the navigation back stack, subject to navigation options.

### popBackStack()

Removes the current destination from the back stack and returns to the previous destination.

```kotlin
navController.popBackStack()
```

Example:

```text
Home → Profile → Settings
```

Calling `popBackStack()` from Settings:

```text
Home → Profile
```

Calling it again:

```text
Home
```

### navigateUp()

Moves upward in the navigation hierarchy, typically returning to the previous destination when one exists.

```kotlin
navController.navigateUp()
```

### Difference

| Function | Purpose |
|---|---|
| navigate() | Navigate to another destination |
| popBackStack() | Remove the current destination |
| navigateUp() | Navigate upward in the app hierarchy |

---

## 6. Passing Arguments Between Screens

Sometimes we need to pass data from one screen to another.

Example:

Home Screen → Details Screen

We want to pass a user ID to the Details Screen.

### Step 1: Define Route with Argument

```kotlin
NavHost(
    navController = navController,
    startDestination = "home"
) {

    composable("home") {
        HomeScreen(navController)
    }

    composable(
        route = "details/{userId}",
        arguments = listOf(
            navArgument("userId") {
                type = NavType.IntType
            }
        )
    ) { backStackEntry ->

        val userId =
            backStackEntry.arguments?.getInt("userId") ?: 0

        DetailsScreen(userId)
    }
}
```

### Step 2: Navigate with Argument

```kotlin
Button(
    onClick = {
        navController.navigate("details/101")
    }
) {
    Text("View Details")
}
```

### Step 3: Receive Argument

```kotlin
@Composable
fun DetailsScreen(userId: Int) {

    Text(
        text = "User ID: $userId"
    )
}
```

**Output:**

```text
User ID: 101
```

### How It Works

```text
Home Screen
     |
     |
navigate("details/101")
     |
     v
Details Destination
     |
     |
Extract userId
     |
     v
DetailsScreen(userId = 101)
```

### Important Points

- Use route arguments to pass small navigation-related data.
- Use the appropriate `NavType`.
- Avoid passing large objects through navigation arguments.
- For large data, pass an ID and load the actual object from a Repository or ViewModel.

---

## 7. Passing String Arguments

We can also pass String values.

```kotlin
composable(
    route = "profile/{userName}",
    arguments = listOf(
        navArgument("userName") {
            type = NavType.StringType
        }
    )
) { backStackEntry ->

    val userName =
        backStackEntry.arguments?.getString("userName")

    ProfileScreen(userName.orEmpty())
}
```

Navigate:

```kotlin
navController.navigate("profile/Kedar")
```

**Important:** If a string contains special characters such as `/`, use proper URI encoding or a safer navigation argument approach.

---

## 8. Back Stack Management

Navigation Compose maintains a back stack of destinations.

Example:

```text
Login → Home → Details → Profile
```

The back stack looks like:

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

Profile is removed from the stack.

### Using popUpTo()

Sometimes we want to remove previous destinations from the back stack.

Example:

After login, we navigate to Home and don't want the user to return to Login by pressing Back.

```kotlin
navController.navigate("home") {

    popUpTo("login") {
        inclusive = true
    }
}
```

Here:
- `popUpTo("login")` removes destinations up to Login.
- `inclusive = true` also removes Login.

### Understanding inclusive

| Value | Behavior |
|---|---|
| `inclusive = false` | Keeps the specified destination |
| `inclusive = true` | Removes the specified destination too |

### Using launchSingleTop

```kotlin
navController.navigate("home") {
    launchSingleTop = true
}
```

This prevents another copy of the same destination from being added when it is already at the top of the back stack.

### Using saveState and restoreState

These options are useful when implementing bottom navigation and preserving destination state.

```kotlin
navController.navigate("home") {

    popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
    }

    launchSingleTop = true

    restoreState = true
}
```

This pattern is commonly used when switching between top-level destinations.

---

## 9. Navigation with Bottom Navigation

Consider a banking application with three main sections:

- Home
- Accounts
- Profile

We can use Navigation Compose with a bottom navigation bar.

### Example

```kotlin
@Composable
fun MainScreen() {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {

            NavigationBar {

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("home")
                    },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("accounts")
                    },
                    icon = {
                        Icon(
                            Icons.Default.AccountBalance,
                            contentDescription = "Accounts"
                        )
                    },
                    label = {
                        Text("Accounts")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("profile")
                    },
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = {
                        Text("Profile")
                    }
                )
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {

            composable("home") {
                HomeScreen(navController)
            }

            composable("accounts") {
                AccountsScreen()
            }

            composable("profile") {
                ProfileScreen(navController)
            }
        }
    }
}
```

**Note:** In a production implementation, calculate the selected state from the current destination instead of hardcoding `selected = false`. Also apply the same top-level navigation options to preserve state and avoid duplicate destinations.

---

## 10. Type-Safe Navigation

Traditional navigation often uses String routes:

```kotlin
navController.navigate("details/101")
```

String-based navigation has some disadvantages:
- Typing mistakes can cause runtime errors.
- Route names are repeated in multiple places.
- Arguments require manual parsing.
- Refactoring is harder.

Modern Navigation Compose supports type-safe routes using Kotlin serialization.

### Step 1: Add Dependencies

```kotlin
plugins {
    kotlin("plugin.serialization") version "<kotlin-version>"
}

dependencies {
    implementation(
        "androidx.navigation:navigation-compose:<version>"
    )

    implementation(
        "org.jetbrains.kotlinx:kotlinx-serialization-json:<version>"
    )
}
```

Use compatible versions for your Kotlin and Navigation setup.

### Step 2: Define Routes

```kotlin
@Serializable
data object Home

@Serializable
data class Details(
    val userId: Int
)

@Serializable
data object Profile
```

### Step 3: Define NavHost

```kotlin
@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Home
    ) {

        composable<Home> {
            HomeScreen(
                onNavigateToDetails = {
                    navController.navigate(
                        Details(userId = 101)
                    )
                }
            )
        }

        composable<Details> { backStackEntry ->

            val route = backStackEntry.toRoute<Details>()

            DetailsScreen(
                userId = route.userId
            )
        }

        composable<Profile> {
            ProfileScreen()
        }
    }
}
```

### Benefits of Type-Safe Navigation

- Compile-time route and argument checking.
- Less manual String handling.
- Better refactoring support.
- Clearer navigation contracts.
- Easier maintenance in large applications.

---

## 11. Deep Linking in Navigation Compose

A deep link allows an external URL or intent to open a specific destination inside the application.

Example:

```text
https://example.com/profile/101
```

We want this URL to open the Profile screen for user 101.

### Example

```kotlin
composable(
    route = "profile/{userId}",
    arguments = listOf(
        navArgument("userId") {
            type = NavType.IntType
        }
    ),
    deepLinks = listOf(
        navDeepLink {
            uriPattern = "https://example.com/profile/{userId}"
        }
    )
) { backStackEntry ->

    val userId =
        backStackEntry.arguments?.getInt("userId") ?: 0

    ProfileScreen(userId)
}
```

For external apps to open the link, configure the appropriate intent filter in the Android manifest. For verified App Links, also configure the domain association.

---

## 12. Navigation Compose with MVVM Architecture

In a clean Android architecture, navigation should be separated from business logic.

A recommended approach:

- UI displays the screen.
- ViewModel manages screen state and business interactions.
- Navigation callbacks communicate navigation events to the UI.
- NavController performs actual navigation.

### Example

```kotlin
@Composable
fun HomeScreen(
    onNavigateToProfile: () -> Unit
) {

    Button(
        onClick = onNavigateToProfile
    ) {
        Text("Go to Profile")
    }
}
```

Navigation host:

```kotlin
composable("home") {

    HomeScreen(
        onNavigateToProfile = {
            navController.navigate("profile")
        }
    )
}
```

### Why Use Callbacks Instead of Passing NavController Everywhere?

Passing `NavController` to every screen tightly couples UI components to the navigation framework.

Using callbacks:
- Makes Composables easier to test.
- Improves reusability.
- Separates UI from navigation implementation.
- Keeps navigation decisions in the navigation host.

For complex applications, ViewModels can expose navigation events through a suitable event mechanism. The UI layer should collect those events and perform navigation.

---

## 13. Navigation Compose Best Practices

1. Use a centralized navigation graph.
2. Prefer type-safe routes for modern applications.
3. Avoid passing large objects between destinations.
4. Pass IDs and retrieve data through repositories.
5. Use `popUpTo()` to manage the back stack after login or logout.
6. Use `launchSingleTop` for top-level destinations where appropriate.
7. Preserve state when switching bottom navigation destinations.
8. Avoid passing `NavController` deep into the UI hierarchy.
9. Keep business logic out of navigation code.
10. Test important navigation flows.
11. Handle deep links and external entry points carefully.
12. Use appropriate navigation patterns for nested graphs and multi-module applications.

---

## 14. Navigation Compose vs Fragment Navigation

| Feature | Fragment Navigation | Navigation Compose |
|---|---|---|
| UI technology | XML and Fragments | Composable functions |
| Navigation graph | XML or Kotlin DSL | Kotlin DSL |
| Controller | NavController | NavController |
| Destination | Fragment | Composable |
| UI lifecycle | Fragment lifecycle | Composition and lifecycle |
| Argument passing | Safe Args or Bundle | Nav arguments or type-safe routes |
| UI integration | Fragment-based | Compose-native |
| Best suited for | Fragment-based apps | Compose applications |

Both use the Jetpack Navigation architecture, but their destination types and UI integration differ.

---

## 15. Common Interview Questions and Answers

### Q1. What is Navigation Compose?

Navigation Compose is a Jetpack library that manages navigation between Composable destinations in a declarative way.

### Q2. What is NavController?

NavController manages navigation between destinations and maintains the navigation back stack.

### Q3. What is NavHost?

NavHost is a container that displays the current destination based on the NavController and navigation graph.

### Q4. What is NavGraph?

NavGraph defines the application's navigation destinations, starting destination, and navigation structure.

### Q5. What is the difference between navigate() and popBackStack()?

`navigate()` moves to another destination. `popBackStack()` removes the current destination and returns to the previous one.

### Q6. How do you pass data between Compose screens?

Use navigation arguments. For larger objects, pass a unique identifier and retrieve the object from a repository or ViewModel.

### Q7. What is popUpTo()?

`popUpTo()` removes destinations from the back stack up to a specified destination.

### Q8. What is launchSingleTop?

It prevents a duplicate destination from being added when that destination is already at the top of the back stack.

### Q9. What is deep linking?

Deep linking allows an external URL or intent to navigate directly to a specific destination inside the application.

### Q10. What is type-safe navigation?

Type-safe navigation uses Kotlin serialization-based route types instead of manually constructed String routes. It provides stronger compile-time checking of routes and arguments.

### Q11. Why should we avoid passing large objects between screens?

Large objects increase serialization and lifecycle complexity. Passing an identifier and retrieving the data from a repository is generally safer and easier to maintain.

### Q12. Why use callbacks instead of passing NavController to every screen?

Callbacks reduce coupling between UI components and the navigation framework, improving reusability and testability.

### Q13. How do you handle bottom navigation?

Use a shared NavController, top-level destinations, `NavigationBar`, and appropriate back-stack options such as `saveState`, `restoreState`, and `launchSingleTop`.

### Q14. How do you prevent users from returning to Login after successful login?

Use `popUpTo("login") { inclusive = true }` when navigating to Home.

### Q15. How do you test Navigation Compose?

Use Compose UI testing APIs and a `TestNavHostController` to verify destination changes, navigation actions, and back-stack behavior.

---

## 16. Quick Revision Cheat Sheet

| Component / Function | Purpose |
|---|---|
| NavController | Controls navigation |
| NavHost | Displays current destination |
| NavGraph | Defines destinations and routes |
| composable() | Defines a screen destination |
| rememberNavController() | Creates and remembers NavController |
| navigate() | Opens another destination |
| popBackStack() | Goes back by removing current destination |
| navigateUp() | Navigates upward |
| popUpTo() | Removes destinations from back stack |
| launchSingleTop | Avoids duplicate top destination |
| saveState | Saves popped destination state |
| restoreState | Restores previously saved destination state |
| Deep Link | Opens a destination from an external link |
| Type-Safe Route | Defines destinations using Kotlin types |

### Final Memory Trick

```text
NavController
    |
    | Controls navigation
    v
NavHost
    |
    | Displays destinations
    v
NavGraph
    |
    | Defines routes
    v
Composable Screens
    |
    | Home / Details / Profile
    v
Back Stack Management
```

**Interview tip:** Focus on `NavController`, `NavHost`, argument passing, `popUpTo()`, bottom navigation, type-safe navigation, and why navigation callbacks help keep Composables independent of the navigation framework.

---

## 17. Practice Questions

1. Build a navigation flow with Login, Home, and Profile screens.
2. Pass a user ID from Home to Details.
3. Prevent the user from returning to Login after successful authentication.
4. Implement bottom navigation with Home, Accounts, and Profile.
5. Explain the difference between `navigate()` and `popBackStack()`.
6. Implement type-safe navigation using Kotlin serialization.
7. Add a deep link to open a Profile screen.
8. Explain how Navigation Compose works with MVVM.
9. Write a test to verify navigation from Home to Details.
10. Explain how you would manage nested navigation graphs in a large application.

---

## 18. Suggested GitHub Folder Structure

```text
android-kotlin-interview-preparation/
│
└── android/
    │
    └── Navigation-Compose/
        │
        ├── README.md
        │
        └── images/
            └── navigation-compose-architecture.png
```

