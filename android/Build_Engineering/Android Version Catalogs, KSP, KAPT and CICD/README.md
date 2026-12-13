
# Android Build Engineering – Version Catalogs, KSP, KAPT & CI/CD

<img src="images/Version_Catalogs_KSP_KAPT_CI_CD.png"
alt="Android Version Catalogs, KSP, KAPT and CI/CD Guide"
width="900"/>

This guide covers four important Android build engineering concepts:

1. Version Catalogs – Centralized dependency and plugin management.
2. KSP – Kotlin Symbol Processing.
3. KAPT – Kotlin Annotation Processing Tool.
4. CI/CD – Continuous Integration and Continuous Delivery.

---

# 1. Version Catalogs

## What are Version Catalogs?

Version Catalogs provide a centralized way to manage dependency and plugin versions across an Android project.

Instead of declaring dependency versions separately in every module, we define them in one file:

`gradle/libs.versions.toml`

### Without Version Catalogs

```kotlin
dependencies {
    implementation(
        "androidx.core:core-ktx:1.15.0"
    )

    implementation(
        "com.google.dagger:hilt-android:2.56.1"
    )

    implementation(
        "com.squareup.retrofit2:retrofit:2.11.0"
    )
}
```

If multiple modules use the same dependencies, maintaining versions becomes difficult.

### With Version Catalogs

Create:

`gradle/libs.versions.toml`

```toml
[versions]
coreKtx = "1.15.0"
hilt = "2.56.1"
retrofit = "2.11.0"

[libraries]
androidx-core-ktx = {
    module = "androidx.core:core-ktx",
    version.ref = "coreKtx"
}

hilt-android = {
    module = "com.google.dagger:hilt-android",
    version.ref = "hilt"
}

retrofit = {
    module = "com.squareup.retrofit2:retrofit",
    version.ref = "retrofit"
}
```

### Use dependencies in build.gradle.kts

```kotlin
dependencies {

    implementation(
        libs.androidx.core.ktx
    )

    implementation(
        libs.hilt.android
    )

    implementation(
        libs.retrofit
    )
}
```

Gradle automatically creates type-safe accessors from the catalog aliases.

## Plugin management using Version Catalogs

You can manage Gradle plugin versions in the same file.

```toml
[versions]
agp = "8.9.0"
kotlin = "2.1.0"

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

Use them in your module:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}
```

## Benefits of Version Catalogs

- Centralized dependency management.
- Consistent versions across modules.
- Easier dependency upgrades.
- Less duplication.
- Better maintainability.
- Type-safe dependency accessors.

## Version Catalog Best Practices

1. Keep dependency versions in `libs.versions.toml`.
2. Use meaningful aliases.
3. Avoid declaring the same dependency in multiple places.
4. Group related dependencies logically.
5. Review dependency upgrades regularly.
6. Use compatible versions of AGP, Kotlin and Compose libraries.
7. Avoid treating a version catalog as a replacement for dependency locking.

---

# 2. KSP – Kotlin Symbol Processing

## What is KSP?

KSP stands for Kotlin Symbol Processing.

It is a Kotlin-first API that allows libraries and developers to inspect Kotlin source code and generate additional code at compile time.

KSP is commonly used by Android libraries that generate code based on annotations.

Examples include:

- Room
- Hilt
- Moshi
- Other Kotlin-compatible code generation libraries

## Why do we need KSP?

Some libraries need to generate code automatically.

For example, Room generates implementation code for database interfaces and annotated classes.

Without code generation, developers would need to write more repetitive implementation code manually.

## How KSP works

```text
        Kotlin Source Code
                |
                v
        KSP Processor
                |
                v
      Inspect Kotlin Symbols
                |
                v
       Process Annotations
                |
                v
        Generate Source Code
                |
                v
        Kotlin Compilation
                |
                v
          Final APK/AAB
```

KSP runs as part of the build process, not as a runtime feature.

## Add KSP to an Android project

Declare the KSP plugin in your version catalog.

`gradle/libs.versions.toml`

```toml
[versions]
ksp = "<compatible-ksp-version>"

[plugins]
ksp = {
    id = "com.google.devtools.ksp",
    version.ref = "ksp"
}
```

Apply it in the app module:

```kotlin
plugins {
    alias(libs.plugins.ksp)
}
```

Use KSP for a library that supports it:

```kotlin
dependencies {
    implementation(
        "androidx.room:room-runtime:<room-version>"
    )

    ksp(
        "androidx.room:room-compiler:<room-version>"
    )
}
```

Use compatible Room and KSP versions for your project.

