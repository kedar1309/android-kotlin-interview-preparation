# Clean Architecture in Android


![Clean Architecture in Android](images/Clean.png)


## 1. What is Clean Architecture?

**Clean Architecture** is a software design approach that separates an application into independent layers, where each layer has a clearly defined responsibility.

The main goal is to make the application:

- Easy to maintain
- Easy to test
- Easy to scale
- Independent of frameworks and libraries
- Less tightly coupled
- Easier to modify without affecting other layers

In Android, Clean Architecture is commonly implemented using three main layers:

1. **Presentation Layer**
2. **Domain Layer**
3. **Data Layer**

Each layer has a specific responsibility.

---

## 2. Why Do We Need Clean Architecture?

Imagine we are developing a banking application.

The application needs to:
- Display transaction details.
- Fetch transactions from a backend API.
- Store transaction data locally.
- Apply business rules.
- Handle loading and error states.

If we put all this logic inside an Activity or ViewModel, the code becomes difficult to maintain and test.

Clean Architecture separates these responsibilities into different layers.

### Without Clean Architecture

```text
Activity
   |
   |-- API Call
   |-- Business Logic
   |-- Database Operations
   |-- UI Updates
   |
   v
Difficult to Maintain
```

### With Clean Architecture

```text
          Presentation Layer
                  |
                  v
             Domain Layer
                  |
                  v
              Data Layer
                  |
          +-------+-------+
          |               |
          v               v
       Remote API      Local DB
```

Each layer has a separate responsibility.

---

## 3. Three Main Layers of Clean Architecture

### 3.1 Presentation Layer

The Presentation Layer is responsible for displaying information to the user and handling user interactions.

**Responsibilities:**
- Display UI.
- Handle user actions.
- Observe UI state.
- Update the screen.
- Handle loading, success, and error states.

**Common Android components:**
- Activity
- Fragment
- Jetpack Compose
- ViewModel
- UI State

**Example package structure:**

```text
presentation/
    transactions/
        ui/
            TransactionScreen.kt
        viewmodel/
            TransactionViewModel.kt
        state/
            TransactionUiState.kt
```

**Example: TransactionViewModel**

```kotlin
class TransactionViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(TransactionUiState())

    val uiState = _uiState.asStateFlow()

    fun loadTransactions() {
        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val transactions =
                    getTransactionsUseCase()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        transactions = transactions
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
            }
        }
    }
}
```

The ViewModel does not directly call Retrofit or Room. It communicates with the Domain Layer through a Use Case.

---

### 3.2 Domain Layer

The Domain Layer contains the application's business logic.

It is the most important layer in Clean Architecture because it defines what the application actually does.

**Responsibilities:**
- Define business rules.
- Define use cases.
- Define repository interfaces.
- Contain domain models.
- Remain independent of Android frameworks and external libraries.

**Common components:**

1. Use Cases
2. Repository Interfaces
3. Domain Models

**Example package structure:**

```text
domain/
    model/
        Transaction.kt
    repository/
        TransactionRepository.kt
    usecase/
        GetTransactionsUseCase.kt
```

#### A. Domain Model

```kotlin
data class Transaction(
    val id: String,
    val amount: Double,
    val description: String
)
```

This represents the business model used by the Domain Layer.

#### B. Repository Interface

```kotlin
interface TransactionRepository {

    suspend fun getTransactions(): List<Transaction>
}
```

The Domain Layer defines what data it needs without knowing where that data comes from.

#### C. Use Case

```kotlin
class GetTransactionsUseCase(
    private val repository: TransactionRepository
) {

    suspend operator fun invoke(): List<Transaction> {
        return repository.getTransactions()
    }
}
```

A Use Case represents a specific business operation.

**Example:** GetTransactionsUseCase fetches the transactions required by the application.

---

### 3.3 Data Layer

The Data Layer is responsible for retrieving and managing application data.

It implements the repository interfaces defined in the Domain Layer.

**Responsibilities:**
- Make API calls.
- Access local databases.
- Manage data sources.
- Convert DTOs and database entities into domain models.
- Implement repository interfaces.

**Common Android technologies:**
- Retrofit
- OkHttp
- Room
- DataStore
- Kotlin Coroutines
- Flow

**Example package structure:**

```text
data/
    repository/
        TransactionRepositoryImpl.kt
    remote/
        TransactionApi.kt
        TransactionDto.kt
    local/
        TransactionDao.kt
        TransactionEntity.kt
    mapper/
        TransactionMapper.kt
```

