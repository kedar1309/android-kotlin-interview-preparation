/*

Interview explanation
- Retry the operation when a transient failure occurs.
- Increase the delay between attempts.
- Do not retry coroutine cancellation.
- After all attempts fail, propagate the error to the ViewModel.
Example retry timing: 1 second, then 2 seconds, then stop after the configured attempts.
 */

class UserRepository(
    private val api: UserApi
) {
    suspend fun getUsers(): List<User> {
        return retryIO(3) {
            api.getUsers()
        }
    }

    private suspend fun <T> retryIO(
        times: Int,
        block: suspend () -> T
    ): T {
        var attempt = 0

        while (true) {
            try {
                return block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                attempt++

                if (attempt >= times) {
                    throw e
                }

                delay(1000L * attempt)
            }
        }
    }
}


// viewmodel

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun fetchUsers() {
        viewModelScope.launch {
            try {
                _error.value = null
                _users.value = repository.getUsers()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "Unable to load users"
            }
        }
    }
}