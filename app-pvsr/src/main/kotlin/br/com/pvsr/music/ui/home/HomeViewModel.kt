// PVSR Music — ViewModel da Início: carrega as seções reais do YouTube Music.
package br.com.pvsr.music.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.pvsr.music.PvsrApp
import br.com.pvsr.music.data.HomeSection
import br.com.pvsr.music.data.PlaylistRef
import br.com.pvsr.music.data.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val sections: List<HomeSection>) : HomeUiState
    data class Error(val message: String?) : HomeUiState
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    private val youTubeRepository get() = app.youTubeRepository
    private val playerRepository get() = app.playerRepository

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _playError = MutableStateFlow<String?>(null)
    val playError: StateFlow<String?> = _playError.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            runCatching { youTubeRepository.home() }
                .onSuccess { sections -> _uiState.value = HomeUiState.Success(sections) }
                .onFailure { error -> _uiState.value = HomeUiState.Error(error.message) }
        }
    }

    fun play(track: Track, queue: List<Track>) {
        _playError.value = null
        playerRepository.play(track, queue)
    }

    /** Tocar uma playlist/álbum: carrega as músicas e toca a primeira. */
    fun playPlaylist(playlist: PlaylistRef) {
        _playError.value = null
        viewModelScope.launch {
            runCatching { youTubeRepository.playlistSongs(playlist.playlistId) }
                .onSuccess { songs ->
                    if (songs.isNotEmpty()) playerRepository.play(songs.first(), songs)
                    else _playError.value = "Esta playlist está vazia."
                }
                .onFailure { error -> _playError.value = error.message }
        }
    }

    fun clearPlayError() {
        _playError.value = null
    }
}
