/*

Problem: Create a simple registration form using Jetpack Compose with:
- Name
- Email
- Password
- Submit button
Validate the form and display errors when fields are invalid. Enable submission only when all fields are valid.
Compose + ViewModel + StateFlow
1. Validation Rules
Field	Validation
Name	Cannot be empty
Email	Must be valid email format
Password	At least 8 characters
Submit	All fields must be valid
 */

//UI State
data class FormUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isSubmitted: Boolean = false
) {
    val isFormValid: Boolean
        get() = nameError == null &&
                emailError == null &&
                passwordError == null &&
                name.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank()
}


//ViewModel
class FormViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FormUiState())
    val uiState = _uiState.asStateFlow()

    fun onNameChanged(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                nameError = validateName(value)
            )
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = validateEmail(value)
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = validatePassword(value)
            )
        }
    }

    private fun validateName(name: String): String? {
        return if (name.isBlank()) {
            "Name is required"
        } else null
    }

    private fun validateEmail(email: String): String? {
        return if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {
            "Invalid email address"
        } else null
    }

    private fun validatePassword(password: String): String? {
        return if (password.length < 8) {
            "Password must be at least 8 characters"
        } else null
    }

    fun submit() {
        val state = _uiState.value

        val nameError = validateName(state.name)
        val emailError = validateEmail(state.email)
        val passwordError = validatePassword(state.password)

        _uiState.update {
            it.copy(
                nameError = nameError,
                emailError = emailError,
                passwordError = passwordError,
                isSubmitted = nameError == null &&
                        emailError == null &&
                        passwordError == null
            )
        }
    }
}

//Jetpack Compose UI
@Composable
fun RegistrationScreen(
    viewModel: FormViewModel
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            label = { Text("Name") },
            isError = state.nameError != null
        )

        state.nameError?.let {
            Text(it, color = Color.Red)
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = { Text("Email") },
            isError = state.emailError != null
        )

        state.emailError?.let {
            Text(it, color = Color.Red)
        }

        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text("Password") },
            isError = state.passwordError != null,
            visualTransformation = PasswordVisualTransformation()
        )

        state.passwordError?.let {
            Text(it, color = Color.Red)
        }

        Button(
            onClick = viewModel::submit,
            enabled = state.isFormValid
        ) {
            Text("Register")
        }

        if (state.isSubmitted) {
            Text("Registration successful!")
        }
    }
}