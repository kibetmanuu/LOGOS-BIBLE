package ke.nucho.logosbible.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ke.nucho.logosbible.data.remote.dto.SearchVerseDto
import ke.nucho.logosbible.repository.BibleRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(private val repository: BibleRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _results = MutableStateFlow<List<SearchVerseDto>>(emptyList())
    val results: StateFlow<List<SearchVerseDto>> = _results

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    var currentBibleId = "de4e12af7f28f599-02" // default KJV

    init {
        // auto-search as user types with 500ms debounce
        viewModelScope.launch {
            _query
                .debounce(500)
                .filter { it.length >= 3 }
                .collect { doSearch(it) }
        }
    }

    fun onQueryChange(q: String) { _query.value = q }

    fun clearSearch() {
        _query.value = ""
        _results.value = emptyList()
    }

    private suspend fun doSearch(query: String) {
        _isLoading.value = true
        _error.value = null
        repository.search(currentBibleId, query)
            .onSuccess { _results.value = it }
            .onFailure { _error.value = it.message }
        _isLoading.value = false
    }
}