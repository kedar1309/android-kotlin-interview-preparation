# Android – Top 20 Scenario-Based Coding Patterns

This document covers 20 practical Kotlin coding patterns frequently used in Senior Android Developer interviews.

**Primary language:** Kotlin

**Focus areas:** Coroutines, Flow, Jetpack Compose, Retrofit, OkHttp, Room, MVVM and Android Lifecycle.

---

# 1. Debounce Search API

**Scenario:** User types quickly in a search field. Avoid making an API request for every character.

**Concepts:** Flow, debounce, flatMapLatest.

```kotlin
private val searchQuery = MutableStateFlow("")

val searchResults = searchQuery
    .debounce(500)
    .distinctUntilChanged()
    .flatMapLatest { query ->
        if (query.isBlank()) {
            flowOf(emptyList())
        } else {
            repository.searchUsers(query)
        }
    }
    .stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

fun onSearchQueryChanged(query: String) {
    searchQuery.value = query
}
```

**Interview explanation:**
- `debounce(500)` waits for 500ms of inactivity.
- `distinctUntilChanged()` prevents duplicate queries.
- `flatMapLatest()` cancels the previous search when a new query arrives.

# 2. Prevent Multiple Button Clicks

**Scenario:** User taps the Submit button multiple times, resulting in duplicate API requests.

**Concepts:** Jetpack Compose, State, Coroutines.

```kotlin
@Composable
fun SubmitButton(
    onSubmit: suspend () -> Unit
) {
    var isLoading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    Button(
        enabled = !isLoading,
        onClick = {
            if (isLoading) return@Button

            scope.launch {
                isLoading = true

                try {
                    onSubmit()
                } finally {
                    isLoading = false
                }
            }
        }
    ) {
        Text(
            if (isLoading) "Submitting..."
            else "Submit"
        )
    }
}
```

**Interview explanation:**
- Disable the button while processing.
- Prevent duplicate submissions.
- Use `finally` to restore the button state.
- Backend should also support idempotency for important operations such as payments.

# 3. Prevent Duplicate Token Refresh

**Scenario:** Multiple API requests return 401 simultaneously. Prevent multiple refresh-token requests.

**Concepts:** Mutex, Coroutines, Synchronization.

```kotlin
class TokenManager(
    private val api: AuthApi
) {
    private val mutex = Mutex()

    private var accessToken: String? = null

    suspend fun getValidToken(): String {
        return mutex.withLock {

            accessToken?.let {
                return@withLock it
            }

            val newToken = api.refreshToken()

            accessToken = newToken.accessToken

            newToken.accessToken
        }
    }
}
```

**Interview explanation:**

This demonstrates serialized access to token refresh. In production, also check whether another request has already refreshed the token before acquiring the lock, and persist rotated credentials atomically.

# 4. Exponential Backoff Retry

**Scenario:** API fails because of temporary network problems. Retry with increasing delays.

**Concepts:** Coroutines, Retry, delay.

```kotlin
suspend fun <T> retryApi(
    maxRetries: Int = 3,
    block: suspend () -> T
): T {

    var delayTime = 1000L

    repeat(maxRetries) { attempt ->

        try {
            return block()
        } catch (e: IOException) {

            if (attempt == maxRetries - 1) {
                throw e
            }

            delay(delayTime)

            delayTime *= 2
        }
    }

    return block()
}
```

**Interview explanation:**

Retry delays:

```text
Attempt 1 = 1 second
Attempt 2 = 2 seconds
Attempt 3 = 4 seconds
```

In production, add random jitter and retry only transient failures. Respect server `Retry-After` instructions when applicable.

# 5. Cancel Previous API Request

**Scenario:** User changes a search query while the previous API request is still running.

**Concepts:** flatMapLatest, Flow, Cancellation.

```kotlin
val results = searchQuery
    .debounce(300)
    .flatMapLatest { query ->
        flow {
            emit(repository.search(query))
        }
    }
```

**Interview explanation:**

`flatMapLatest()` cancels the previous inner flow when a new query arrives. The underlying network call must support cancellation for the request itself to stop.

# 6. Parallel API Calls

**Scenario:** Load user details, orders, and notifications simultaneously.

**Concepts:** async, await, coroutineScope.

