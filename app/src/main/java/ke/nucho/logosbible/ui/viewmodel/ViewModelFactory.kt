package ke.nucho.logosbible.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ke.nucho.logosbible.repository.BibleRepository

class ViewModelFactory(
    private val repository: BibleRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BooksViewModel::class.java)    ->
                BooksViewModel(repository) as T
            modelClass.isAssignableFrom(ChapterViewModel::class.java)  ->
                ChapterViewModel(repository) as T
            modelClass.isAssignableFrom(BookmarkViewModel::class.java) ->
                BookmarkViewModel(repository) as T
            modelClass.isAssignableFrom(SearchViewModel::class.java)   ->
                SearchViewModel(repository) as T
            // ✅ AudioViewModel needs no repository — uses TTS only
            modelClass.isAssignableFrom(AudioViewModel::class.java)    ->
                AudioViewModel() as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}