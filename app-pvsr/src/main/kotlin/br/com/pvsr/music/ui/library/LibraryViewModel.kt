// PVSR Music — ViewModel da Biblioteca: playlists, curtidas, álbuns e
// artistas reais — do YouTube Music e do Spotify — depois do login.
package br.com.pvsr.music.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.pvsr.music.PvsrApp
import br.com.pvsr.music.data.PlaylistRef
import br.com.pvsr.music.data.Track
import br.com.pvsr.music.data.TrackSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.innertube.models.ArtistItem

enum class LibraryTab {
    PLAYLISTS,
    ARTISTS,
    ALBUMS,
    LIKED,
}

sealed interface LibraryUiState {
    data object NotLoggedIn : LibraryUiState
    data object Loading : LibraryUiState
    data class Success(
        val playlists: List<PlaylistRef>,
        val artists: List<ArtistItem>,
        val albums: List<PlaylistRef>,
        val likedSongs: List<Track>,
        val spotifyPlaylists: List<PlaylistRef>,
    ) : LibraryUiState
    data class Error(val message: String?) : LibraryUiState
}

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val app get() = getApplication<PvsrApp>()
    private val youTubeRepository get() = app.youTubeRepository
    private val spotifyRepository get() = app.spotifyRepository
    private val playerRepository get() = app.playerRepository

    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Loading)
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val _tab = MutableStateFlow(LibraryTab.PLAYLISTS)
    val tab: StateFlow<LibraryTab> = _tab.asStateFlow()

    private val _playError = MutableStateFlow<String?>(null)
    val playError: StateFlow<String?> = _playError.asStateFlow()

    /** Curtidas locais (coração) — não precisam de login, vivem no aparelho. */
    val favorites: StateFlow<List<Track>> get() = app.favoritesStore.favorites

    init {
        load()
    }

    fun selectTab(tab: LibraryTab) {
        _tab.value = tab
    }

    fun load() {
        _uiState.value = LibraryUiState.Loading
        viewModelScope.launch {
            val ytmLoggedIn = youTubeRepository.hasLogin()
            val spotifyLoggedIn = spotifyRepository.hasLogin()
            if (!ytmLoggedIn && !spotifyLoggedIn) {
                _uiState.value = LibraryUiState.NotLoggedIn
                return@launch
            }
            val likedSongs = if (ytmLoggedIn) {
                runCatching { youTubeRepository.likedSongs() }.getOrElse { emptyList() }
            } else {
                emptyList()
            }
            val playlists = if (ytmLoggedIn) {
                runCatching { youTubeRepository.likedPlaylists() }.getOrElse { emptyList() }
            } else {
                emptyList()
            }
            val albums = if (ytmLoggedIn) {
                runCatching { youTubeRepository.savedAlbums() }.getOrElse { emptyList() }
            } else {
                emptyList()
            }
            val artists = if (ytmLoggedIn) {
                runCatching { youTubeRepository.savedArtists() }.getOrElse { emptyList() }
            } else {
                emptyList()
            }
            val spotifyPlaylists = if (spotifyLoggedIn) {
                runCatching { spotifyRepository.myPlaylists() }.getOrElse { emptyList() }
            } else {
                emptyList()
            }
            if (!ytmLoggedIn && spotifyPlaylists.isEmpty()) {
                _uiState.value = LibraryUiState.Error("Não foi possível carregar o Spotify.")
            } else if (ytmLoggedIn && likedSongs.isEmpty() && playlists.isEmpty() && albums.isEmpty() && artists.isEmpty()) {
                _uiState.value = LibraryUiState.Error("Não foi possível carregar sua biblioteca.")
            } else {
                _uiState.value = LibraryUiState.Success(
                    playlists = playlists,
                    artists = artists,
                    albums = albums,
                    likedSongs = likedSongs,
                    spotifyPlaylists = spotifyPlaylists,
                )
            }
        }
    }

    fun play(track: Track, queue: List<Track>) {
        _playError.value = null
        playerRepository.play(track, queue)
    }

    /** Tocar uma playlist: carrega as músicas (YouTube ou Spotify) e toca. */
    fun playPlaylist(playlist: PlaylistRef) {
        _playError.value = null
        viewModelScope.launch {
            runCatching {
                if (playlist.source == TrackSource.SPOTIFY && playlist.spotifyId != null) {
                    spotifyRepository.playlistTracks(playlist.spotifyId)
                } else {
                    youTubeRepository.playlistSongs(playlist.playlistId)
                }
            }.onSuccess { songs ->
                if (songs.isNotEmpty()) playerRepository.play(songs.first(), songs)
                else _playError.value = "Esta playlist está vazia."
            }.onFailure { error -> _playError.value = error.message }
        }
    }

    /** Tocar um artista: carrega a página dele e toca as principais músicas. */
    fun playArtist(artistId: String) {
        _playError.value = null
        viewModelScope.launch {
            runCatching {
                val page = youTubeRepository.artistSongs(artistId)
                page
            }.onSuccess { songs ->
                if (songs.isNotEmpty()) playerRepository.play(songs.first(), songs)
                else _playError.value = "Não achei músicas deste artista."
            }.onFailure { error -> _playError.value = error.message }
        }
    }

    fun clearPlayError() {
        _playError.value = null
    }
}
