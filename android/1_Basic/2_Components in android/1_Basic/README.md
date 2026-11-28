
<img src="images/Components.png"
alt="MVI Architecture LinkedIn Post"
width="900"/>

# Android Application Components

## 1. Introduction

Android has four main application components. Each component serves a specific purpose and acts as an entry point for the Android application.

The four main Android components are:

1. **Activity** – Represents a UI screen.
2. **Service** – Performs operations without a UI.
3. **Broadcast Receiver** – Receives and responds to broadcast messages.
4. **Content Provider** – Manages and shares application data.

---

## 2. Activity

### What is an Activity?

An Activity represents a single screen in an Android application where users can interact with the app.

For example:
- Login Screen
- Home Screen
- Profile Screen
- Settings Screen

### Activity Lifecycle

An Activity has several lifecycle methods that Android calls as the Activity changes its state.

```text
        onCreate()
            |
        onStart()
            |
        onResume()
            |
       [Running]
            |
        onPause()
            |
        onStop()
            |
        onDestroy()
```

### Important Lifecycle Methods

| Method | Description |
|---|---|
| `onCreate()` | Called when the Activity is first created. Initialize UI and dependencies. |
| `onStart()` | Activity becomes visible to the user. |
| `onResume()` | Activity comes to the foreground and becomes interactive. |
| `onPause()` | Activity loses foreground focus. |
| `onStop()` | Activity is no longer visible. |
| `onDestroy()` | Activity is being destroyed. |

### Kotlin Example

```kotlin
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    override fun onStart() {
        super.onStart()
        println("Activity Started")
    }

    override fun onResume() {
        super.onResume()
        println("Activity Resumed")
    }

    override fun onPause() {
        super.onPause()
        println("Activity Paused")
    }

    override fun onStop() {
        super.onStop()
        println("Activity Stopped")
    }

    override fun onDestroy() {
        super.onDestroy()
        println("Activity Destroyed")
    }
}
```

**Real-time Example:** When a user opens a banking app, the Login Screen or Dashboard is displayed through an Activity.

---

## 3. Service

### What is a Service?

A Service is an Android component used to perform operations without providing a user interface.

Services can continue work independently of an Activity, subject to Android's background execution restrictions.

### Types of Services

| Type | Description | Example |
|---|---|---|
| Started Service | Started using `startService()` or `startForegroundService()`. | A task initiated by the app |
| Bound Service | Allows other components to bind and interact with it. | Activity communicating with a service |
| Foreground Service | Performs user-noticeable work with a notification. | Navigation or an ongoing workout |

### Kotlin Example

```kotlin
class MyService : Service() {

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        // Perform background work
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
```

### Starting a Service

```kotlin
val intent = Intent(this, MyService::class.java)
startService(intent)
```

**Important:** Modern Android versions restrict background services. For reliable deferrable background work, consider WorkManager. For ongoing, user-visible work, use a properly configured foreground service when appropriate.

**Real-time Examples:**
- Music playback
- Fitness tracking
- Navigation
- Ongoing file uploads

---

## 4. Broadcast Receiver

### What is a Broadcast Receiver?

A Broadcast Receiver is an Android component that listens for broadcast messages sent by the Android system or other applications.

It responds when a specific broadcast event occurs.

### Examples

- Battery low
- Device boot completed
- Airplane mode changed
- Custom application broadcast

### Kotlin Example

```kotlin
class MyReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        when (intent.action) {
            Intent.ACTION_BATTERY_LOW -> {
                Log.d("Receiver", "Battery is low")
            }
        }
    }
}
```

### Register Broadcast Receiver

```kotlin
val receiver = MyReceiver()

val filter = IntentFilter(
    Intent.ACTION_BATTERY_LOW
)

registerReceiver(receiver, filter)
```

For apps targeting modern Android versions, follow the applicable receiver registration and export-flag requirements. Some system broadcasts have additional restrictions.

**Real-time Example:** A mobile application can listen for a battery-low event and respond by reducing background activity.

---

## 5. Content Provider

### What is a Content Provider?

A Content Provider manages application data and provides a standard interface for accessing or sharing data between applications.

It uses **content URIs** to identify data.

### Common Operations

| Operation | Description |
|---|---|
| `query()` | Retrieve data |
| `insert()` | Insert new data |
| `update()` | Update existing data |
| `delete()` | Delete data |

### Example

Android provides built-in Content Providers for accessing data such as contacts and media, subject to permissions.

Example content URI:

```text
content://contacts/people
```

### Accessing a Content Provider

```kotlin
val cursor = contentResolver.query(
    ContactsContract.Contacts.CONTENT_URI,
    null,
    null,
    null,
    null
)

cursor?.use {
    while (it.moveToNext()) {
        val name = it.getString(
            it.getColumnIndexOrThrow(
                ContactsContract.Contacts.DISPLAY_NAME
            )
        )

        Log.d("Contacts", name)
    }
}
```

**Real-time Example:** A contacts application can use the Contacts Content Provider to read contacts after obtaining the required permission.

---

## 6. Comparison of Android Components

| Component | Main Purpose | UI? | Example |
|---|---|---|---|
| Activity | Displays a screen | Yes | Login Screen |
| Service | Performs ongoing work | No | Music Playback |
| Broadcast Receiver | Responds to broadcast events | No | Battery Low |
| Content Provider | Manages and shares data | No | Contacts |

---

## 7. How Android Components Work Together

Consider a music player application:

```text
          User Opens App
                |
                v
             Activity
                |
                v
        User Clicks Play
                |
                v
             Service
                |
                v
         Music Playback
                |
                v
       Broadcast Receiver
                |
                v
       Responds to Events

       Content Provider
                |
                v
        Shares Music Data
```

Each component has a separate responsibility, helping Android applications remain modular and maintainable.

---

## 8. Important Interview Questions

### Q1. What are the four main Android application components?

**Answer:** Activity, Service, Broadcast Receiver, and Content Provider.

### Q2. What is the difference between Activity and Service?

**Answer:**
- Activity provides a user interface.
- Service performs operations without a user interface.
- An Activity is generally used for user interaction, while a Service is used for work that should continue independently of a screen.

### Q3. Can a Service run without an Activity?

**Answer:** Yes. A Service can be started independently of an Activity, subject to Android's background execution restrictions.

### Q4. What is the difference between Started Service and Bound Service?

**Answer:**
- Started Service is started by another component and continues until stopped or completed.
- Bound Service allows other components to bind and interact with it.

### Q5. What is a Broadcast Receiver?

**Answer:** It receives and responds to broadcast messages from the Android system or applications.

### Q6. What is a Content Provider?

**Answer:** It provides a standard way to manage and share application data using content URIs.

### Q7. Is ViewModel an Android application component?

**Answer:** No. ViewModel is a Jetpack architecture component used to manage and preserve UI-related state. It is not one of the four main Android application components.

### Q8. Is WorkManager an Android application component?

**Answer:** No. WorkManager is a Jetpack library used to schedule reliable, deferrable background work.

---

## 9. Quick Revision

| Component | Remember It As |
|---|---|
| Activity | Screen |
| Service | Background or ongoing work |
| Broadcast Receiver | Event listener |
| Content Provider | Data sharing |

**Interview Tip:** Remember these four components and understand when to use each one. Also be prepared to explain Activity lifecycle, Service types, Broadcast Receiver restrictions, and Content Provider permissions.