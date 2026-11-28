# Android Core Concepts – Interview Preparation

This document covers five important Android concepts frequently discussed in Senior Android Developer interviews:

1. Dalvik vs ART
2. APK vs AAB
3. Activity Launch Modes
4. Resource Shrinking (`shrinkResources`)
5. ProGuard and R8

---

# 1. Dalvik vs ART

## What is Dalvik?

Dalvik is the virtual machine used by Android before Android 5.0 (Lollipop).

It was designed specifically for Android devices with limited memory and processing resources.

Dalvik executes DEX (Dalvik Executable) bytecode.

## What is ART?

ART stands for Android Runtime.

It replaced Dalvik as the default Android runtime starting with Android 5.0 (API 21).

ART executes DEX bytecode and uses a combination of compilation techniques to improve application performance.

## How does it work?

### Dalvik execution flow

```text
Java / Kotlin Source Code
          |
          v
       Compiler
          |
          v
      DEX Bytecode
          |
          v
     Dalvik VM
          |
          v
   JIT Compilation
          |
          v
    Machine Code
```

### ART execution flow

```text
Java / Kotlin Source Code
          |
          v
       Compiler
          |
          v
      DEX Bytecode
          |
          v
         ART
          |
          v
    AOT + JIT + Profile
    Guided Compilation
          |
          v
     Machine Code
```

## Dalvik vs ART – Comparison

| Feature | Dalvik | ART |
|---|---|---|
| Introduced | Early Android versions | Android 5.0 |
| Runtime | Dalvik VM | Android Runtime |
| Bytecode | DEX | DEX |
| Compilation | Primarily JIT | AOT + JIT |
| Installation | Generally faster compilation at install time | AOT compilation could increase installation time |
| App execution | More work can happen during runtime | Uses compilation optimizations |
| Garbage Collection | Older GC implementation | Improved GC |
| Debugging | Older profiling support | Improved profiling and diagnostics |
| Current status | Deprecated | Current Android runtime |

**Important:** Modern ART uses both Ahead-of-Time (AOT) and Just-in-Time (JIT) compilation, along with profile-guided optimization. ART is not simply an AOT-only runtime.

## What is JIT?

JIT stands for Just-In-Time compilation.

- Code is compiled during application execution.
- Frequently executed methods can be compiled into machine code.
- Helps optimize application execution over time.

## What is AOT?

AOT stands for Ahead-Of-Time compilation.

- Code is compiled before it needs to execute.
- Reduces the amount of compilation required during application execution.
- Can improve runtime performance.

## What is Profile-Guided Compilation?

ART collects information about frequently executed code and uses that information to optimize compilation.

This helps Android optimize commonly used application paths.

## Interview Questions

1. What is Dalvik?
2. What is ART?
3. Why did Android replace Dalvik with ART?
4. What is the difference between JIT and AOT?
5. Does ART execute DEX bytecode?
6. What is profile-guided compilation?

### Interview Answer

"Dalvik was the Android runtime used before Android 5.0. It primarily used JIT compilation to execute DEX bytecode.

ART replaced Dalvik and introduced improved runtime performance through AOT and later hybrid JIT/AOT compilation with profile-guided optimization.

ART also provides improved garbage collection, debugging and profiling support.

Today, ART is the runtime used by Android applications."

---

# 2. APK vs AAB

## What is APK?

APK stands for Android Package Kit.

It is the installable package format used by Android devices.

An APK contains the files required to install and run an application.

### APK contains

- DEX bytecode files
- AndroidManifest.xml
- Resources
- Assets
- Native libraries
- Application metadata
- Signing information

### APK flow

```text
Android Project
      |
      v
   Gradle Build
      |
      v
     APK
      |
      v
Install on Android Device
      |
      v
 Application Runs
```

## What is AAB?

AAB stands for Android App Bundle.

It is a publishing format introduced by Google for distributing Android applications.

Unlike APK, an AAB cannot be installed directly on an Android device.

Google Play processes the AAB and generates optimized APKs for the target device.

### AAB flow

```text
Android Project
      |
      v
   Gradle Build
      |
      v
     AAB
      |
      v
   Google Play
      |
      v
Generate Optimized APKs
      |
      v
Deliver Device-Specific APKs
      |
      v
Install Application
```

## APK vs AAB – Comparison

