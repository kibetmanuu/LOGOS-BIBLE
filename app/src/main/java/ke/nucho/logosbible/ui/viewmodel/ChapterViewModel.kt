package ke.nucho.logosbible.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ke.nucho.logosbible.data.remote.dto.ChapterDto
import ke.nucho.logosbible.repository.BibleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChapterViewModel(private val repository: BibleRepository) : ViewModel() {

    private val _chapter = MutableStateFlow<ChapterDto?>(null)
    val chapter: StateFlow<ChapterDto?> = _chapter

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // tracks current position
    var currentBibleId = ""
    var currentBookId = ""
    var currentChapterNum = 1

    fun loadChapter(bibleId: String, chapterId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            currentBibleId = bibleId
            repository.getChapter(bibleId, chapterId)
                .onSuccess { _chapter.value = it }
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }
}