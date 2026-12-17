/*
Interview explanation
- UI sends the click event to ViewModel.
- ViewModel launches a coroutine.
- Repository performs the API request.
- StateFlow exposes the current UI state.
- Compose automatically updates when state changes.
Important: Disabling the button during loading prevents duplicate requests from repeated taps.
 */

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val message: String) : UiState
    data class Error(val message: String) : UiState
}




class MyViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<UiState>(UiState.Idle)

    val uiState = _uiState.asStateFlow()

    fun onButtonClick() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                repository.performAction()

                _uiState.value =
                    UiState.Success("API call successful")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value =
                    UiState.Error("Something went wrong")
            }
        }
    }
}

@Composable
fun MyScreen(viewModel: MyViewModel) {

    val state by viewModel.uiState.collectAsState()

    Column {
        Button(
            onClick = {
                viewModel.onButtonClick()
            },
            enabled = state !is UiState.Loading
        ) {
            Text("Call API")
        }

        when (state) {
            UiState.Idle -> Text("Click the button")

            UiState.Loading -> CircularProgressIndicator()

            is UiState.Success ->
                Text(state.message)

            is UiState.Error ->
                Text(state.message)
        }
    }
}

