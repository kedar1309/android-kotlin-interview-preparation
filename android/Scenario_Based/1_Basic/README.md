# Android – Top 20 Scenario-Based Interview Questions

These are the top 20 real-world scenario-based questions to prepare for Senior Android Developer interviews.

Focus on understanding the problem, identifying the root cause, implementing the solution using Kotlin, and explaining technical trade-offs.

## 1. Top 20 Scenarios

| # | Scenario | Topic |
|---:|---|---|
| 1 | 10 simultaneous API calls return 401 | Networking |
| 2 | Prevent duplicate token refresh | Coroutines |
| 3 | Implement exponential backoff | Networking |
| 4 | Search API cancellation using flatMapLatest | Flow |
| 5 | API called multiple times during recomposition | Compose |
| 6 | Optimize LazyColumn with 1,000 items | Compose |
| 7 | Handle process death | Android |
| 8 | Fix memory leaks | Android |
| 9 | Design offline-first architecture | Architecture |
| 10 | Implement pagination | Networking |
| 11 | Handle multiple coroutine failures | Coroutines |
| 12 | Implement secure token storage | Security |
| 13 | Optimize application startup | Performance |
| 14 | Handle concurrent database updates | Room |
| 15 | Design reusable API error handling | Networking |
| 16 | Share state across multiple screens | Compose |
| 17 | Inject multiple Retrofit instances | Hilt |
| 18 | Implement biometric authentication | Security |
| 19 | Debug ANR and application crashes | Performance |
| 20 | Design scalable Android architecture | System Design |

---

## 2. Scenario Details – What to Prepare

### 1. 10 Simultaneous API Calls Return 401

**Topic:** Networking

**Problem:** Multiple API requests fail simultaneously because the access token has expired.

**Prepare:**
- OkHttp Authenticator.
- Token refresh mechanism.
- Synchronization between requests.
- Retry original requests.
- Handle refresh token expiration.

**Important concepts:** OkHttp, Authenticator, Mutex, Coroutines.

### 2. Prevent Duplicate Token Refresh

**Topic:** Coroutines

**Problem:** Multiple requests trigger multiple token refresh operations.

**Prepare:**
- Use Mutex for synchronization.
- Maintain a single refresh operation.
- Share the refreshed token.
- Handle refresh failure.
- Avoid infinite retry loops.

**Important concepts:** Mutex, suspend functions, SharedFlow, concurrency.

### 3. Implement Exponential Backoff

**Topic:** Networking

**Problem:** API requests fail because of temporary network issues or server errors.

**Prepare:**
- Retry mechanism.
- Exponential delay calculation.
- Maximum retry attempts.
- Random jitter.
- Retry only appropriate failures.
- Respect Retry-After when applicable.

**Important concepts:** Coroutines, delay(), retry, exponential backoff.

### 4. Search API Cancellation Using flatMapLatest

**Topic:** Flow

**Problem:** Users type quickly in a search field, generating multiple API requests.

**Prepare:**
- Use debounce().
- Use flatMapLatest().
- Cancel previous requests.
- Handle loading and error states.

**Important concepts:** Flow, debounce, flatMapLatest, cancellation.

### 5. API Called Multiple Times During Recomposition

**Topic:** Jetpack Compose

**Problem:** API requests execute repeatedly during recomposition.

**Prepare:**
- Understand recomposition.
- Move business logic into ViewModel.
- Use LaunchedEffect appropriately.
- Understand effect keys.
- Manage UI state using StateFlow.

**Important concepts:** LaunchedEffect, ViewModel, StateFlow, recomposition.

### 6. Optimize LazyColumn with 1,000 Items

**Topic:** Jetpack Compose

**Problem:** Scrolling becomes slow when displaying a large list.

**Prepare:**
- Stable item keys.
- Immutable data models.
- Avoid unnecessary recompositions.
- Optimize image loading.
- Use appropriate content types.
- Avoid expensive calculations inside item composables.

**Important concepts:** LazyColumn, key, remember, stability, derivedStateOf.

