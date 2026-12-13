
# Gradle – Android Build Configuration

<img src="images/Gradle_Build_Configuration.png"
alt="Gradle, Kotlin DSL, Build Variants and Product Flavors - Android Developer Guide"
width="900"/>

## 1. What is Gradle?

Gradle is a build automation tool used in Android development.

It automates the process of:
- Compiling source code.
- Managing dependencies.
- Running unit and instrumented tests.
- Packaging APK and AAB files.
- Configuring different application versions.
- Executing custom build tasks.

### Why do we need Gradle?

Without a build automation tool, developers would need to manually manage compilation, dependencies, packaging, and build configurations.

Gradle makes these operations repeatable and configurable.

### Gradle build process

```text
       Android Source Code
                |
                v
         Gradle Build
                |
       +--------+--------+
       |        |        |
       v        v        v
   Compile  Dependencies Tests
       |        |        |
       +--------+--------+
                |
                v
          Package App
                |
          +-----+-----+
          |           |
          v           v
         APK         AAB
```

---

## 2. Gradle Project Structure

A typical Android project contains two important Gradle files.

```text
MyAndroidApp/
│
├── settings.gradle.kts
├── build.gradle.kts
│
├── gradle/
│   └── libs.versions.toml
│
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        ├── test/
        └── androidTest/
```

### Project-level build.gradle.kts

Contains project-wide plugin declarations and configuration.

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
```

### Module-level build.gradle.kts

Contains configuration specific to the Android application module.

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.myapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.myapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
```

The SDK values above are illustrative; use values appropriate for your project.

---

## 3. What is Gradle Kotlin DSL?

Gradle supports two main build-script languages:

1. Groovy DSL – `build.gradle`
2. Kotlin DSL – `build.gradle.kts`

Kotlin DSL allows developers to write Gradle configuration using Kotlin syntax.

### Groovy DSL example

```groovy
android {
    compileSdk 35

    defaultConfig {
        applicationId "com.example.myapp"
        minSdk 24
    }
}
```

### Kotlin DSL example

```kotlin
android {
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.myapp"
        minSdk = 24
    }
}
```

### Advantages of Kotlin DSL

- Type-safe accessors.
- Better IDE support.
- Code completion.
- Easier refactoring.
- Familiar Kotlin syntax.
- Better consistency in Kotlin-based projects.

### Important distinction

Kotlin DSL is a language for writing Gradle build scripts.

It is not the same as Kotlin application code running inside Android.

---

## 4. What are Build Types?

Build types define how an application is built.

Android commonly provides two default build types:

- Debug
- Release

### Debug build

Used during development.

Typical characteristics:
- Debuggable application.
- Development configuration.
- Debug signing configuration.
- Often includes development-only logging.

### Release build

Used for distribution.

Typical characteristics:
- Optimized application.
- Usually not debuggable.
- Release signing configuration.
- Code shrinking and obfuscation when enabled.

### Example

```kotlin
android {

    buildTypes {

        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            isDebuggable = false

            isMinifyEnabled = true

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

### Why use build types?

You may want:
- Different logging behavior.
- Different application IDs.
- Different optimization settings.
- Different signing configurations.
- Different debugging capabilities.

---

## 5. What are Product Flavors?

Product flavors allow us to create different versions of an application from the same codebase.

For example:

- Free application.
- Paid application.
- Development application.
- QA application.
- Production application.

### Real-world example

Imagine an application that has:

**Free version**
- Advertisements enabled.
- Limited features.

**Paid version**
- No advertisements.
- Premium features.

Instead of maintaining two separate projects, we can use product flavors.

### Example

```kotlin
android {

    flavorDimensions += "tier"

    productFlavors {

        create("free") {
            dimension = "tier"

            applicationIdSuffix = ".free"

            buildConfigField(
                "Boolean",
                "SHOW_ADS",
                "true"
            )
        }

        create("paid") {
            dimension = "tier"

            applicationIdSuffix = ".paid"

            buildConfigField(
                "Boolean",
                "SHOW_ADS",
                "false"
            )
        }
    }
}
```

### Access flavor configuration in Kotlin

```kotlin
if (BuildConfig.SHOW_ADS) {
    // Display advertisements
} else {
    // Hide advertisements
}
```

For modern Android Gradle Plugin versions, ensure BuildConfig generation is enabled when required:

```kotlin
android {
    buildFeatures {
        buildConfig = true
    }
}
```

---

## 6. Build Variants

A build variant is a combination of:

- Build Type
- Product Flavor

For example:

```text
Build Types:
    debug
    release

Product Flavors:
    free
    paid
```

Gradle creates these variants:

| Build Variant | Build Type | Flavor |
|---|---|---|
| freeDebug | debug | free |
| freeRelease | release | free |
| paidDebug | debug | paid |
| paidRelease | release | paid |

### Build variant formula

```text
Build Variant = Product Flavor + Build Type
```

### Visual example

```text
              Android App
                   |
          +--------+--------+
          |                 |
       Free Flavor       Paid Flavor
          |                 |
       +--+--+            +--+--+
       |     |            |     |
     Debug Release      Debug Release
       |     |            |     |
       v     v            v     v
   freeDebug freeRelease paidDebug paidRelease