## Example: Room with KSP

### Entity

```kotlin
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: Int,

    val name: String
)
```

### DAO

```kotlin
@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<User>
}
```

### Database

```kotlin
@Database(
    entities = [User::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
}
```

Room's KSP processor generates the implementation code during compilation.

You do not manually write the generated DAO implementation.

## Advantages of KSP

- Designed for Kotlin.
- Understands Kotlin language symbols.
- Supports incremental processing.
- Avoids the Java stub generation approach used by KAPT.
- Often provides faster processing for supported projects.
- Integrates with Kotlin code generation.

## Important KSP concepts

- SymbolProcessorProvider
- SymbolProcessor
- Resolver
- KSAnnotated
- KSClassDeclaration
- Code generation
- Incremental processing

---

# 3. KAPT – Kotlin Annotation Processing Tool

## What is KAPT?

KAPT stands for Kotlin Annotation Processing Tool.

It allows Java annotation processors to work with Kotlin code.

Many older Android libraries were built around Java's annotation processing API.

KAPT makes it possible to use those processors in Kotlin projects.

## How KAPT works

KAPT generates Java stubs from Kotlin source code.

Java annotation processors then process those stubs and generate additional code.

```text
         Kotlin Source Code
                 |
                 v
          KAPT Compiler
                 |
                 v
          Generate Java Stubs
                 |
                 v
      Java Annotation Processor
                 |
                 v
         Generate Source Code
                 |
                 v
          Kotlin Compilation
                 |
                 v
            Final APK/AAB
```

## Add KAPT to an Android project

Declare the plugin in the version catalog:

```toml
[versions]
kotlin = "<compatible-kotlin-version>"

[plugins]
kapt = {
    id = "org.jetbrains.kotlin.kapt",
    version.ref = "kotlin"
}
```

Apply the plugin:

```kotlin
plugins {
    alias(libs.plugins.kapt)
}
```

Example dependency:

```kotlin
dependencies {
    implementation(
        "com.google.dagger:hilt-android:<hilt-version>"
    )

    kapt(
        "com.google.dagger:hilt-compiler:<hilt-version>"
    )
}
```

Use the same compatible Hilt version for its runtime and compiler dependencies.

## Why does KAPT generate Java stubs?

Java annotation processors expect Java elements and types.

Kotlin code is not directly represented in the same way as Java source code.

KAPT creates Java stubs that allow Java annotation processors to understand Kotlin declarations.

This extra processing step can increase build time.

## KAPT configuration

A common KAPT option is:

```kotlin
kapt {
    correctErrorTypes = true
}
```

This can help when annotation processors interact with generated types that are not yet fully resolved.

## Limitations of KAPT

- Java stub generation adds processing overhead.
- Builds can take longer.
- It is less Kotlin-native than KSP.
- Some annotation processors may require additional configuration.

---

# 4. KSP vs KAPT

Both tools support compile-time code generation, but they work differently.

| Feature | KSP | KAPT |
|---|---|---|
| Full form | Kotlin Symbol Processing | Kotlin Annotation Processing Tool |
| Processing model | Kotlin symbols | Java annotation processing |
| Java stubs | Not required | Generated |
| Kotlin support | Kotlin-first | Kotlin through Java stubs |
| Performance | Often faster | Can have additional overhead |
| Incremental processing | Supported | Supported, processor-dependent |
| Best use | Libraries with KSP support | Libraries that require Java annotation processors |

## Which one should we use?

Prefer KSP when the library supports it.

Use KAPT when:
- A library does not provide KSP support.
- A required annotation processor only supports Java annotation processing.
- Migration is not currently practical.

Important: KSP is not a universal replacement for every Java annotation processor. Check the library's official documentation before migrating.

## Migration example: KAPT to KSP

Before:

```kotlin
plugins {
    alias(libs.plugins.kapt)
}

dependencies {
    kapt(
        "androidx.room:room-compiler:<room-version>"
    )
}
```

After:

```kotlin
plugins {
    alias(libs.plugins.ksp)
}

dependencies {
    ksp(
        "androidx.room:room-compiler:<room-version>"
    )
}
```

For a real migration:

1. Verify that the library supports KSP.
2. Add the KSP plugin.
3. Replace the relevant `kapt` dependency configuration with `ksp`.
4. Remove the KAPT plugin if no processors still require it.
5. Clean and rebuild the project.
6. Run unit and instrumented tests.
7. Compare build performance and generated output.

Do not replace every KAPT dependency blindly.

---

