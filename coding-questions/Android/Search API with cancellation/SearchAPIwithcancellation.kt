/*

Interview explanation
- debounce(500) waits until the user pauses typing.
- distinctUntilChanged() avoids duplicate requests.
- flatMapLatest() cancels the previous flow when a new query arrives.
- Retrofit suspend functions support coroutine cancellation when the underlying request is cancellable.
Example: User types cat, then quickly types cats. The older cat request is cancelled when the cats query starts.

 */

class SearchViewModel(
    private val repository: SearchRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val results = query
        .debounce(500)
        .distinctUntilChanged()
        .filter { it.isNotBlank() }
        .flatMapLatest { searchQuery ->
            flow {
                emit(repository.search(searchQuery))
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun onQueryChanged(value: String) {
        query.value = value
    }
}

//Repository
class SearchRepository(
    private val api: SearchApi
) {
    suspend fun search(query: String): List<String> {
        return api.search(query)
    }
}

interface SearchApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String
    ): List<String>
}