```

### Important

Build variants are generated automatically by the Android Gradle Plugin.

You can select the required variant from Android Studio's Build Variants window.

---

## 7. Product Flavor Source Sets

One of the most useful features of product flavors is the ability to maintain different source files and resources.

Example:

```text
app/src/
│
├── main/
│   ├── java/
│   └── res/
│
├── free/
│   ├── java/
│   └── res/
│
├── paid/
│   ├── java/
│   └── res/
│
├── debug/
│   ├── java/
│   └── res/
│
└── release/
    ├── java/
    └── res/
```

### main/

Contains common code shared across variants.

### free/

Contains code specific to the free flavor.

### paid/

Contains code specific to the paid flavor.

### debug/

Contains code specific to debug builds.

### release/

Contains code specific to release builds.

### Example

Suppose we have a common interface:

```kotlin
interface AdvertisementManager {
    fun showAdvertisement()
}
```

Free implementation:

```kotlin
class FreeAdvertisementManager :
    AdvertisementManager {

    override fun showAdvertisement() {
        println("Showing advertisement")
    }
}
```

Paid implementation:

```kotlin
class PaidAdvertisementManager :
    AdvertisementManager {

    override fun showAdvertisement() {
        // No advertisement in paid version
    }
}
```

The application can use flavor-specific implementations through dependency injection or another common abstraction.

---

## 8. Multiple Flavor Dimensions

We can define more than one flavor dimension.

For example:

- Environment: dev, qa, prod.
- Tier: free, paid.

### Gradle configuration

```kotlin
android {

    flavorDimensions += listOf(
        "environment",
        "tier"
    )

    productFlavors {

        create("dev") {
            dimension = "environment"
        }

        create("qa") {
            dimension = "environment"
        }

        create("prod") {
            dimension = "environment"
        }

        create("free") {
            dimension = "tier"
        }

        create("paid") {
            dimension = "tier"
        }
    }
}
```

### Generated variants

| Variant | Environment | Tier | Build Type |
|---|---|---|---|
| devFreeDebug | dev | free | debug |
| devPaidDebug | dev | paid | debug |
| qaFreeRelease | qa | free | release |
| prodPaidRelease | prod | paid | release |

With three environment flavors, two tier flavors, and two build types:

\[
3 \times 2 \times 2 = 12
\]

There are 12 possible combinations before any variant filtering.

### When to use multiple dimensions?

- White-label applications.
- Different deployment environments.
- Multiple subscription tiers.
- Region-specific applications.
- Applications with different branding.

Avoid creating unnecessary combinations because they increase build complexity.

---

## 9. BuildConfig and Configuration Management

BuildConfig allows build-time values to be exposed to application code.

Example:

```kotlin
android {

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField(
            "String",
            "API_VERSION",
            "\"v1\""
        )
    }

    buildTypes {

        debug {
            buildConfigField(
                "String",
                "BASE_URL",
                "\"https://dev.example.com/\""
            )
        }

        release {
            buildConfigField(
                "String",
                "BASE_URL",
                "\"https://api.example.com/\""
            )
        }
    }
}
```

Access in Kotlin:

```kotlin
val baseUrl = BuildConfig.BASE_URL
```

### Important security note

BuildConfig values are packaged into the application.

Never store secrets such as:
- Private API keys.
- Passwords.
- Signing credentials.
- Long-lived access tokens.

A value hidden in BuildConfig is not a secure secret.

---

## 10. Gradle Dependency Management

Gradle manages external libraries and their versions.

Example:

```kotlin
dependencies {

    implementation(
        "androidx.core:core-ktx:<version>"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:<version>"
    )

    testImplementation(
        "junit:junit:4.13.2"
    )
}
```

### Common dependency configurations

| Configuration | Purpose |
|---|---|
| implementation | Dependency available to the module |
| api | Dependency exposed to consumers |
| compileOnly | Available during compilation only |
| runtimeOnly | Available at runtime |
| testImplementation | Used by local unit tests |
| androidTestImplementation | Used by instrumented tests |
| debugImplementation | Used by debug variants |
| releaseImplementation | Used by release variants |

### implementation vs api

Use `implementation` by default.

Use `api` only when the dependency's types need to be exposed to consumers of the module.

Example:

```kotlin
dependencies {

    implementation(
        "com.squareup.retrofit2:retrofit:<version>"
    )

    api(
        "com.example:public-library:<version>"
    )
}
```

Using `api` unnecessarily can increase downstream recompilation.

---

## 11. Version Catalogs – libs.versions.toml

Version catalogs help centralize dependency and plugin versions.

File:

```text
gradle/libs.versions.toml
```

Example:

```toml
[versions]
agp = "8.9.0"
kotlin = "2.1.0"
coreKtx = "1.15.0"
junit = "4.13.2"

[libraries]
androidx-core-ktx = {
    module = "androidx.core:core-ktx",
    version.ref = "coreKtx"
}