| Feature | APK | AAB |
|---|---|---|
| Full Form | Android Package Kit | Android App Bundle |
| Purpose | Installation and distribution | Publishing and distribution |
| Direct Installation | Yes | No |
| Device-specific delivery | Usually contains packaged resources for its target configuration | Play can generate optimized APKs |
| File Extension | `.apk` | `.aab` |
| Signing | APK must be signed before installation | App bundle is signed for publishing |
| Play Store | Supported | Supported and commonly used for publishing |
| App Size | Depends on packaged contents | Can reduce download size through optimized delivery |

## What is Dynamic Delivery?

Dynamic delivery allows Google Play to deliver only the resources and code needed by a particular device configuration.

For example:

- Device-specific screen density resources.
- Required language resources.
- Required ABI-specific native libraries.

This can reduce the download size for users.

## Gradle Configuration

To generate an APK:

```bash
./gradlew assembleRelease
```

To generate an AAB:

```bash
./gradlew bundleRelease
```

Typical output locations:

```text
app/build/outputs/apk/release/
app/build/outputs/bundle/release/
```

## Interview Questions

1. What is the difference between APK and AAB?
2. Can we directly install an AAB?
3. Why does Google Play prefer AAB?
4. What is Dynamic Delivery?
5. How do you generate an APK using Gradle?
6. How do you generate an AAB?

### Interview Answer

"APK is the installable Android application package, whereas AAB is a publishing format.

When we upload an AAB to Google Play, Google Play generates optimized APKs based on the target device configuration.

This allows users to download only the resources and native libraries required by their devices, potentially reducing download size."

---

# 3. Activity Launch Modes

## What are Activity Launch Modes?

Activity launch modes define how Android creates or reuses Activity instances when an Activity is launched.

They control:

- Whether a new Activity instance is created.
- Whether an existing instance is reused.
- How Activities are organized in the task back stack.
- How navigation behaves when an Activity is opened multiple times.

Android supports five launch modes:

1. Standard
2. SingleTop
3. SingleTask
4. SingleInstance
5. SingleInstancePerTask

## What is a Task?

A Task is a collection of Activities arranged in a back stack.

Example:

```text
Activity A
    |
    v
Activity B
    |
    v
Activity C
```

Here, Activity C is at the top of the stack.

When the user presses Back, Activity C is removed and Activity B becomes visible.

## 3.1 Standard

This is the default launch mode.

Every time the Activity is launched, Android creates a new instance.

### Example

```text
Launch Activity A
       |
       v
      A1

Launch Activity A again
       |
       v
      A2
       |
       v
      A1
```

Stack:

```text
A1 → A2
```

Multiple instances of the same Activity can exist.

### Manifest Configuration

```xml
<activity
    android:name=".MainActivity"
    android:launchMode="standard" />
```

### Use Case

Useful for normal navigation where every launch should create a new screen instance.

## 3.2 SingleTop

If an instance of the Activity already exists at the top of the target task, Android reuses that instance instead of creating another one.

The existing Activity receives the new Intent through `onNewIntent()`.

### Example

```text
Current Stack:

A1 → B1 → C1
```

Launch Activity C again.

```text
A1 → B1 → C1
```

No new C instance is created because C is already at the top.

### Kotlin Example

```kotlin
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)

    setIntent(intent)

    // Handle the new intent
}
```

### Manifest Configuration

```xml
<activity
    android:name=".DetailActivity"
    android:launchMode="singleTop" />
```

### Use Case

Useful when receiving repeated notifications or navigation requests for an Activity already at the top.

## 3.3 SingleTask

Android locates an existing instance of the Activity in a task with matching task affinity, or creates one at the root of a task if needed.

If the Activity already exists, Android brings that task forward and removes Activities above the existing instance.

The existing Activity receives the new Intent through `onNewIntent()`.

### Example

Current Stack:

```text
A1 → B1 → C1 → D1
```

Launch Activity B.

Result:

```text
A1 → B1
```

Activities C1 and D1 are removed.

### Manifest Configuration

```xml
<activity
    android:name=".HomeActivity"
    android:launchMode="singleTask" />
```

### Use Case

Useful in specialized navigation scenarios where an existing task should be brought forward.

**Note:** `singleTask` has important task and back-stack implications. It is not recommended as a general-purpose replacement for normal navigation.

