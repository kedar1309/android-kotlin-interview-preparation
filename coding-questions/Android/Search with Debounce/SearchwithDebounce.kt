/*

Problem statement

Create a search screen where:
- User types a query.
- Search should wait 500 milliseconds after typing stops.
- If user types again during that time, cancel the previous search.
- Ignore empty queries.
- Update the UI with search results.



Important interview concepts:
- debounce(500) waits for typing to pause.
- distinctUntilChanged() avoids repeated identical queries.
- collectLatest cancels the previous collection when a newer query arrives.
- viewModelScope keeps the coroutine lifecycle tied to the ViewModel.
 */



class SearchViewModel : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _results = MutableStateFlow<List<String>>(emptyList())
    val results = _results.asStateFlow()

    init {
        viewModelScope.launch {
            query
                .debounce(500)
                .distinctUntilChanged()
                .filter { it.isNotBlank() }
                .collectLatest { searchQuery ->
                    _results.value = searchApi(searchQuery)
                }
        }
    }

    private suspend fun searchApi(query: String): List<String> {
        delay(300) // Simulate API call
        return listOf("Result for $query")
    }

    fun onQueryChanged(value: String) {
        _query.value = value
    }
}