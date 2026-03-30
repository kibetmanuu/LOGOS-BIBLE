package ke.nucho.logosbible.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ke.nucho.logosbible.data.local.BookmarkEntity
import ke.nucho.logosbible.repository.BibleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookmarkViewModel(private val repository: BibleRepository) : ViewModel() {

    val bookmarks: StateFlow<List<BookmarkEntity>> =
        repository.getAllBookmarks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isBookmarked(verseId: String) =
        repository.isBookmarked(verseId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun addBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch { repository.addBookmark(bookmark) }
    }

    fun removeBookmark(verseId: String) {
        viewModelScope.launch { repository.removeBookmark(verseId) }
    }

    fun toggleBookmark(bookmark: BookmarkEntity, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) removeBookmark(bookmark.verseId)
        else addBookmark(bookmark)
    }
}