# 5. CI/CD – Continuous Integration and Continuous Delivery

## What is CI/CD?

CI/CD automates the process of building, testing and delivering an application.

CI means Continuous Integration.

CD commonly refers to Continuous Delivery or Continuous Deployment.

For Android applications, CI/CD can automate:

- Code compilation.
- Unit tests.
- Android UI tests.
- Static code analysis.
- APK/AAB generation.
- Artifact storage.
- Release distribution.

## Why do we need CI/CD?

Without CI/CD:
- Developers must manually build and test.
- Integration issues may be discovered late.
- Release processes can become inconsistent.
- Repetitive tasks consume development time.

With CI/CD:
- Every pull request can be validated.
- Build failures are discovered early.
- Tests run consistently.
- Release artifacts can be generated automatically.
- Teams can deliver more reliably.

## Typical Android CI/CD Pipeline

```text
             Developer
                 |
                 v
            Git Push / PR
                 |
                 v
             CI Trigger
                 |
                 v
          Checkout Source Code
                 |
                 v
          Setup JDK / Android
                 |
                 v
          Gradle Build
                 |
                 v
          Run Unit Tests
                 |
                 v
        Run Static Code Analysis
                 |
                 v
       Run Android UI Tests
                 |
                 v
          Build APK / AAB
                 |
                 v
          Store Artifacts
                 |
                 v
          Release / Distribution
```

## Popular CI/CD tools

| Tool | Purpose |
|---|---|
| GitHub Actions | CI/CD workflows integrated with GitHub |
| GitLab CI | Pipeline automation in GitLab |
| Jenkins | Flexible automation server |
| Bitrise | Mobile-focused CI/CD |
| CircleCI | Continuous integration and delivery |
| Firebase App Distribution | Distributing Android test builds |
| Google Play Console | Android application publishing |

---

# 6. GitHub Actions for Android

GitHub Actions allows us to automate Android builds and tests whenever code is pushed or a pull request is created.

## Create workflow directory

```text
.github/
└── workflows/
    └── android.yml
```

## Example: Android CI workflow

Create `.github/workflows/android.yml`.

```yaml
name: Android CI

on:
  push:
    branches:
      - main

  pull_request:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout source code
        uses: actions/checkout@v4

      - name: Setup JDK
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v4

      - name: Run unit tests
        run: ./gradlew testDebugUnitTest

      - name: Run lint
        run: ./gradlew lintDebug

      - name: Build debug APK
        run: ./gradlew assembleDebug

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: android-debug-apk
          path: app/build/outputs/apk/debug/*.apk
```

Adjust the JDK, Gradle tasks and artifact path to match your project.

## What happens when a developer pushes code?

1. GitHub detects the push.
2. The workflow starts.
3. The source code is checked out.
4. Java and Gradle are configured.
5. Unit tests execute.
6. Lint checks execute.
7. Gradle builds the APK.
8. The APK is uploaded as a workflow artifact.

If a required step fails, the workflow reports failure.

## Running instrumented UI tests

Instrumented Android tests require an Android runtime environment.

A simple way to run them is using an emulator in CI.

For example, a workflow can use an Android emulator action before running:

```bash
./gradlew connectedDebugAndroidTest
```

This requires additional emulator setup and can increase CI execution time.

---

# 7. CI vs CD

| Feature | Continuous Integration | Continuous Delivery | Continuous Deployment |
|---|---|---|---|
| Build | Automated | Automated | Automated |
| Tests | Automated | Automated | Automated |
| Artifact | Generated | Prepared for release | Prepared for release |
| Release approval | Not applicable | Usually manual approval | Usually automatic |
| Production release | Not required | Can be triggered manually | Automatically deployed |

### Example Android workflow

**Continuous Integration**
- Developer creates a pull request.
- Build runs.
- Unit tests run.
- Lint runs.
- Team reviews the result.

**Continuous Delivery**
- Release APK/AAB is generated.
- Artifact is stored.
- Release is ready for approval.

**Continuous Deployment**
- Approved changes are automatically published through the configured release pipeline.

For Android applications, production publication should include appropriate signing, testing, approval and rollout controls.

---

# 8. Signing and Secrets Management

Release builds need a signing configuration.

Never commit signing passwords, private keys or keystore files to a public repository.

Store sensitive values in your CI provider's secret manager.

Example GitHub Actions environment variables:

```yaml
env:
  KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
  KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
  KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
```

The Gradle release configuration can read values from a secure environment or a protected configuration source.

Do not print secrets in build logs.

