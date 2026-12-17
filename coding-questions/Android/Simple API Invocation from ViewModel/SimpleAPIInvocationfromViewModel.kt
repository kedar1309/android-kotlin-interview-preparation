/*

Fetch a list of users from an API and display them in Jetpack Compose.

 */

interface UserApi {

    @GET("users")
    suspend fun getUsers(): List<User>
}

data class User(
    val id: Int,
    val name: String,
    val email: String
)


class UserRepository(
    private val api: UserApi
) {
    suspend fun getUsers(): List<User> {
        return api.getUsers()
    }
}

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun fetchUsers() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                _users.value = repository.getUsers()
            } catch (e: Exception) {
                _error.value = e.message ?: "Something went wrong"
            } finally {
                _loading.value = false
            }
        }
    }
}

@Composable
fun UserScreen(viewModel: UserViewModel) {

    val users by viewModel.users.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchUsers()
    }

    when {
        loading -> CircularProgressIndicator()

        error != null -> Text(error!!)

        else -> LazyColumn {
            items(users) { user ->
                Text(user.name)
            }
        }
    }
}