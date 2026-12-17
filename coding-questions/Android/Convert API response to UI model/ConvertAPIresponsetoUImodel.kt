/*

Interview explanation
- DTO represents the server response.
- UI model represents what the screen needs.
- Mapper transforms one into the other.
- If backend fields change, UI code can remain mostly unaffected.
Typical interview follow-up: Why not use the DTO directly in Compose?

Answer: Separating models avoids coupling the UI to API structure and allows formatting, defaults, and UI-specific fields to be handled cleanly.
 */


//API response DTO
data class UserDto(
    val id: Int,
    val first_name: String,
    val last_name: String,
    val email: String
)


//UI model
data class UserUiModel(
    val id: Int,
    val fullName: String,
    val email: String
)


//Mapper
fun UserDto.toUiModel(): UserUiModel {
    return UserUiModel(
        id = id,
        fullName = "$first_name $last_name",
        email = email
    )
}


//Repository
class UserRepository(
    private val api: UserApi
) {
    suspend fun getUsers(): List<UserUiModel> {
        return api.getUsers().map {
            it.toUiModel()
        }
    }
}

//ViewModel

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _users =
        MutableStateFlow<List<UserUiModel>>(emptyList())

    val users = _users.asStateFlow()

    fun fetchUsers() {
        viewModelScope.launch {
            _users.value = repository.getUsers()
        }
    }
}