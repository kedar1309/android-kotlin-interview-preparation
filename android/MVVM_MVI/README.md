# MVI Architecture


<img src="images/MVVMMVI.png"
alt="MVVM_MVI Architecture LinkedIn Post"
width="900"/>

<img src="images/MVVM_MVI.png"
alt="MVVM_MVI Architecture LinkedIn Post"
width="600"/> 


# MVVM vs MVI Architecture in Android

## 1. Introduction

MVVM (Model–View–ViewModel) and MVI (Model–View–Intent) are architectural patterns used to structure Android applications.

Both patterns help separate UI logic from business logic and improve application maintainability, testability, and scalability.

The main difference is how they handle user actions, UI state, and data flow.

- **MVVM:** ViewModel manages UI-related state and exposes functions for UI interactions.
- **MVI:** User actions are represented as Intents, and the application follows a predictable, unidirectional state flow.

Both architectures can be implemented using Clean Architecture principles with three main layers:

1. Presentation Layer
2. Domain Layer
3. Data Layer

---

## 2. What is MVVM?

MVVM stands for:

- **Model:** Represents application data and the data layer.
- **View:** Displays the user interface.
- **ViewModel:** Manages UI-related data and handles UI interactions.

### How MVVM works

1. User interacts with the UI.
2. View calls a function in the ViewModel.
3. ViewModel invokes a Use Case or Repository.
4. Repository fetches data from API or local database.
5. Data is returned to the ViewModel.
6. ViewModel updates UI state using StateFlow or LiveData.
7. UI observes the state and updates automatically.

### MVVM Flow

```text
          USER ACTION
               |
               v
        +--------------+
        |     VIEW     |
        | Jetpack      |
        | Compose      |
        +--------------+
               |
               | Calls function
               v
        +--------------+
        |  VIEWMODEL   |
        |              |
        | Manages UI   |
        | State        |
        +--------------+
               |
               | Calls Use Case
               v
        +--------------+
        |  USE CASE    |
        |  (Domain)    |
        +--------------+
               |
               v
        +--------------+
        | REPOSITORY   |
        | (Interface)  |
        +--------------+
               |
               v
        +--------------+
        | DATA LAYER   |
        | Retrofit     |
        | Room         |
        +--------------+
               |
               v
        Data returned to ViewModel
               |
               v
        StateFlow / LiveData
               |
               v
        UI observes and updates
```

### MVVM Package Structure

```text
com.example.banking
│
├── presentation/
│   └── transactions/
│       ├── ui/
│       │   └── TransactionScreen.kt
│       │
│       ├── viewmodel/
│       │   └── TransactionViewModel.kt
│       │
│       └── state/
│           └── TransactionUiState.kt
│
├── domain/
│   ├── model/
│   │   └── Transaction.kt
│   │
│   ├── repository/
│   │   └── TransactionRepository.kt
│   │
│   └── usecase/
│       └── GetTransactionsUseCase.kt
│
└── data/
    ├── repository/
    │   └── TransactionRepositoryImpl.kt
    │
    ├── remote/
    │   ├── TransactionApi.kt
    │   └── TransactionDto.kt
    │
    ├── local/
    │   ├── TransactionDao.kt
    │   └── TransactionEntity.kt
    │
    └── mapper/
        └── TransactionMapper.kt
```

### MVVM Example

ViewModel:

```kotlin
class TransactionViewModel(
    private val getTransactions: GetTransactionsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(TransactionUiState())

    val uiState = _uiState.asStateFlow()

    fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }

            try {
                val result = getTransactions()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        transactions = result
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}
```

Compose UI:

```kotlin
@Composable
fun TransactionScreen(
    viewModel: TransactionViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
    }

    when {
        state.isLoading -> CircularProgressIndicator()

        state.error != null -> {
            Text(text = state.error ?: "")
        }

        else -> {
            LazyColumn {
                items(state.transactions) { transaction ->
                    Text(transaction.description)
                }
            }
        }
    }
}
```

---

## 3. What is MVI?

MVI stands for:

- **Model:** Represents the current UI state.
- **View:** Displays the UI and sends user actions.
- **Intent:** Represents an action or event initiated by the user.

MVI follows Unidirectional Data Flow (UDF).

The main idea is that user actions are processed in a predictable way, producing a new immutable UI state.

### Important MVI Components

| Component | Responsibility |
|---|---|
| View | Displays UI and sends user actions |
| Intent | Represents user actions |
| ViewModel | Processes Intents and coordinates operations |
| UI State (Model) | Represents the current screen state |
| Reducer | Calculates the next state (optional) |
| Effect | Handles one-time events such as navigation or Snackbar |

### How MVI works

1. User interacts with the UI.
2. UI sends an Intent to the ViewModel.
3. ViewModel processes the Intent.
4. ViewModel calls the appropriate Use Case.
5. Use Case communicates with the Repository.
6. Repository fetches data from API or database.
7. ViewModel updates the immutable UI state.
8. UI observes the new state and recomposes.

