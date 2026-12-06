// PVSR Music — YouTube Music (InnerTube, :core:innertube).
//
// Tudo aqui chama o motor de verdade: Início, busca, biblioteca, playlist
// e curtidas. Funciona sem login (busca e Início anônimos); com o cookie
// colado na tela de Contas, libera a biblioteca e as curtidas do usuário.
package br.com.pvsr.music.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.AlbumItem
import moe.rukamori.archivetune.innertube.models.ArtistItem
import moe.rukamori.archivetune.innertube.models.PlaylistItem
import moe.rukamori.archivetune.innertube.models.SongItem
import moe.rukamori.archivetune.innertube.models.YTItem
import moe.rukamori.archivetune.innertube.network.PlaybackAuthState
import moe.rukamori.archivetune.innertube.pages.ChartsPage

class YouTubeRepository(private val sessionStore: SessionStore) {

    /**
     * Aplica a sessão salva no motor, na abertura do app.
     *
     * CORREÇÃO (05/12): a versão anterior voltava sem aplicar nada quando
     * não havia cookie — então um usuário anônimo ficava com o estado
     * vazio (sem visitorData, sem poToken) e o player falhava. Agora o
     * visitorData e o poToken salvos valem mesmo sem login. E quando há
     * poToken salvo, liga o webClientPoTokenEnabled — sem essa flag o
     * motor ignora o poToken (resolvePlayerPoToken/resolveGvsPoToken
     * devolvem null) e o WEB_REMIX continua sem pot= na URL.
     */
    fun restoreSession() {
        val cookie = sessionStore.youtubeCookie
        val poToken = sessionStore.youtubePoToken?.takeIf { it.isNotBlank() }
        YouTube.authState = PlaybackAuthState(
            cookie = cookie?.takeIf { it.isNotBlank() },
            visitorData = sessionStore.youtubeVisitorData,
            dataSyncId = sessionStore.youtubeDataSyncId,
            poToken = poToken,
            webClientPoTokenEnabled = poToken != null,
        ).normalized()
    }

    /**
     * Garante um visitorData antes de tocar: usa o salvo, e se não houver
     * nenhum, busca um novo no YouTube e guarda para as próximas aberturas.
     * Não faz nada quando já existe um — é barato chamar antes de tocar.
     */
    suspend fun ensureVisitorData() {
        if (!YouTube.visitorData.isNullOrBlank()) return
        val saved = sessionStore.youtubeVisitorData?.takeIf { it.isNotBlank() }
        if (saved != null) {
            YouTube.visitorData = saved
            return
        }
        val fetched = YouTube.visitorData().getOrNull()?.takeIf { it.isNotBlank() } ?: return
        YouTube.visitorData = fetched
        sessionStore.youtubeVisitorData = fetched
    }

    fun hasLogin(): Boolean = !sessionStore.youtubeCookie.isNullOrBlank()

    fun accountName(): String? = sessionStore.youtubeAccountName

    /**
     * Valida um cookie colado: monta o estado de autenticação, resolve o
     * dataSyncId e confirma com os dados da conta. Devolve o nome da conta.
     * Lança exceção se o cookie for inválido ou expirado.
     */
    suspend fun connectWithCookie(cookie: String, poToken: String?): String =
        withContext(Dispatchers.IO) {
            val normalizedCookie = cookie.trim()
            require(normalizedCookie.isNotBlank()) { "cookie vazio" }
            val normalizedPoToken = poToken?.trim()?.takeIf { it.isNotBlank() }
            val initial = PlaybackAuthState(
                cookie = normalizedCookie,
                visitorData = sessionStore.youtubeVisitorData,
                dataSyncId = sessionStore.youtubeDataSyncId,
                poToken = normalizedPoToken,
                // Sem essa flag o motor ignora o poToken colado.
                webClientPoTokenEnabled = normalizedPoToken != null,
            ).normalized()
            YouTube.authState = initial
            val dataSyncId = YouTube.accountDataSyncId().getOrThrow()
            val resolved = initial.copy(dataSyncId = dataSyncId).normalized()
            YouTube.authState = resolved
            val account = YouTube.accountInfo().getOrThrow()
            sessionStore.youtubeCookie = normalizedCookie
            sessionStore.youtubeVisitorData = resolved.visitorData
            sessionStore.youtubeDataSyncId = resolved.dataSyncId
            sessionStore.youtubePoToken = resolved.poToken
            val name = account.name.takeIf { it.isNotBlank() }
                ?: account.email?.takeIf { it.isNotBlank() }
                ?: "YouTube Music"
            sessionStore.youtubeAccountName = name
            name
        }

    fun disconnect() {
        sessionStore.clearYouTube()
        YouTube.authState = PlaybackAuthState()
    }