Also:
- Restrict access to release credentials.
- Rotate credentials when required.
- Protect release branches.
- Require approvals for production publishing.
- Keep signing files out of source control.

---

# 9. Advanced CI/CD Topics for Senior Android Developers

These topics are useful for large Android applications and senior-level interviews.

## Build Optimization

- Gradle build cache.
- Configuration cache.
- Parallel execution.
- Incremental compilation.
- Dependency caching.
- Avoiding unnecessary task execution.

## Pipeline Optimization

- Run independent jobs in parallel.
- Use Gradle dependency caching.
- Separate unit tests from emulator tests.
- Run expensive UI tests selectively when appropriate.
- Reuse build artifacts between pipeline stages where possible.

## Release Management

- Version code management.
- Version name management.
- Signing configuration.
- Internal testing tracks.
- Firebase App Distribution.
- Google Play staged rollout.
- Rollback strategy.

## Quality Gates

- Unit test coverage.
- Lint checks.
- Static analysis.
- Dependency vulnerability checks.
- UI test results.
- Build success requirements.

---

# 10. Common Interview Questions

## Version Catalogs

1. What are Gradle Version Catalogs?
2. What is `libs.versions.toml`?
3. How do you define dependencies in a version catalog?
4. How do you manage plugin versions centrally?
5. What are the benefits of version catalogs?
6. How are version catalogs different from dependency locking?

## KSP

1. What is Kotlin Symbol Processing?
2. How does KSP work?
3. Why is KSP often faster than KAPT?
4. Which Android libraries support KSP?
5. What is incremental processing?
6. How do you migrate Room from KAPT to KSP?
7. Does KSP work with every Java annotation processor?

## KAPT

1. What is KAPT?
2. Why does KAPT generate Java stubs?
3. How does KAPT work with Kotlin?
4. What are the limitations of KAPT?
5. When would you still use KAPT?

## CI/CD

1. What is CI/CD?
2. What is the difference between CI and CD?
3. How would you create an Android CI pipeline?
4. How do you run unit tests in GitHub Actions?
5. How do you execute instrumented tests in CI?
6. How do you manage Android signing credentials?
7. How do you generate APK and AAB artifacts?
8. How do you reduce CI execution time?
9. How would you implement automated Play Store releases?
10. How would you handle a failed production release?

## Senior-Level Scenario Questions

1. Your Android build takes 15 minutes. How would you investigate and optimize it?
2. Your project has 40 modules. How would you centralize dependency management?
3. A library does not support KSP. What would you do?
4. A pull request passes unit tests but fails UI tests. How would you investigate?
5. How would you design a release pipeline for dev, QA and production?
6. How would you prevent signing credentials from leaking?
7. How would you implement a pipeline that builds only affected modules?
8. How would you safely roll out an Android application update?

---

# 11. Best Practices

### Version Catalogs
- Centralize dependency and plugin versions.
- Use meaningful aliases.
- Avoid duplicated dependency declarations.
- Keep version upgrades controlled.

### KSP and KAPT
- Prefer KSP when supported.
- Retain KAPT for processors that require it.
- Verify library compatibility before migration.
- Compare build times after migration.

### CI/CD
- Run builds and tests on pull requests.
- Keep release credentials secure.
- Store build artifacts.
- Use quality gates.
- Automate repeatable release steps.
- Monitor pipeline failures.
- Protect production deployment workflows.

---

# 12. Official References

## Version Catalogs
- [Gradle Version Catalogs](https://docs.gradle.org/current/userguide/version_catalogs.html)
- [Android Build Configuration](https://developer.android.com/build)

## KSP
- [Kotlin Symbol Processing](https://kotlinlang.org/docs/ksp-overview.html)
- [KSP GitHub Repository](https://github.com/google/ksp)

## KAPT
- [Kotlin Annotation Processing](https://kotlinlang.org/docs/kapt.html)

## CI/CD
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Android Build and Test with Gradle](https://developer.android.com/build)
- [Firebase App Distribution](https://firebase.google.com/docs/app-distribution)

---

# 13. Key Takeaways

- Version Catalogs centralize dependency and plugin management.
- KSP is a Kotlin-first code generation and symbol processing tool.
- KAPT supports Java annotation processors in Kotlin projects.
- Prefer KSP when the required library supports it.
- CI/CD automates building, testing and delivering Android applications.
- GitHub Actions can validate code and generate APK/AAB artifacts.
- Secure signing credentials and release automation are essential for production applications.

**Remember:** Version Catalogs manage dependencies, KSP and KAPT generate code during builds, and CI/CD automates the complete build-and-release workflow.