## 3.4 SingleInstance

This is a specialized launch mode.

- Only one instance of that Activity can exist on the device at a time.
- It runs as the only Activity in its task.
- Other Activities launched from it are placed in a different task.

### Example

```text
Task 1:
    Activity A

Task 2:
    Activity B (SingleInstance)
```

If Activity B launches Activity C:

```text
Task 1:
    Activity A

Task 2:
    Activity B

Task 3:
    Activity C
```

### Manifest Configuration

```xml
<activity
    android:name=".SpecialActivity"
    android:launchMode="singleInstance" />
```

### Use Case

Specialized scenarios requiring an Activity to remain isolated in its own task.

It is rarely appropriate for typical application navigation.

## 3.5 SingleInstancePerTask

This mode ensures that the Activity is the root Activity of its task.

- Only one instance exists in a particular task.
- Multiple instances can exist in different tasks when appropriate task-launch flags are used.
- Other Activities can be launched into the same task.

### Manifest Configuration

```xml
<activity
    android:name=".DocumentActivity"
    android:launchMode="singleInstancePerTask" />
```

### Use Case

Specialized multi-document or separate-task navigation scenarios.

## Activity Launch Modes – Comparison

| Launch Mode | Creates New Instance? | Reuses Existing Instance? | Key Behavior |
|---|---|---|---|
| Standard | Yes | No | Always creates a new instance |
| SingleTop | If not at top | If at top | Calls `onNewIntent()` |
| SingleTask | If no matching instance | Yes | Existing task is brought forward; activities above are removed |
| SingleInstance | If no existing instance | Yes | Only Activity in its task |
| SingleInstancePerTask | If no instance in target task | Yes, within target task | Always root of its task |

## Important Intent Flags

Launch modes can also be influenced by Intent flags.

### FLAG_ACTIVITY_NEW_TASK

Starts an Activity in a new or existing task selected by Android.

```kotlin
val intent = Intent(this, MainActivity::class.java)

intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

startActivity(intent)
```

### FLAG_ACTIVITY_SINGLE_TOP

If the target Activity is already at the top of the task, Android reuses it.

```kotlin
val intent = Intent(this, DetailActivity::class.java)

intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

startActivity(intent)
```

### FLAG_ACTIVITY_CLEAR_TOP

If the target Activity already exists in the task, Activities above it are removed.

```kotlin
val intent = Intent(this, HomeActivity::class.java)

intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

startActivity(intent)
```

**Important:** Intent flags and manifest launch modes work together. Their combined behavior depends on the target task and existing back stack.

## Interview Questions

1. What are Activity launch modes?
2. What is the default launch mode?
3. Difference between standard and singleTop?
4. Difference between singleTask and singleInstance?
5. What is `onNewIntent()`?
6. What is the difference between launch modes and Intent flags?
7. What happens when we use FLAG_ACTIVITY_CLEAR_TOP?
8. How do you avoid creating multiple instances of an Activity?

### Interview Answer

"Activity launch modes control how Android creates and reuses Activity instances.

The default mode is standard, which creates a new instance every time.

SingleTop reuses an Activity only when it is already at the top of the stack.

SingleTask brings an existing Activity task forward and removes Activities above the target Activity.

SingleInstance creates an isolated task containing only that Activity.

SingleInstancePerTask keeps the Activity at the root of its task while allowing instances in different tasks under specific launch conditions.

We can also control navigation behavior using Intent flags such as NEW_TASK, SINGLE_TOP, and CLEAR_TOP."

---

# 4. Resource Shrinking – shrinkResources

## What is Resource Shrinking?

Resource shrinking is an Android build optimization technique that removes unused resources from the final application package.

Examples of resources:

- Images and drawables.
- XML layouts.
- Strings.
- Colors.
- Animations.
- Fonts.
- Other resources under the `res/` directory.

When an application grows, it may contain unused resources from old features, libraries, or removed screens.

Resource shrinking helps reduce the final application size.

## What is shrinkResources?

`shrinkResources` is a Gradle build configuration that enables unused resource removal.

### Gradle Configuration – Kotlin DSL

In `app/build.gradle.kts`:

```kotlin
android {

    buildTypes {

        release {

            isMinifyEnabled = true

            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }
}
```

### Gradle Configuration – Groovy

