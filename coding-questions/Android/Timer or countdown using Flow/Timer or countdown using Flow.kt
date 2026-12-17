/*

Interview explanation
- viewModelScope ties the timer to the ViewModel lifecycle.
- delay(1000) suspends without blocking the main thread.
- StateFlow emits updated countdown values.
- Compose observes the state and refreshes the UI.
Production improvement: Prevent multiple timers from running simultaneously and provide a cancel/reset action.
 */


class TimerViewModel : ViewModel() {

    private val _remainingSeconds =
        MutableStateFlow(10)

    val remainingSeconds =
        _remainingSeconds.asStateFlow()

    fun startTimer() {
        viewModelScope.launch {
            for (seconds in 10 downTo 0) {
                _remainingSeconds.value = seconds

                if (seconds > 0) {
                    delay(1000)
                }
            }
        }
    }
}



@Composable
fun TimerScreen(viewModel: TimerViewModel) {

    val seconds by viewModel.remainingSeconds
        .collectAsState()

    Column {
        Text("Time remaining: $seconds")

        Button(
            onClick = {
                viewModel.startTimer()
            }
        ) {
            Text("Start Timer")
        }
    }
}