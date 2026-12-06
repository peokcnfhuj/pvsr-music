// PVSR Music — ViewModel da Pesquisar: busca de verdade no YouTube Music
// e no catálogo do Spotify, na mesma tela, com debounce de 500 ms.
package br.com.pvsr.music.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.pvsr.music.PvsrApp
import br.com.pvsr.music.data.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(
        val youTubeTracks: List<Track>,
        val spotifyTracks: List<Track>,
    ) : SearchUiState
    data class Error(val message: String?) : SearchUiState
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    private val youTubeRepository get() = app.youTubeRepository
    private val spotifyRepository get() = app.spotifyRepository
    private val playerRepository get() = app.playerRepository

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            runSearch(newQuery.trim())
        }
    }

    /** Atalhos de categoria: rodam uma busca de verdade com o termo. */
    fun searchPreset(term: String) {
        onQueryChange(term)
    }

    fun play(track: Track, queue: List<Track>) {
        playerRepository.play(track, queue)
    }

    private suspend fun runSearch(query: String) {
        _uiState.value = SearchUiState.Loading
        coroutineScope {
            val youTubeDeferred = async { runCatching { youTubeRepository.search(query) } }
            val spotifyDeferred = async {
                runCatching { spotifyRepository.searchTracks(query) }.getOrElse { emptyList() }
            }
            val youTubeResult = youTubeDeferred.await()
            val spotifyTracks = spotifyDeferred.await()
            youTubeResult
                .onSuccess { tracks ->
                    _uiState.value = SearchUiState.Success(
                        youTubeTracks = tracks,
                        spotifyTracks = spotifyTracks,
                    )
                }
                .onFailure { error ->
                    _uiState.value = SearchUiState.Error(error.message)
                }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 500L
    }
}