    /** Início real: seções do YouTube Music (sem login também funciona). */
    suspend fun home(): List<HomeSection> = withContext(Dispatchers.IO) {
        val page = YouTube.home().getOrThrow()
        page.sections.mapNotNull { section ->
            val songs = section.items.mapNotNull { it.toTrack() }
            val cards = section.items.mapNotNull { it.toPlaylistRef() }
            if (songs.isEmpty() && cards.isEmpty()) null
            else HomeSection(title = section.title, songs = songs, cards = cards)
        }
    }

    /**
     * Músicas mais virais do Brasil, de verdade: as paradas oficiais do
     * YouTube Music (em alta + mais tocadas). Funciona sem login.
     */
    suspend fun trendingSongs(): List<Track> = withContext(Dispatchers.IO) {
        val page = YouTube.getChartsPage().getOrThrow()
        val viral = page.sections.filter {
            it.chartType == ChartsPage.ChartType.TRENDING ||
                it.chartType == ChartsPage.ChartType.TOP
        }
        val source = viral.ifEmpty { page.sections }
        source.flatMap { it.items }.mapNotNull { (it as? SongItem)?.toTrack() }
    }

    /** Busca de verdade no YouTube Music. */
    suspend fun search(query: String): List<Track> = withContext(Dispatchers.IO) {
        YouTube.search(query).getOrThrow().items.mapNotNull { it.toTrack() }
    }

    /** Músicas de um álbum (AlbumItem.playlistId) ou de uma playlist. */
    suspend fun playlistSongs(playlistId: String): List<Track> =
        withContext(Dispatchers.IO) {
            YouTube.playlist(playlistId).getOrThrow().songs.map { it.toTrack() }
        }

    /** Músicas curtidas do usuário (playlist "LM") — precisa de login. */
    suspend fun likedSongs(): List<Track> = withContext(Dispatchers.IO) {
        YouTube.playlist(LIKED_SONGS_PLAYLIST_ID).getOrThrow().songs.map { it.toTrack() }
    }

    /** Playlists curtidas do usuário — precisa de login. */
    suspend fun likedPlaylists(): List<PlaylistRef> = withContext(Dispatchers.IO) {
        YouTube.library(BROWSE_LIKED_PLAYLISTS).getOrThrow().items.mapNotNull { it.toPlaylistRef() }
    }

    /** Álbuns salvos do usuário — precisa de login. */
    suspend fun savedAlbums(): List<PlaylistRef> = withContext(Dispatchers.IO) {
        YouTube.library(BROWSE_LIKED_ALBUMS).getOrThrow().items.mapNotNull { it.toPlaylistRef() }
    }

    /** Artistas salvos do usuário — precisa de login. */
    suspend fun savedArtists(): List<ArtistItem> = withContext(Dispatchers.IO) {
        YouTube.library(BROWSE_SAVED_ARTISTS).getOrThrow().items.mapNotNull { it as? ArtistItem }
    }

    /** Principais músicas de um artista (página do artista no YouTube Music). */
    suspend fun artistSongs(artistId: String): List<Track> = withContext(Dispatchers.IO) {
        val page = YouTube.artist(artistId).getOrThrow()
        page.sections.flatMap { section -> section.items }.mapNotNull { it.toTrack() }
    }

    companion object {
        const val LIKED_SONGS_PLAYLIST_ID = "LM"
        const val BROWSE_LIKED_PLAYLISTS = "FEmusic_liked_playlists"
        const val BROWSE_LIKED_ALBUMS = "FEmusic_liked_albums"
        const val BROWSE_SAVED_ARTISTS = "FEmusic_library_corpus_artists"
    }
}

/** SongItem do motor -> faixa da UI. */
fun SongItem.toTrack(): Track = Track(
    videoId = id,
    title = title,
    artist = artists.joinToString(", ") { it.name },
    album = album?.name,
    durationSeconds = duration,
    thumbnailUrl = thumbnail,
)

private fun YTItem.toTrack(): Track? = (this as? SongItem)?.toTrack()

private fun YTItem.toPlaylistRef(): PlaylistRef? = when (this) {
    is PlaylistItem -> PlaylistRef(
        playlistId = id,
        title = title,
        subtitle = listOfNotNull(author?.name, songCountText).joinToString(" • ").takeIf { it.isNotBlank() },
        thumbnailUrl = thumbnail,
        kind = CardKind.PLAYLIST,
    )
    is AlbumItem -> PlaylistRef(
        playlistId = playlistId,
        title = title,
        subtitle = artists?.joinToString(", ") { it.name },
        thumbnailUrl = thumbnail,
        kind = CardKind.ALBUM,
    )
    else -> null
}