```groovy
android {

    buildTypes {

        release {

            minifyEnabled true

            shrinkResources true

            proguardFiles(
                getDefaultProguardFile(
                    'proguard-android-optimize.txt'
                ),
                'proguard-rules.pro'
            )
        }
    }
}
```

## How does Resource Shrinking work?

```text
       Android Project
              |
              v
         Gradle Build
              |
              v
        R8 Code Shrinking
              |
              v
     Remove Unused Code
              |
              v
    Resource Shrinking
              |
              v
     Remove Unused Resources
              |
              v
       Optimized APK/AAB
```

Resource shrinking works together with code shrinking.

In the traditional configuration, enable both `minifyEnabled` and `shrinkResources`.

## minifyEnabled vs shrinkResources

| Configuration | Responsibility |
|---|---|
| `minifyEnabled` | Enables code shrinking and optimization through R8 |
| `shrinkResources` | Removes unused Android resources |
| `proguardFiles` | Provides optimization and keep-rule configuration |

## Example

Suppose an application contains:

```text
res/
├── drawable/
│   ├── logo.png
│   ├── old_banner.png
│   └── unused_icon.png
│
├── values/
│   └── strings.xml
│
└── layout/
    └── activity_main.xml
```

If `old_banner.png` and `unused_icon.png` are not referenced by the application or otherwise required, resource shrinking may remove them from the release package.

## Important: When can Resource Shrinking cause problems?

Some resources are accessed dynamically.

For example:

```kotlin
val resourceName = "profile_icon"

val resourceId = resources.getIdentifier(
    resourceName,
    "drawable",
    packageName
)
```

Because the resource name is constructed dynamically, the resource shrinker may not identify that it is required.

You may need to add a resource keep rule.

Example:

```xml
<!-- res/raw/keep.xml -->
<resources
    xmlns:tools="http://schemas.android.com/tools"
    tools:keep="@drawable/profile_icon" />
```

Test the optimized release build carefully.

## Interview Questions

1. What is resource shrinking?
2. What is the difference between `minifyEnabled` and `shrinkResources`?
3. Why do we enable resource shrinking?
4. Can resource shrinking remove dynamically accessed resources?
5. Why should we test release builds after enabling shrinking?

### Interview Answer

"Resource shrinking removes unused Android resources such as drawables, layouts, strings, and other files from the final application package.

In Gradle, we enable it using `shrinkResources = true`.

It works together with code shrinking. R8 first removes unused code, and the resource shrinker then removes unused resources.

This helps reduce the final APK or AAB size.

However, dynamically accessed resources may need explicit keep rules, so I always test the optimized release build."

---

# 5. ProGuard and R8

## What is ProGuard?

ProGuard is a code optimization and obfuscation tool historically used in Android applications.

It helps:

1. Remove unused code.
2. Optimize application code.
3. Obfuscate class, field, and method names.
4. Reduce application size.

For example, a class:

```kotlin
class PaymentRepository {
    fun getPaymentDetails() {
        // Business logic
    }
}
```

May have its names shortened during obfuscation.

Conceptually:

```text
PaymentRepository
       |
       v
       a
```

This makes reverse engineering more difficult, but does not guarantee that an application cannot be reverse engineered.

## What is R8?

R8 is Google's modern Android code shrinker and optimizer.

It replaced ProGuard as the default Android code optimization tool in Android Gradle Plugin.

R8 uses ProGuard-compatible configuration rules.

### Important distinction

ProGuard and R8 are not the same tool.

- ProGuard is the original code shrinking and obfuscation tool.
- R8 is Google's Android-focused replacement.
- R8 understands ProGuard-style keep rules.
- Modern Android projects generally use R8 for release optimization.

## R8 – Main Responsibilities

### 1. Code Shrinking

Removes unused classes, methods and fields.

Example:

```kotlin
class UnusedRepository {

    fun unusedMethod() {
        println("Not used")
    }
}
```

If this code is not required or referenced, R8 may remove it.

### 2. Code Optimization

Optimizes code to improve application efficiency.

Examples:

- Method inlining.
- Removing unreachable code.
- Simplifying code.
- Class and method optimizations.

### 3. Obfuscation

Changes class, field and method names to shorter names.

Example:

Before:

```kotlin
class TransactionRepository {

    fun getTransactions() {
        // API call
    }
}
```