```kotlin
suspend fun loadDashboard() = coroutineScope {

    val user = async {
        api.getUser()
    }

    val orders = async {
        api.getOrders()
    }

    val notifications = async {
        api.getNotifications()
    }

    Dashboard(
        user = user.await(),
        orders = orders.await(),
        notifications = notifications.await()
    )
}
```

**Interview explanation:**
- `async` starts concurrent operations.
- `await()` retrieves results.
- `coroutineScope` provides structured concurrency.
- A child failure cancels the regular coroutine scope.

# 7. Handle Multiple Coroutine Failures

**Scenario:** One API call fails, but other independent operations should continue.

**Concepts:** supervisorScope, async, runCatching.

```kotlin
suspend fun loadDashboard() = supervisorScope {

    val user = async {
        runCatching {
            api.getUser()
        }
    }

    val orders = async {
        runCatching {
            api.getOrders()
        }
    }

    val userResult = user.await()
    val ordersResult = orders.await()

    DashboardResult(
        user = userResult.getOrNull(),
        orders = ordersResult.getOrNull()
    )
}
```

**Interview explanation:**
- `supervisorScope` prevents one child failure from automatically cancelling sibling coroutines.
- `runCatching` converts individual failures into results.
- Cancellation should still be propagated rather than accidentally swallowed.

# 8. Prevent Unnecessary Compose Recomposition

**Scenario:** A button should appear only after the user scrolls down.

**Concepts:** derivedStateOf, LazyListState.

```kotlin
@Composable
fun UserList() {

    val listState = rememberLazyListState()

    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0
        }
    }

    Box {
        LazyColumn(state = listState) {
            items(100) {
                Text("Item $it")
            }
        }

        if (showButton) {
            Button(onClick = {
                // Scroll to top
            }) {
                Text("Back to Top")
            }
        }
    }
}
```

**Interview explanation:**

`derivedStateOf` is useful when the derived result changes less frequently than its input state.

# 9. Handle API Loading, Success and Error

**Scenario:** UI should display loading, data, or error based on API response.

**Concepts:** Sealed Interface, StateFlow, ViewModel.

```kotlin
sealed interface UiState<out T> {

    data object Loading : UiState<Nothing>

    data class Success<T>(
        val data: T
    ) : UiState<T>

    data class Error(
        val message: String
    ) : UiState<Nothing>
}
```

ViewModel:

```kotlin
private val _uiState =
    MutableStateFlow<UiState<List<User>>>(
        UiState.Loading
    )

val uiState = _uiState.asStateFlow()

fun loadUsers() {
    viewModelScope.launch {
        _uiState.value = UiState.Loading

        try {
            val users = repository.getUsers()

            _uiState.value = UiState.Success(users)

        } catch (e: IOException) {
            _uiState.value =
                UiState.Error("Network error")
        }
    }
}
```

**Interview explanation:**

A sealed interface represents mutually exclusive UI states and makes UI handling predictable.

# 10. Implement Pagination

**Scenario:** Load more records when the user reaches the end of a list.

**Concepts:** Paging 3, LazyColumn.

```kotlin
@Composable
fun UserScreen(
    users: LazyPagingItems<User>
) {
    LazyColumn {
        items(
            count = users.itemCount
        ) { index ->

            users[index]?.let { user ->
                Text(user.name)
            }
        }

        if (
            users.loadState.append is LoadState.Loading
        ) {
            item {
                CircularProgressIndicator()
            }
        }
    }
}
```

**Interview explanation:**
- Use Paging 3 for large datasets.
- Paging handles loading pages.
- `LazyPagingItems` integrates with Compose.
- Handle refresh and append errors separately.

# 11. Handle Network Timeout

**Scenario:** API requests take too long and should fail after a specified duration.

**Concepts:** OkHttp, Timeout.

```kotlin
val client = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .callTimeout(60, TimeUnit.SECONDS)
    .build()
```

**Interview explanation:**
- Connect timeout: Establish connection.
- Read timeout: Wait for response data.
- Write timeout: Send request data.
- Call timeout: Overall call duration.

# 12. Handle Android Process Death

**Scenario:** Android kills the application process in the background. Restore the screen state when the user returns.

