package ke.nucho.logosbible.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AudioState(
    val isPlaying: Boolean  = false,
    val isPaused: Boolean   = false,
    val isLoading: Boolean  = false,
    val currentTitle: String = "",
    val currentVerse: Int   = 0,
    val totalVerses: Int    = 0,
    val error: String?      = null
)

class AudioViewModel : ViewModel() {

    private val _audioState = MutableStateFlow(AudioState())
    val audioState: StateFlow<AudioState> = _audioState

    fun setPlaying(playing: Boolean) {
        _audioState.value = _audioState.value.copy(isPlaying = playing, isPaused = !playing)
    }

    fun setLoading(loading: Boolean) {
        _audioState.value = _audioState.value.copy(isLoading = loading)
    }

    fun setTitle(title: String) {
        _audioState.value = _audioState.value.copy(currentTitle = title)
    }

    fun setError(error: String?) {
        _audioState.value = _audioState.value.copy(error = error, isLoading = false)
    }

    fun setProgress(current: Int, total: Int) {
        _audioState.value = _audioState.value.copy(
            currentVerse = current,
            totalVerses  = total
        )
    }

    fun reset() {
        _audioState.value = AudioState()
    }

    // dummy — kept for compatibility
    fun updateProgress(position: Long, duration: Long) {}
    fun setUrl(url: String) {}
}