### 7. Handle Process Death

**Topic:** Android Fundamentals

**Problem:** Android kills the application process while it is in the background.

**Prepare:**
- ViewModel lifecycle.
- SavedStateHandle.
- rememberSaveable.
- DataStore or Room for persistent data.
- Restore navigation and screen state.

**Important concepts:** Process lifecycle, SavedStateHandle, state restoration.

### 8. Fix Memory Leaks

**Topic:** Android Fundamentals

**Problem:** Application memory usage increases over time.

**Prepare:**
- Activity and Fragment lifecycle.
- Context leaks.
- Listener cleanup.
- Coroutine cancellation.
- DisposableEffect.
- LeakCanary.

**Important concepts:** Lifecycle, memory management, DisposableEffect, LeakCanary.

### 9. Design Offline-First Architecture

**Topic:** Architecture

**Problem:** Users should continue using the application when internet connectivity is unavailable.

**Prepare:**
- Room as local data source.
- Repository pattern.
- Network and database synchronization.
- WorkManager.
- Conflict resolution.
- Source of truth.

**Important concepts:** Clean Architecture, Room, Flow, WorkManager.

### 10. Implement Pagination

**Topic:** Networking

**Problem:** API returns thousands of records and loading everything at once impacts performance.

**Prepare:**
- Page-based pagination.
- Load next page when required.
- Loading and error states.
- Duplicate request prevention.
- Refresh handling.
- Paging 3 library.

**Important concepts:** Paging 3, RemoteMediator, LazyColumn, Flow.

### 11. Handle Multiple Coroutine Failures

**Topic:** Coroutines

**Problem:** One coroutine fails while multiple child coroutines are running.

**Prepare:**
- Structured concurrency.
- coroutineScope vs supervisorScope.
- SupervisorJob.
- CoroutineExceptionHandler.
- try-catch.
- Cancellation propagation.

**Important concepts:** CoroutineScope, SupervisorJob, async, await.

### 12. Implement Secure Token Storage

**Topic:** Security

**Problem:** Application needs to securely store access and refresh tokens.

**Prepare:**
- Android Keystore.
- AES-GCM encryption.
- Private application storage.
- Token expiration.
- Refresh token rotation.
- Logout and token cleanup.

**Important concepts:** Android Keystore, encryption, secure storage.

### 13. Optimize Application Startup

**Topic:** Performance

**Problem:** Application takes several seconds to display the first screen.

**Prepare:**
- Identify expensive initialization.
- Lazy dependency initialization.
- Optimize Application.onCreate().
- Avoid unnecessary main-thread work.
- Baseline Profiles.
- Startup profiling.

**Important concepts:** App Startup, Android Profiler, Baseline Profiles, StrictMode.

### 14. Handle Concurrent Database Updates

**Topic:** Room

**Problem:** Multiple coroutines update the same database records simultaneously.

**Prepare:**
- Room transactions.
- @Transaction.
- Database consistency.
- Mutex when needed.
- Conflict strategies.
- Flow-based database observation.

**Important concepts:** Room, SQLite transactions, Mutex, Flow.

### 15. Design Reusable API Error Handling

**Topic:** Networking

**Problem:** Different API services return different errors, and the application needs consistent error handling.

**Prepare:**
- Centralized error handling.
- Retrofit Response handling.
- Network exceptions.
- HTTP status codes.
- Custom sealed error classes.
- Error mapping in Repository.

**Important concepts:** Retrofit, Result, sealed class, Repository pattern.

### 16. Share State Across Multiple Screens

**Topic:** Jetpack Compose

**Problem:** Multiple screens need access to the same user or application state.

**Prepare:**
- ViewModel state management.
- StateFlow.
- Shared ViewModel.
- Repository as shared data source.
- State hoisting.
- Navigation-scoped ViewModels.

**Important concepts:** StateFlow, ViewModel, State Hoisting, Navigation.

### 17. Inject Multiple Retrofit Instances

**Topic:** Hilt