**Concepts:** SavedStateHandle, ViewModel.

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var searchQuery by savedStateHandle
        .saveable {
            mutableStateOf("")
        }

    fun updateSearch(query: String) {
        searchQuery = query
    }
}
```

**Interview explanation:**
- ViewModel survives configuration changes.
- SavedStateHandle helps restore small amounts of UI state after system-initiated process recreation.
- Use Room or DataStore for persistent application data.

# 13. Prevent Memory Leaks

**Scenario:** A listener remains registered after the screen is destroyed.

**Concepts:** DisposableEffect, Cleanup.

```kotlin
@Composable
fun LocationScreen(
    locationManager: LocationManager
) {

    DisposableEffect(locationManager) {

        val listener = LocationListener {
            // Handle location update
        }

        locationManager.register(listener)

        onDispose {
            locationManager.unregister(listener)
        }
    }
}
```

**Interview explanation:**

`DisposableEffect` provides cleanup when the composable leaves the composition or its key changes.

# 14. Offline-First Data Handling

**Scenario:** Application should display cached data when internet connectivity is unavailable.

**Concepts:** Room, Repository, Flow.

```kotlin
class UserRepository(
    private val api: UserApi,
    private val dao: UserDao
) {

    fun observeUsers() = dao.getUsers()

    suspend fun refreshUsers() {
        val users = api.getUsers()

        dao.withTransaction {
            dao.clearUsers()
            dao.insertUsers(users)
        }
    }
}
```

**Interview explanation:**

- Room acts as the local source of truth.
- UI observes database changes through Flow.
- Network refresh updates the database.
- WorkManager can schedule reliable background synchronization.

# 15. Handle Concurrent Database Updates

**Scenario:** Multiple database operations must execute atomically.

**Concepts:** Room, Transactions.

```kotlin
@Dao
interface AccountDao {

    @Transaction
    suspend fun transferMoney(
        fromId: Int,
        toId: Int,
        amount: Double
    ) {
        debit(fromId, amount)
        credit(toId, amount)
    }

    @Query("""
        UPDATE account
        SET balance = balance - :amount
        WHERE id = :id AND balance >= :amount
    """)
    suspend fun debit(
        id: Int,
        amount: Double
    )

    @Query("""
        UPDATE account
        SET balance = balance + :amount
        WHERE id = :id
    """)
    suspend fun credit(
        id: Int,
        amount: Double
    )
}
```

**Interview explanation:**

- `@Transaction` ensures the operations execute atomically.
- Validate that the debit succeeded before crediting.
- Check affected row counts.
- Use appropriate constraints and business validation.

# 16. Share State Across Multiple Screens

**Scenario:** Profile and Dashboard screens need the same user information.

**Concepts:** StateFlow, Repository, ViewModel.

```kotlin
class UserRepository {

    private val _user =
        MutableStateFlow<User?>(null)

    val user = _user.asStateFlow()

    fun updateUser(user: User) {
        _user.value = user
    }
}
```

ViewModel:

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(
    repository: UserRepository
) : ViewModel() {

    val user = repository.user
}
```

**Interview explanation:**

A shared repository provides a common source of truth. Each screen can observe the same state through its ViewModel.

# 17. Inject Multiple Retrofit Instances

**Scenario:** Application communicates with two backend APIs having different base URLs.

**Concepts:** Hilt, Qualifier, Provides.

```kotlin
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthApi

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PaymentApi
```

Module:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @AuthApi
    @Provides
    @Singleton
    fun provideAuthRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://auth.example.com/")
            .build()
    }

    @PaymentApi
    @Provides
    @Singleton
    fun providePaymentRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://payment.example.com/")
            .build()
    }
}
```

**Interview explanation:**

Custom qualifiers distinguish dependencies of the same type.

# 18. Secure Token Storage

**Scenario:** Store authentication tokens securely instead of plain text.

**Concepts:** Android Keystore, AES-GCM.

```kotlin
fun encryptToken(
    token: String,
    secretKey: SecretKey
): Pair<ByteArray, ByteArray> {

    val cipher = Cipher.getInstance(
        "AES/GCM/NoPadding"
    )

    cipher.init(
        Cipher.ENCRYPT_MODE,
        secretKey
    )

    val encrypted = cipher.doFinal(
        token.toByteArray()
    )

    return encrypted to cipher.iv
}
```

**Interview explanation:**

- Generate the key using Android Keystore.
- Encrypt sensitive token data.
- Store ciphertext and IV in private storage.
- Never hardcode encryption keys.
- Use a unique IV for every encryption operation with the same key.

# 19. Prevent Duplicate API Requests

**Scenario:** Multiple UI events trigger the same API request before the previous request completes.

**Concepts:** Job, Coroutine, ViewModel.

```kotlin
private var loadJob: Job? = null