#### A. API Interface

```kotlin
interface TransactionApi {

    @GET("transactions")
    suspend fun getTransactions(): List<TransactionDto>
}
```

#### B. DTO Model

DTO stands for Data Transfer Object.

It represents the structure of data received from the backend API.

```kotlin
data class TransactionDto(
    val id: String,
    val amount: Double,
    val description: String
)
```

#### C. Repository Implementation

```kotlin
class TransactionRepositoryImpl(
    private val api: TransactionApi
) : TransactionRepository {

    override suspend fun getTransactions(): List<Transaction> {

        return api.getTransactions().map { dto ->

            Transaction(
                id = dto.id,
                amount = dto.amount,
                description = dto.description
            )
        }
    }
}
```

The Data Layer implements the repository interface and converts API data into domain models.

---

## 4. Complete Clean Architecture Flow

Let's understand how all three layers communicate.

Consider a user opening the transaction screen.

```text
             User Opens Screen
                    |
                    v
              Compose UI
                    |
                    v
              ViewModel
                    |
                    v
          GetTransactionsUseCase
                    |
                    v
         TransactionRepository
             (Interface)
                    |
                    v
       TransactionRepositoryImpl
                    |
                    v
             TransactionApi
                    |
                    v
              Backend API
                    |
                    v
            TransactionDto
                    |
                    v
              Mapper
                    |
                    v
          Domain Transaction
                    |
                    v
             ViewModel
                    |
                    v
             StateFlow
                    |
                    v
              Compose UI
```

### Step-by-Step Explanation

1. User opens the transaction screen.
2. Compose UI asks the ViewModel to load transactions.
3. ViewModel calls GetTransactionsUseCase.
4. Use Case calls the TransactionRepository interface.
5. Data Layer provides the repository implementation.
6. Repository implementation calls the API.
7. API returns transaction DTOs.
8. Mapper converts DTOs into domain models.
9. Repository returns domain models.
10. ViewModel updates the StateFlow.
11. Compose observes the updated state and recomposes the UI.

---

## 5. Recommended Android Project Structure

Here is an example package structure using MVVM + Clean Architecture.

```text
com.example.banking/
│
├── presentation/
│   └── transactions/
│       ├── ui/
│       │   └── TransactionScreen.kt
│       ├── viewmodel/
│       │   └── TransactionViewModel.kt
│       └── state/
│           └── TransactionUiState.kt
│
├── domain/
│   ├── model/
│   │   └── Transaction.kt
│   ├── repository/
│   │   └── TransactionRepository.kt
│   └── usecase/
│       └── GetTransactionsUseCase.kt
│
├── data/
│   ├── repository/
│   │   └── TransactionRepositoryImpl.kt
│   ├── remote/
│   │   ├── TransactionApi.kt
│   │   └── TransactionDto.kt
│   ├── local/
│   │   ├── TransactionDao.kt
│   │   └── TransactionEntity.kt
│   └── mapper/
│       └── TransactionMapper.kt
│
└── di/
    └── AppModule.kt
```

### What Does Each Folder Contain?

| Folder | Responsibility |
|---|---|
| presentation | UI, ViewModel, UI state |
| domain/model | Business models |
| domain/repository | Repository interfaces |
| domain/usecase | Business operations |
| data/repository | Repository implementations |
| data/remote | API interfaces and DTOs |
| data/local | Room database and entities |
| data/mapper | Data conversion |
| di | Dependency injection configuration |

---

## 6. Dependency Rule in Clean Architecture

One of the most important principles of Clean Architecture is the **Dependency Rule**.

Dependencies should point inward toward the Domain Layer.

```text
Presentation Layer
        |
        v
   Domain Layer
        ^
        |
    Data Layer
```

### Important Points

- Presentation depends on Domain.
- Data depends on Domain.
- Domain should not depend on Presentation.
- Domain should not depend on Data.
- Domain should not depend on Android frameworks, Retrofit, or Room.

### Why Is This Important?

Suppose we replace Retrofit with another networking library.

If our business logic depends only on the repository interface, we can change the API implementation without modifying the Domain Layer or ViewModel.

This reduces coupling and makes the application easier to maintain.

---

## 7. Dependency Injection with Hilt

Hilt can be used to provide dependencies between layers.

