// PVSR Music — ViewModel da Início: estrutura FIXA igual ao mockup, com
// dados REAIS do YouTube Music.
//
// A Início não mostra mais as seções cruas da API (que mudam de nome e de
// ordem e foi por isso que o app saiu diferente do mockup). Agora são dois
// blocos fixos: "Feito para você" com os cartões da primeira seção de
// playlists da Início, e "Tocando agora em alta" com as músicas mais
// virais das paradas oficiais do YouTube Music. Se as paradas falharem,
// as músicas em alta voltam a ser as da Início — a tela nunca fica vazia.
package br.com.pvsr.music.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.pvsr.music.PvsrApp
import br.com.pvsr.music.data.PlaylistRef
import br.com.pvsr.music.data.Track
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val madeForYou: List<PlaylistRef>,
        val trending: List<Track>,
    ) : HomeUiState
    data class Error(val message: String?) : HomeUiState
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    private val youTubeRepository get() = app.youTubeRepository
    private val playerRepository get() = app.playerRepository
    private val favoritesStore get() = app.favoritesStore

    val favoriteIds: StateFlow<Set<String>> get() = favoritesStore.favoriteIds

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
            val homeDeferred = async { runCatching { youTubeRepository.home() } }
            val trendingDeferred = async { runCatching { youTubeRepository.trendingSongs() } }
            val homeResult = homeDeferred.await()
            val trendingResult = trendingDeferred.await()
            homeResult.onFailure { error ->
                _uiState.value = HomeUiState.Error(error.message)
                return@launch
            }
            val sections = homeResult.getOrThrow()
            val madeForYou = sections.firstOrNull { it.cards.isNotEmpty() }?.cards.orEmpty()
            val trending = trendingResult.getOrNull()?.takeIf { it.isNotEmpty() }
                ?: sections.firstOrNull { it.songs.isNotEmpty() }?.songs.orEmpty()
            if (madeForYou.isEmpty() && trending.isEmpty()) {
                _uiState.value = HomeUiState.Error(null)
                return@launch
            }
            _uiState.value = HomeUiState.Success(madeForYou, trending)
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

    /** Liga/desliga o coração de uma faixa (curtida salva neste aparelho). */
    fun toggleFavorite(track: Track) {
        favoritesStore.toggle(track)
    }

    fun clearPlayError() {
        _playError.value = null
    }
}