### MVI Flow

```text
           USER ACTION
                |
                v
         +--------------+
         |     VIEW     |
         | Jetpack      |
         | Compose      |
         +--------------+
                |
                | Sends Intent
                v
         +--------------+
         |    INTENT    |
         | Load / Retry |
         | Select       |
         +--------------+
                |
                v
         +--------------+
         |  VIEWMODEL   |
         |              |
         | Processes    |
         | Intent       |
         +--------------+
                |
                | Calls Use Case
                v
         +--------------+
         |  USE CASE    |
         +--------------+
                |
                v
         +--------------+
         | REPOSITORY   |
         | (Interface)  |
         +--------------+
                |
                v
         +--------------+
         | DATA LAYER   |
         | Retrofit     |
         | Room         |
         +--------------+
                |
                v
         Data returned
                |
                v
         +--------------+
         |   REDUCER    |
         |  (Optional)  |
         +--------------+
                |
                v
         +--------------+
         |  NEW STATE   |
         | Immutable    |
         +--------------+
                |
                v
         +--------------+
         |     VIEW     |
         | Observes     |
         | StateFlow    |
         +--------------+
                |
                v
          UI RECOMPOSES
```

### MVI Package Structure

```text
com.example.banking
│
├── presentation/
│   └── transactions/
│       │
│       ├── ui/
│       │   └── TransactionScreen.kt
│       │
│       ├── viewmodel/
│       │   └── TransactionViewModel.kt
│       │
│       ├── intent/
│       │   └── TransactionIntent.kt
│       │
│       ├── state/
│       │   └── TransactionUiState.kt
│       │
│       ├── effect/
│       │   └── TransactionEffect.kt
│       │
│       └── reducer/
│           └── TransactionReducer.kt
│
├── domain/
│   ├── model/
│   │   └── Transaction.kt
│   │
│   ├── repository/
│   │   └── TransactionRepository.kt
│   │
│   └── usecase/
│       └── GetTransactionsUseCase.kt
│
└── data/
    ├── repository/
    │   └── TransactionRepositoryImpl.kt
    │
    ├── remote/
    │   ├── TransactionApi.kt
    │   └── TransactionDto.kt
    │
    ├── local/
    │   ├── TransactionDao.kt
    │   └── TransactionEntity.kt
    │
    └── mapper/
        └── TransactionMapper.kt
```

### MVI Example

Intent:

```kotlin
sealed interface TransactionIntent {

    data object LoadTransactions : TransactionIntent

    data object Retry : TransactionIntent

    data class SelectTransaction(
        val id: String
    ) : TransactionIntent
}
```

UI State:

```kotlin
data class TransactionUiState(
    val isLoading: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val error: String? = null
)
```

Effect:

```kotlin
sealed interface TransactionEffect {

    data class ShowError(
        val message: String
    ) : TransactionEffect

    data class NavigateToDetails(
        val id: String
    ) : TransactionEffect
}
```

ViewModel:

```kotlin
class TransactionViewModel(
    private val getTransactions: GetTransactionsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(TransactionUiState())

    val uiState = _uiState.asStateFlow()

    fun onIntent(intent: TransactionIntent) {
        when (intent) {
            TransactionIntent.LoadTransactions,
            TransactionIntent.Retry -> loadTransactions()

            is TransactionIntent.SelectTransaction -> {
                // Handle selection
            }
        }
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val result = getTransactions()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        transactions = result
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}
```

Compose UI:

```kotlin
@Composable
fun TransactionScreen(
    viewModel: TransactionViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onIntent(
            TransactionIntent.LoadTransactions
        )
    }

    when {
        state.isLoading -> CircularProgressIndicator()

        state.error != null -> {
            Button(
                onClick = {
                    viewModel.onIntent(
                        TransactionIntent.Retry
                    )
                }
            ) {
                Text("Retry")
            }
        }

        else -> {
            LazyColumn {
                items(state.transactions) { transaction ->
                    Text(transaction.description)
                }
            }
        }
    }
}
```

---

## 4. MVVM vs MVI – Side-by-Side Comparison

| Feature | MVVM | MVI |
|---|---|---|
| Full Form | Model–View–ViewModel | Model–View–Intent |
| Main Concept | Separation of UI and business logic | Unidirectional Data Flow |
| User Actions | View calls ViewModel functions | View sends Intents |
| UI State | ViewModel exposes UI state | Single immutable UI State is commonly used |
| State Management | Flexible state updates | Predictable state transitions |
| State Updates | Can be organized in different ways | Usually centralized through state updates or a Reducer |
| Reducer | Not typically required | Optional |
| One-Time Events | Can use SharedFlow or Channel | Often modeled as Effects using SharedFlow or Channel |
| Complexity | Relatively simple | More structured, potentially more boilerplate |
| Best Suited For | Simple to moderately complex screens | Complex state-driven screens |