After conceptual obfuscation:

```text
class a {
    void a() {
        // API call
    }
}
```

### 4. Resource Shrinking

When configured with Android resource shrinking, R8-related optimization removes unused resources as well.

## R8 Build Flow

```text
       Android Source Code
                |
                v
            Gradle Build
                |
                v
               R8
                |
        +-------+-------+
        |       |       |
        v       v       v
      Code   Optimize  Obfuscate
     Shrink    Code      Names
        |       |       |
        +-------+-------+
                |
                v
        Resource Shrinking
                |
                v
         Optimized DEX
                |
                v
          APK / AAB
```

## What is proguard-rules.pro?

It is a configuration file containing rules that control which code R8 should keep or how it should process code.

It is commonly used when code is accessed indirectly through:

- Reflection.
- Serialization.
- JNI.
- Framework or library mechanisms.
- Dynamically accessed classes or methods.

## Example ProGuard Rules

### Keep a specific class

```proguard
-keep class com.example.banking.model.Transaction {
    *;
}
```

### Keep classes with a specific annotation

```proguard
-keep @interface com.example.MyAnnotation
```

### Keep classes implementing a specific interface

```proguard
-keep class * implements com.example.MyInterface {
    *;
}
```

### Keep class names but allow member optimization

```proguard
-keepnames class com.example.banking.model.**
```

### Keep runtime annotation and signature attributes

```proguard
-keepattributes Signature,*Annotation*
```

**Important:** These are examples, not rules that should automatically be added to every project. Broad keep rules can prevent useful optimization. Prefer narrow rules based on actual runtime requirements and library documentation.

## Retrofit / Gson / Serialization Considerations

Some serialization and reflection-based libraries access classes or fields indirectly.

R8 may not identify those references through normal static code analysis.

For example, if Gson accesses model fields through reflection, incorrect shrinking or obfuscation rules can cause serialization or deserialization problems.

Use the keep rules recommended by the serialization library and test the optimized release build.

## Gradle Configuration

### Kotlin DSL

```kotlin
android {

    buildTypes {

        release {

            isMinifyEnabled = true

            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }
}
```

### Groovy

```groovy
android {

    buildTypes {

        release {

            minifyEnabled true

            shrinkResources true

            proguardFiles(
                getDefaultProguardFile(
                    'proguard-android-optimize.txt'
                ),
                'proguard-rules.pro'
            )
        }
    }
}
```

## What is Mapping.txt?

When R8 obfuscates application code, it generates a mapping file.

The mapping file maps original class and method names to obfuscated names.

Example:

```text
Original:
com.example.banking.TransactionRepository

Obfuscated:
a.b
```

The mapping file is useful for deobfuscating crash stack traces.

Typical output location:

```text
app/build/outputs/mapping/release/mapping.txt
```

Keep the mapping file corresponding to each production release.

## What is Retrace?

Retrace uses the mapping file to convert obfuscated stack traces into readable stack traces.

This helps developers identify the original class and method responsible for a production crash.

## ProGuard vs R8 – Comparison

| Feature | ProGuard | R8 |
|---|---|---|
| Developer | Guardsquare | Google |
| Android default | No | Yes |
| Code shrinking | Yes | Yes |
| Optimization | Yes | Yes |
| Obfuscation | Yes | Yes |
| ProGuard rules | Native format | Compatible with ProGuard-style rules |
| Android integration | Older workflow | Integrated with Android Gradle Plugin |

## Interview Questions

1. What is ProGuard?
2. What is R8?
3. Difference between ProGuard and R8?
4. What is code shrinking?
5. What is code obfuscation?
6. What is code optimization?
7. What is a keep rule?
8. Why do reflection-based libraries need keep rules?
9. What is mapping.txt?
10. How do you debug a crash from an obfuscated release build?
11. What is Retrace?
12. Why should we test minified release builds?

### Interview Answer

"ProGuard is the traditional code shrinking and obfuscation tool.

In modern Android applications, R8 is used as the default code shrinker and optimizer through the Android Gradle Plugin.

R8 performs code shrinking, optimization and obfuscation.

We configure it using ProGuard-compatible rules in the proguard-rules.pro file.

For example, if a library uses reflection to access model classes, we may need specific keep rules to prevent R8 from removing or renaming required classes or members.