Example:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        implementation: TransactionRepositoryImpl
    ): TransactionRepository
}
```

Provide the Use Case:

```kotlin
@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides
    fun provideGetTransactionsUseCase(
        repository: TransactionRepository
    ): GetTransactionsUseCase {
        return GetTransactionsUseCase(repository)
    }
}
```

Hilt helps create and manage dependencies without manually constructing objects throughout the application.

---

## 8. Advantages of Clean Architecture

| Advantage | Explanation |
|---|---|
| Maintainability | Changes are isolated within layers |
| Testability | Business logic can be tested independently |
| Scalability | New features can be added more easily |
| Reusability | Use Cases can be reused |
| Low Coupling | Layers depend on abstractions |
| Flexibility | Data sources and frameworks can be replaced |

---

## 9. Disadvantages of Clean Architecture

Clean Architecture also has some trade-offs.

- More files and packages.
- Additional boilerplate code.
- More initial development effort.
- Can be unnecessarily complex for small applications.
- Requires developers to understand dependency direction.

**Interview Tip:** Clean Architecture is useful for applications with complex business logic, multiple data sources, and long-term maintenance requirements. Apply it pragmatically rather than creating unnecessary layers for every small feature.

---

## 10. MVVM vs Clean Architecture

These concepts are related but solve different problems.

| MVVM | Clean Architecture |
|---|---|
| Presentation architecture pattern | Overall application architecture |
| Separates View, ViewModel, and Model responsibilities | Separates Presentation, Domain, and Data responsibilities |
| Focuses on UI and state management | Focuses on dependency direction and separation of concerns |
| Can be used without Domain and Data layers | Can use MVVM in its Presentation Layer |

### Can We Use MVVM and Clean Architecture Together?

Yes. This is a common Android architecture approach.

```text
       Clean Architecture
                |
      +---------+---------+
      |         |         |
      v         v         v
 Presentation  Domain    Data
      |
      v
     MVVM
      |
  +---+------+
  |          |
 View     ViewModel
```

MVVM handles presentation responsibilities, while Clean Architecture separates the entire application into layers.

---

## 11. MVVM vs MVI with Clean Architecture

Both MVVM and MVI can be used with the same Domain and Data Layers.

| MVVM | MVI |
|---|---|
| UI calls ViewModel functions | UI sends Intents |
| ViewModel manages UI state | ViewModel processes intents and updates state |
| Flexible state handling | Explicit, predictable state transitions |
| Often simpler to implement | Can require more boilerplate |

Example MVI presentation structure:

```text
presentation/
    transactions/
        ui/
        intent/
        state/
        effect/
        viewmodel/
```

The Domain and Data Layers can remain unchanged.

---

## 12. Important Interview Questions

### Q1. What is Clean Architecture in Android?

Clean Architecture is a design approach that separates an application into independent layers, such as Presentation, Domain, and Data, to improve maintainability, testability, and scalability.

### Q2. What are the three main layers?

1. Presentation Layer
2. Domain Layer
3. Data Layer

### Q3. What is the responsibility of the Domain Layer?

It contains business logic, Use Cases, domain models, and repository interfaces.

### Q4. Why do we need Use Cases?

Use Cases represent individual business operations and help keep business logic separate from the ViewModel and data sources.

### Q5. What is the Repository Pattern?

The Repository Pattern provides an abstraction between the business logic and the actual data sources.

It hides whether data comes from an API, database, or cache.

### Q6. Why should the Domain Layer not depend on Retrofit or Room?

The Domain Layer should remain independent of external frameworks and data implementation details. This makes business logic easier to test and maintain.

### Q7. Can we use Clean Architecture without MVVM?

Yes. Clean Architecture defines application layers and dependency direction. MVVM is one possible presentation pattern.

### Q8. What is the difference between DTO and Domain Model?

- DTO represents the API data structure.
- Domain Model represents the application's business data.

### Q9. Where should business logic be written?

Business logic should generally be placed in the Domain Layer, often inside Use Cases. UI-specific logic belongs in the Presentation Layer.

### Q10. Is Clean Architecture mandatory for every Android application?

No. It is an architectural choice. The complexity of the application should determine how much layering is appropriate.

---

## 13. Quick Revision

| Concept | Remember |
|---|---|
| Clean Architecture | Separation of responsibilities |
| Presentation | UI and UI state |
| Domain | Business logic |
| Data | API, database, and repositories |
| Use Case | One business operation |
| Repository Interface | Defines data requirements |
| Repository Implementation | Retrieves and manages data |
| DTO | API response