junit = {
    module = "junit:junit",
    version.ref = "junit"
}

[plugins]
android-application = {
    id = "com.android.application",
    version.ref = "agp"
}

kotlin-android = {
    id = "org.jetbrains.kotlin.android",
    version.ref = "kotlin"
}
```

Use the catalog in Gradle:

```kotlin
dependencies {

    implementation(
        libs.androidx.core.ktx
    )

    testImplementation(
        libs.junit
    )
}
```

### Benefits

- Centralized versions.
- Easier dependency upgrades.
- Consistent versions across modules.
- Less duplication.
- Better maintainability.

---

## 12. Gradle Tasks and Commands

Gradle provides commands for building, testing, and inspecting the application.

### List available tasks

```bash
./gradlew tasks
```

### Clean project

```bash
./gradlew clean
```

### Build debug APK

```bash
./gradlew assembleDebug
```

### Build release APK

```bash
./gradlew assembleRelease
```

### Build all APK variants

```bash
./gradlew assemble
```

### Run unit tests

```bash
./gradlew test
```

### Run debug unit tests

```bash
./gradlew testDebugUnitTest
```

### Run instrumented tests

```bash
./gradlew connectedDebugAndroidTest
```

### List application variants

```bash
./gradlew :app:tasks
```

For Android Studio, use the Build Variants window to select the variant you want to run.

---

## 13. Gradle Build Lifecycle

Gradle build execution has three main phases.

### 1. Initialization

Gradle determines which projects and modules participate in the build.

`settings.gradle.kts` is important here.

### 2. Configuration

Gradle evaluates build scripts and configures tasks.

### 3. Execution

Gradle executes the requested tasks and their dependencies.

```text
        Gradle Build Starts
                |
                v
          Initialization
                |
                v
           Configuration
                |
                v
             Execution
                |
                v
          Build Completed
```

Understanding these phases is useful when debugging slow builds and custom Gradle plugins.

---

## 14. Common Interview Questions

### Gradle

1. What is Gradle?
2. Explain the Gradle build lifecycle.
3. What is the difference between a task and a plugin?
4. What is the purpose of settings.gradle.kts?
5. What is the difference between implementation and api?
6. What is a version catalog?
7. How do you troubleshoot a slow Gradle build?

### Kotlin DSL

1. What is Gradle Kotlin DSL?
2. What is the difference between Groovy DSL and Kotlin DSL?
3. What are type-safe accessors?
4. Why would you use build.gradle.kts?
5. How do you define dependencies using Kotlin DSL?

### Build Types and Product Flavors

1. What is a build type?
2. What is a product flavor?
3. What is a build variant?
4. What is the difference between debug and release?
5. How do you create dev, QA, and production environments?
6. How do you configure different API URLs?
7. What is a flavor dimension?
8. How do multiple flavor dimensions work?
9. How do you exclude unwanted build variants?
10. How do you manage different application IDs?

### Senior-Level Questions

1. How would you organize Gradle configuration in a multi-module project?
2. How would you reduce build times?
3. How would you implement convention plugins?
4. How do you manage dependency versions across multiple modules?
5. How would you support multiple branded applications from one codebase?
6. How would you prevent production configuration from leaking into debug builds?
7. What is configuration avoidance in Gradle?
8. What is the difference between KSP and KAPT?

---

## 15. Best Practices

1. Prefer Kotlin DSL for modern Kotlin-based projects.
2. Use version catalogs for dependency management.
3. Keep project-level and module-level configuration organized.
4. Use `implementation` by default.
5. Use product flavors only when multiple app variants are genuinely needed.
6. Keep environment-specific configuration separate.
7. Never package private credentials in the application.
8. Avoid unnecessary flavor dimensions.
9. Use Gradle convention plugins for repeated configuration in large projects.
10. Keep Gradle and Android Gradle Plugin versions compatible.
11. Use build scans and profiling tools to investigate slow builds.
12. Automate build and test execution through CI/CD.

---

## 16. References

### Official Documentation

- [Gradle Documentation](https://docs.gradle.org/current/userguide/userguide.html)
- [Gradle Kotlin DSL](https://docs.gradle.org/current/userguide/kotlin_dsl.html)
- [Android Build Configuration](https://developer.android.com/build)
- [Configure Build Variants](https://developer.android.com/build/build-variants)
- [Configure Product Flavors](https://developer.android.com/build/build-variants#product-flavors)
- [Gradle Version Catalogs](https://docs.gradle.org/current/userguide/version_catalogs.html)
- [Android Gradle Plugin](https://developer.android.com/build/releases/gradle-plugin)

---

## 17. Key Takeaways

- Gradle automates Android application builds.
- Kotlin DSL provides type-safe Gradle configuration.
- Build types define how an application is built.
- Product flavors define which application version is built.
- Build variants combine build types and product flavors.
- Version catalogs centralize dependency versions.
- Gradle tasks automate compilation, testing, and packaging.

**Remember:** Build Types define how to build an app, Product Flavors define which app to build, and Build Variants combine both.