R8 also generates mapping.txt, which helps us deobfuscate production crash stack traces using Retrace.

I always test the optimized release build to make sure that reflection, serialization and other runtime-dependent functionality continue to work correctly."

---

# 6. Important Interview Comparison – shrinkResources vs ProGuard vs R8

These concepts are related, but they solve different problems.

| Concept | Main Responsibility |
|---|---|
| ProGuard | Traditional code shrinking, optimization and obfuscation tool |
| R8 | Modern Android code shrinker, optimizer and obfuscator |
| minifyEnabled | Enables code shrinking and optimization through R8 |
| shrinkResources | Removes unused Android resources |
| proguard-rules.pro | Contains rules controlling code optimization and preservation |
| mapping.txt | Maps obfuscated names to original names |
| Retrace | Makes obfuscated stack traces readable |

### Remember This Flow

```text
Android Application
        |
        v
     R8 Enabled
        |
        +--------------------+
        |                    |
        v                    v
   Code Shrinking        Optimization
        |
        v
    Obfuscation
        |
        v
 Resource Shrinking
        |
        v
 Optimized Release Build
        |
        v
       APK / AAB
```

---

# 7. Real-World Senior Android Developer Interview Scenarios

### Scenario 1: Application crashes only in release build

**Possible reasons:**

- R8 removed a class accessed through reflection.
- A required field or method was renamed.
- Serialization configuration is incorrect.
- A resource was removed by resource shrinking.

**How would you debug it?**

1. Reproduce the issue using a release build.
2. Inspect the crash stack trace.
3. Use mapping.txt and Retrace.
4. Identify the affected class or method.
5. Add a specific keep rule if required.
6. Test the optimized release build again.

### Scenario 2: APK size is too large

**Possible solutions:**

1. Enable R8 code shrinking.
2. Enable resource shrinking.
3. Remove unnecessary dependencies.
4. Optimize image assets.
5. Use Android App Bundle and Play optimized delivery.
6. Review native library ABI packaging.

### Scenario 3: User taps the same Activity multiple times

**Possible solutions:**

1. Understand the existing task back stack.
2. Use `singleTop` if reuse at the top is desired.
3. Consider appropriate Intent flags.
4. Handle `onNewIntent()` when an existing instance receives a new Intent.
5. Test Back navigation carefully.

---

# 8. Quick Revision – Before an Interview

| Topic | Remember |
|---|---|
| Dalvik | Older Android runtime |
| ART | Modern Android runtime |
| JIT | Just-In-Time compilation |
| AOT | Ahead-Of-Time compilation |
| APK | Installable Android package |
| AAB | Publishing format |
| Standard | Always creates a new Activity instance |
| SingleTop | Reuses Activity if already at top |
| SingleTask | Reuses an existing Activity in a task and clears Activities above it |
| SingleInstance | Activity runs alone in its task |
| SingleInstancePerTask | Activity is root of its task |
| shrinkResources | Removes unused resources |
| minifyEnabled | Enables R8 code optimization |
| ProGuard | Traditional code optimization tool |
| R8 | Modern Android code shrinker |
| Keep Rules | Protect required code from shrinking or renaming |
| mapping.txt | Maps obfuscated names to original names |
| Retrace | Deobfuscates crash stack traces |

---

# 9. Official Android Documentation

- [Android Runtime – ART and Dalvik](https://source.android.com/docs/core/runtime)
- [APK and Android App Bundle](https://developer.android.com/guide/app-bundle/faq)
- [Activity Launch Modes](https://developer.android.com/guide/topics/manifest/activity-element)
- [Tasks and Back Stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
- [Reduce APK Size](https://developer.android.com/topic/performance/reduce-apk-size)
- [R8 and Code Optimization](https://developer.android.com/topic/performance/app-optimization)
- [R8 Keep Rules](https://developer.android.com/topic/performance/app-optimization/keep-rules-overview)

---

## Final Interview Preparation Tip

For a Senior Android Developer interview, don't just memorize definitions.

Be prepared to explain:

1. How ART improves Android runtime performance.
2. Why Google Play uses AAB for optimized application delivery.
3. How Activity launch modes affect the back stack.
4. How R8 and resource shrinking reduce release application size.
5. How keep rules prevent release-only crashes.
6. How mapping.txt helps debug production crashes.

**Better Code | Better Apps | A Better You**