**Important:** Both MVVM and MVI can follow Unidirectional Data Flow. MVI makes the Intent → State flow more explicit; UDF is not exclusive to MVI.

---

## 5. Same Domain and Data Layers in Both Architectures

One important concept is that the Domain and Data layers can remain identical in MVVM and MVI.

### Domain Layer

```text
domain/
├── model/
│   └── Transaction.kt
│
├── repository/
│   └── TransactionRepository.kt
│
└── usecase/
    └── GetTransactionsUseCase.kt
```

Responsibilities:

- Contains business models.
- Defines repository interfaces.
- Contains business use cases.
- Remains independent of UI and data-source implementations.

### Data Layer

```text
data/
├── repository/
│   └── TransactionRepositoryImpl.kt
│
├── remote/
│   ├── TransactionApi.kt
│   └── TransactionDto.kt
│
├── local/
│   ├── TransactionDao.kt
│   └── TransactionEntity.kt
│
└── mapper/
    └── TransactionMapper.kt
```

Responsibilities:

- Implements repository interfaces.
- Communicates with APIs using Retrofit.
- Handles local storage using Room.
- Maps DTOs and database entities into domain models.

The main architectural difference is in the Presentation layer.

---

## 6. Advantages and Disadvantages

### MVVM

**Advantages**

- Simple and easy to understand.
- Less boilerplate.
- Easy integration with Jetpack Compose.
- Good separation of concerns.
- Easier for smaller teams and straightforward screens.

**Disadvantages**

- State updates can become scattered if not organized properly.
- Complex screens may require additional state-management conventions.
- Large ViewModels can become difficult to maintain if responsibilities are not separated.

### MVI

**Advantages**

- Predictable state management.
- Explicit user actions through Intents.
- Clear unidirectional data flow.
- Easier to reason about state transitions.
- Useful for complex UI interactions.

**Disadvantages**

- More boilerplate.
- Requires clear state and event design.
- Large Intent and State classes can become difficult to maintain.
- May be unnecessarily complex for simple screens.

---

## 7. When Should We Use MVVM or MVI?

| Scenario | Recommended Approach |
|---|---|
| Simple login screen | MVVM |
| Basic profile screen | MVVM |
| Simple list and detail screen | MVVM |
| Complex payment workflow | MVI can be useful |
| Multiple filters and sorting | MVI can be useful |
| Complex multi-step form | MVI can be useful |
| Screens with many UI states and interactions | MVI can be useful |

These are recommendations, not strict rules. Both patterns can support simple and complex screens when designed properly.

---

## 8. Interview Questions

### Basic Questions

1. What is MVVM architecture?
2. What is MVI architecture?
3. What is the difference between MVVM and MVI?
4. What is Unidirectional Data Flow?
5. What is the role of ViewModel?

### Intermediate Questions

6. Why do we use StateFlow in Android?
7. What is the difference between StateFlow and SharedFlow?
8. What is the purpose of Intent in MVI?
9. What is the difference between UI State and UI Effect?
10. What is a Reducer in MVI?
11. Is a Reducer mandatory in MVI?
12. How do you handle API errors in both architectures?

### Advanced Questions

13. How would you design a complex banking transaction screen using MVI?
14. How do you prevent duplicate API calls?
15. How do you handle multiple simultaneous user actions?
16. How do you test ViewModels in MVVM and MVI?
17. Can MVVM follow Unidirectional Data Flow?
18. Can MVVM and MVI use the same Domain and Data layers?

---

## 9. Interview Talking Points

When explaining the difference in an interview, focus on these points:

**MVVM:**

- View displays the UI.
- ViewModel manages UI state and exposes functions.
- User actions invoke ViewModel functions.
- StateFlow or LiveData communicates state changes to the UI.

**MVI:**

- View displays the UI.
- User actions are represented as Intents.
- ViewModel processes Intents.
- New immutable UI State is produced.
- Effects handle one-time events such as navigation and Snackbar messages.
- UI observes the new state and recomposes.

### Most Important Difference

MVVM focuses on separating UI responsibilities using View and ViewModel.

MVI emphasizes explicit user actions, predictable state transitions, and Unidirectional Data Flow.

Both can use the same Clean Architecture layers.

---

## 10. Final Takeaway

**MVVM = View + ViewModel + UI State**

**MVI = Intent + State + Unidirectional Data Flow**

Both architectures help build maintainable, testable, and scalable Android applications.

The right choice depends on application complexity, UI state requirements, and team preferences.

**Interview Tip:** When asked about MVVM vs MVI, draw the Presentation, Domain, and Data layers first. Then explain that the main difference is how the Presentation layer handles user actions and UI state.