**Problem:** Application communicates with multiple backend services having different base URLs or configurations.

**Prepare:**
- Multiple Retrofit instances.
- Custom @Qualifier annotations.
- @Provides.
- @Module.
- Singleton scope.

**Important concepts:** Hilt, Qualifier, Provides, SingletonComponent.

### 18. Implement Biometric Authentication

**Topic:** Security

**Problem:** Banking application needs fingerprint or face authentication before accessing sensitive functionality.

**Prepare:**
- BiometricPrompt.
- BiometricManager.
- BIOMETRIC_STRONG.
- Device credential fallback.
- Android Keystore.
- Authentication failure handling.

**Important concepts:** BiometricPrompt, Android Keystore, authentication.

### 19. Debug ANR and Application Crashes

**Topic:** Performance

**Problem:** Application becomes unresponsive or crashes intermittently.

**Prepare:**
- Main-thread blocking.
- ANR traces.
- Crash logs.
- StrictMode.
- Coroutine dispatchers.
- Memory profiling.
- Firebase Crashlytics.

**Important concepts:** Android Profiler, Dispatchers.IO, ANR, debugging.

### 20. Design Scalable Android Architecture

**Topic:** System Design

**Problem:** Design an Android application that supports millions of users and is easy to maintain.

**Prepare:**
- MVVM / MVI.
- Clean Architecture.
- Modularization.
- Repository pattern.
- Dependency Injection.
- Networking architecture.
- Offline support.
- Security.
- Testing strategy.
- Performance optimization.

**Important concepts:** Architecture, scalability, modularization, maintainability.

---

## 3. Most Important Topics to Prioritize

| Topic | Priority |
|---|---|
| Networking | Very High |
| Coroutines and Flow | Very High |
| Jetpack Compose | Very High |
| System Design | Very High |
| Android Fundamentals | High |
| Performance | High |
| Security | High |
| Architecture | High |
| Hilt | Medium |
| Room | Medium |

## 4. How to Answer Scenario-Based Questions

Follow this structure when answering every scenario in an interview.

**1. Problem Understanding**
- What is the actual problem?
- What is causing it?

**2. Root Cause Analysis**
- Identify the technical issue.
- Explain why it happens.

**3. Solution Approach**
- Explain the architecture.
- Describe the APIs and techniques you would use.

**4. Kotlin Implementation**
- Write a practical code example.
- Explain important functions and operators.

**5. Edge Cases**
- Network failures.
- Concurrency.
- Lifecycle changes.
- Memory management.
- Cancellation and errors.

**6. Trade-offs**
- Explain why you selected this approach.
- Discuss alternative solutions.

---

## 5. Interview Preparation Checklist

- [ ] 401 handling with multiple simultaneous API requests.
- [ ] Prevent duplicate token refresh.
- [ ] Exponential backoff and retry.
- [ ] Search cancellation using flatMapLatest.
- [ ] Prevent unnecessary Compose recomposition.
- [ ] LazyColumn performance optimization.
- [ ] Android process death handling.
- [ ] Memory leak detection.
- [ ] Offline-first architecture.
- [ ] Pagination using Paging 3.
- [ ] Coroutine exception handling.
- [ ] Secure token storage.
- [ ] Application startup optimization.
- [ ] Concurrent Room database updates.
- [ ] Centralized API error handling.
- [ ] Sharing state across screens.
- [ ] Multiple Retrofit instances using Hilt.
- [ ] Biometric authentication.
- [ ] ANR and crash debugging.
- [ ] Scalable Android architecture design.

## 6. Final Interview Preparation Goal

For each scenario, be prepared to:

1. Explain the problem in your own words.
2. Identify the root cause.
3. Draw the architecture or execution flow.
4. Write Kotlin code without relying on notes.
5. Explain edge cases and failure scenarios.
6. Discuss performance and security implications.
7. Justify your technical decisions.

**Remember:** The goal is not just to know Android APIs. The goal is to demonstrate how you solve real-world engineering problems as a Senior Android Developer.