fun loadUsers() {

    if (loadJob?.isActive == true) return

    loadJob = viewModelScope.launch {

        try {
            val users = repository.getUsers()

            // Update UI state

        } catch (e: Exception) {
            // Handle error
        }
    }
}
```

**Interview explanation:**

- Check whether a request is already running.
- Avoid duplicate execution.
- Cancel or replace existing jobs when required.
- Use backend idempotency for operations that must not execute twice.

# 20. Handle One-Time UI Events

**Scenario:** Show Snackbar or navigate to another screen after a successful operation without replaying the event unnecessarily.

**Concepts:** SharedFlow, ViewModel, Compose.

ViewModel:

```kotlin
private val _events = MutableSharedFlow<UiEvent>()

val events = _events.asSharedFlow()

fun submit() {
    viewModelScope.launch {
        repository.submit()

        _events.emit(
            UiEvent.ShowSnackbar("Success")
        )
    }
}

sealed interface UiEvent {
    data class ShowSnackbar(
        val message: String
    ) : UiEvent
}
```

Compose:

```kotlin
LaunchedEffect(Unit) {
    viewModel.events.collect { event ->

        when (event) {
            is UiEvent.ShowSnackbar -> {
                snackbarHostState.showSnackbar(
                    event.message
                )
            }
        }
    }
}
```

**Interview explanation:**

- StateFlow represents current UI state.
- SharedFlow can communicate one-time events.
- Lifecycle-aware collection is important.
- Configure replay and buffering based on event delivery requirements.

---

# Quick Revision – 20 Coding Patterns

| # | Scenario | Kotlin Concept |
|---:|---|---|
| 1 | Debounce search | debounce + flatMapLatest |
| 2 | Multiple button taps | Loading state |
| 3 | Duplicate token refresh | Mutex |
| 4 | Exponential backoff | Retry + delay |
| 5 | Cancel previous request | flatMapLatest |
| 6 | Parallel API calls | async + await |
| 7 | Multiple coroutine failures | supervisorScope |
| 8 | Optimize recomposition | derivedStateOf |
| 9 | Loading / Success / Error | Sealed Interface |
| 10 | Pagination | Paging 3 |
| 11 | Network timeout | OkHttp |
| 12 | Process death | SavedStateHandle |
| 13 | Memory leaks | DisposableEffect |
| 14 | Offline-first | Room + Flow |
| 15 | Database transaction | @Transaction |
| 16 | Shared screen state | StateFlow |
| 17 | Multiple Retrofit instances | Hilt Qualifier |
| 18 | Secure token storage | Android Keystore |
| 19 | Duplicate API requests | Job |
| 20 | One-time UI events | SharedFlow |

# Interview Preparation Strategy

Practice these coding patterns in three rounds:

**Round 1 – Must Know**
- Debounce search.
- Multiple button taps.
- Token refresh with Mutex.
- Exponential backoff.
- flatMapLatest.
- Parallel API calls.
- Coroutine exception handling.

**Round 2 – Senior Android**
- Compose recomposition.
- Pagination.
- Process death.
- Offline-first architecture.
- Room transactions.
- Shared state.
- Multiple Retrofit instances.

**Round 3 – Advanced**
- Secure token storage.
- Memory leak prevention.
- API request deduplication.
- One-time UI events.
- Network timeout handling.

**Final Goal:**

For every scenario, be able to explain:

1. What problem are you solving?
2. Why does this problem happen?
3. Which Kotlin or Android API would you use?
4. How would you implement it?
5. What edge cases would you handle?
6. What would you improve for production?

**Interview Tip:** Do not just memorize these snippets. Practice writing them from scratch and explaining the trade-offs. Interviewers are more interested in your reasoning than simply remembering API names.