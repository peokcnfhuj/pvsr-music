// PVSR Music — Spotify (:spotifycore): SÓ catálogo e busca.
//
// O motor do Spotify não toca áudio. Quando o usuário aperta o play numa
// faixa achada pelo Spotify, o app casa título + artista com o YouTube
// Music e toca de lá (ver matchToYouTube). A tela deixa isso claro.
package br.com.pvsr.music.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.spotify.Spotify
import moe.rukamori.archivetune.spotify.SpotifyAuth

class SpotifyRepository(
    private val sessionStore: SessionStore,
    private val youTubeRepository: YouTubeRepository,
) {
    private val tokenMutex = Mutex()

    fun hasLogin(): Boolean = !sessionStore.spotifySpDc.isNullOrBlank()

    fun accountName(): String? = sessionStore.spotifyAccountName

    /**
     * Login colando o sp_dc: troca o cookie por um token de acesso do
     * Web Player e guarda os dois criptografados. Lança exceção se o
     * sp_dc for inválido ou expirado.
     */
    suspend fun connectWithSpDc(spDc: String): String = withContext(Dispatchers.IO) {
        val normalized = spDc.trim()
        require(normalized.isNotBlank()) { "sp_dc vazio" }
        refreshAccessToken(normalized)
        val user = Spotify.me().getOrThrow()
        sessionStore.spotifySpDc = normalized
        val name = user.displayName?.takeIf { it.isNotBlank() } ?: "Spotify"
        sessionStore.spotifyAccountName = name
        name
    }

    fun disconnect() {
        sessionStore.clearSpotify()
        Spotify.accessToken = ""
    }

    /** Garante um token válido (restaura o salvo ou refresca com o sp_dc). */
    suspend fun ensureToken() {
        val savedToken = sessionStore.spotifyAccessToken
        val expiresAt = sessionStore.spotifyAccessTokenExpiresAt
        if (!savedToken.isNullOrBlank() && expiresAt > System.currentTimeMillis() + TOKEN_GRACE_MS) {
            Spotify.accessToken = savedToken
            return
        }
        val spDc = sessionStore.spotifySpDc
            ?: throw IllegalStateException("Spotify não conectado")
        refreshAccessToken(spDc)
    }

    private suspend fun refreshAccessToken(spDc: String) {
        tokenMutex.withLock {
            val token = SpotifyAuth.fetchAccessToken(spDc = spDc).getOrThrow()
            Spotify.accessToken = token.accessToken
            sessionStore.spotifyAccessToken = token.accessToken
            sessionStore.spotifyAccessTokenExpiresAt = token.accessTokenExpirationTimestampMs
        }
    }

    /** Busca de verdade no catálogo do Spotify (só músicas). */
    suspend fun searchTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        ensureToken()
        val result = Spotify.search(query, types = listOf("track"), limit = 20).getOrThrow()
        result.tracks?.items.orEmpty().map { spotifyTrack ->
            Track(
                videoId = "",
                title = spotifyTrack.name,
                artist = spotifyTrack.artists.joinToString(", ") { it.name },
                album = spotifyTrack.album?.name,
                durationSeconds = if (spotifyTrack.durationMs > 0) spotifyTrack.durationMs / 1000 else null,
                thumbnailUrl = spotifyTrack.album?.images?.firstOrNull { it.url.isNotBlank() }?.url,
                source = TrackSource.SPOTIFY,
                spotifyId = spotifyTrack.id,
            )
        }
    }

    /** Playlists do usuário no Spotify — precisa de login. */
    suspend fun myPlaylists(): List<PlaylistRef> = withContext(Dispatchers.IO) {
        ensureToken()
        val page = Spotify.myPlaylists(limit = 50).getOrThrow()
        page.items.map { playlist ->
            PlaylistRef(
                playlistId = playlist.id,
                title = playlist.name,
                subtitle = playlist.owner?.displayName,
                thumbnailUrl = playlist.images.firstOrNull { it.url.isNotBlank() }?.url,
                kind = CardKind.PLAYLIST,
                source = TrackSource.SPOTIFY,
                spotifyId = playlist.id,
            )
        }
    }

    /**
     * Casa uma faixa do Spotify com o YouTube Music: busca título + artista
     * e devolve a primeira música encontrada. É assim que o áudio chega —
     * o Spotify nunca toca direto.
     */
    suspend fun matchToYouTube(track: Track): Track = withContext(Dispatchers.IO) {
        val query = listOf(track.title, track.artist).filter { it.isNotBlank() }.joinToString(" ")
        val matches = youTubeRepository.search(query)
        matches.firstOrNull()?.copy(source = TrackSource.SPOTIFY, spotifyId = track.spotifyId)
            ?: throw IllegalStateException("Não achei \"${track.title}\" no YouTube Music")
    }

    /** Músicas de uma playlist do Spotify, já casadas com o YouTube Music. */
    suspend fun playlistTracks(playlistId: String): List<Track> =
        withContext(Dispatchers.IO) {
            ensureToken()
            val page = Spotify.playlistTracks(playlistId).getOrThrow()
            page.items.mapNotNull { item -> item.track?.let { spotifyTrack ->
                Track(
                    videoId = "",
                    title = spotifyTrack.name,
                    artist = spotifyTrack.artists.joinToString(", ") { it.name },
                    album = spotifyTrack.album?.name,
                    durationSeconds = if (spotifyTrack.durationMs > 0) spotifyTrack.durationMs / 1000 else null,
                    thumbnailUrl = spotifyTrack.album?.images?.firstOrNull { it.url.isNotBlank() }?.url,
                    source = TrackSource.SPOTIFY,
                    spotifyId = spotifyTrack.id,
                )
            } }
        }

    companion object {
        private const val TOKEN_GRACE_MS = 60_000L
    }
}
